package com.streetfighter2d;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.streetfighter2d.character.Character;
import com.streetfighter2d.character.CharacterTemplate;
import com.streetfighter2d.character.actions.AttackAction;
import com.streetfighter2d.collision.CollisionManager;
import com.streetfighter2d.combat.AttackHitbox;
import com.streetfighter2d.combat.Projectile;
import com.streetfighter2d.combat.ProjectileManager;
import com.streetfighter2d.enums.AttackType;
import com.streetfighter2d.ui.GameSession;
import com.streetfighter2d.ui.HealthBar;
import com.streetfighter2d.ui.MenuGame;
import com.streetfighter2d.ui.TimerDisplay;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

/**
 * Main controller managing the game loop and combat mechanics.
 * <p>
 * This class orchestrates:
 * - Game initialization and character setup
 * - Fixed-timestep game loop at 60 FPS
 * - Player input handling
 * - Collision detection and melee attack resolution
 * - Projectile spawning and collision
 * - Match timer and round duration management
 * - Win/loss/draw detection and end-game sequencing
 * - HUD updates (health, energy, timer)
 * </p>
 * <p>
 * The game loop runs at a fixed timestep of 1/60 second, ensuring consistent
 * physics and gameplay regardless of frame rate. The controller pauses all inputs
 * and updates once the game has ended, allowing win/death animations to complete.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Player
 * @see Character
 * @see GameEndEvent
 * @see CollisionManager
 */
public class GameController {

    private final double gameWidth;
    private final double gameHeight;
    private final Pane gamePane;

    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private final List<Player> players = new ArrayList<>();

    private AnimationTimer gameLoop;
    private ProjectileManager projectileManager;
    private MenuGame menuGame;

    private static final int ROUND_DURATION_SECONDS = 180;
    private int remainingTime = ROUND_DURATION_SECONDS;
    private long lastSecondUpdate = 0;

    private boolean gameEnded = false;
    private boolean endSequenceStarted = false;

    private TimerDisplay timerDisplay;
    private HealthBar healthBar1;
    private HealthBar healthBar2;

    /**
     * Creates a new game controller and initializes the match.
     * <p>
     * This constructor:
     * - Sets up the game area dimensions
     * - Initializes both players with their characters and keybindings
     * - Creates the game loop with fixed timestep
     * - Sets up collision detection and projectile management
     * </p>
     * 
     * @param gamePane the JavaFX pane where game graphics are rendered
     * @param width the game viewport width in pixels (typically 1920)
     * @param height the game viewport height in pixels (typically 1080)
     * @param template1 the character template for player 1
     * @param template2 the character template for player 2
     */
    public GameController(Pane gamePane, double width, double height,
                          CharacterTemplate template1, CharacterTemplate template2) {

        this.gamePane = gamePane;
        this.gameWidth = width;
        this.gameHeight = height;
        
        this.projectileManager = new ProjectileManager(gamePane);

        initializePlayers(template1, template2);
        setupGameLoop();
    }

    /**
     * Initializes both players with their characters and keyboard bindings.
     * <p>
     * Player 1 uses AZERTY keys (Q, D for movement), while Player 2 uses
     * arrow keys and numpad. Characters are positioned on opposite sides
     * of the screen.
     * </p>
     * 
     * @param template1 character template for player 1
     * @param template2 character template for player 2
     */
    private void initializePlayers(CharacterTemplate template1, CharacterTemplate template2) {

        Character char1 = new Character(
            template1, true, 
            new Point2D(50, gameHeight - 130), 
            gamePane, 
            template1.getTauntDuration()
        );
        
        Character char2 = new Character(
            template2, false, 
            new Point2D(gameWidth - 500, gameHeight - 130), 
            gamePane, 
            template2.getTauntDuration()
        );

        players.add(new Player(
            char1, GameSession.getPlayer1(),
            KeyCode.Q, KeyCode.D, KeyCode.Z, KeyCode.SHIFT, KeyCode.S,
            KeyCode.A, KeyCode.E, KeyCode.X, KeyCode.C, KeyCode.V,
            KeyCode.W, KeyCode.F
        ));
        
        players.add(new Player(
            char2, GameSession.getPlayer2(),
            KeyCode.LEFT, KeyCode.RIGHT, KeyCode.UP, KeyCode.SPACE, KeyCode.DOWN,
            KeyCode.NUMPAD1, KeyCode.NUMPAD3, KeyCode.NUMPAD5, KeyCode.NUMPAD8, KeyCode.NUMPAD0,
            KeyCode.NUMPAD2, KeyCode.NUMPAD9
        ));

        gamePane.getChildren().addAll(char1.getView(), char2.getView());
        players.forEach(Player::render);
    }

    /**
     * Sets up the game loop with fixed timestep at 60 FPS.
     * <p>
     * The loop uses an accumulator pattern to handle variable frame rates
     * while maintaining deterministic fixed updates. This prevents physics
     * desynchronization and ensures consistent gameplay experience.
     * </p>
     */
    private void setupGameLoop() {

        final double FPS = 60.0;
        final double FRAME_TIME = 1_000_000_000 / FPS;
        final long[] lastTime = { System.nanoTime() };
        final double[] accumulator = { 0 };

        gameLoop = new AnimationTimer() {

            @Override
            public void handle(long now) {

                double delta = now - lastTime[0];
                lastTime[0] = now;
                accumulator[0] += delta;

                while (accumulator[0] >= FRAME_TIME) {
                    fixedUpdate(FRAME_TIME / 1_000_000_000.0);
                    accumulator[0] -= FRAME_TIME;
                }

                render();
            }
        };
    }

    /**
     * Updates game state at a fixed timestep.
     * <p>
     * During active gameplay:
     * - Updates the round timer
     * - Processes player input and movement
     * - Updates character states
     * - Resolves collisions between players
     * - Processes melee attacks and projectiles
     * - Checks for win/loss/draw conditions
     * 
     * After the game ends, continues updating character animations
     * to allow win/death sequences to complete.
     * </p>
     * 
     * @param dt the fixed timestep in seconds (1/60)
     */
    private void fixedUpdate(double dt) {

        if (!gameEnded) {
            // Active gameplay phase
            updateTimer(System.nanoTime());

            players.forEach(player -> {
                player.handleInput(pressedKeys, gamePane);
                player.update(dt);
            });
            
            projectileManager.update(dt);

            CollisionManager.resolveCollision(
                players.get(0).getCharacter(),
                players.get(1).getCharacter(),
                gameWidth
            );
            
            checkMeleeAttacks();
            checkProjectileHits();
            spawnProjectiles();
            checkGameEnd();
        } else {
            // End-game phase: continue animations
            players.forEach(player -> player.update(dt));
        }

        updateHUD();
    }
    
    /**
     * Checks both players for active melee attacks that hit their opponent.
     */
    private void checkMeleeAttacks() {
        Character char1 = players.get(0).getCharacter();
        Character char2 = players.get(1).getCharacter();
        
        checkSingleMeleeAttack(char1, char2);
        checkSingleMeleeAttack(char2, char1);
    }
    
    /**
     * Checks if an attacker's active hitbox collides with a target character.
     * <p>
     * If a collision occurs and damage hasn't been dealt for this attack yet,
     * applies damage to the target and marks the attack as having dealt damage.
     * Respects hitstun and death states - no damage is dealt to targets that are
     * already in hitstun or dead.
     * </p>
     * 
     * @param attacker the character performing the attack
     * @param target the character being attacked
     */
    private void checkSingleMeleeAttack(Character attacker, Character target) {
        if (!(attacker.getCurrentAction() instanceof AttackAction attackAction)) {
            return;
        }
        
        if (target.isInHitstun() || target.isDead()) {
            return;
        }
        
        AttackHitbox attackBox = attacker.getActiveAttackHitbox();
        if (attackBox == null) {
            return;
        }
        
        if (attackBox.hits(target)) {
            if (attackAction.shouldDealDamage()) {
                double damage = attackAction.getDamage();
                AttackType attackType = attackAction.getAttackType();
                
                target.takeDamage(damage, attackType);
                attackAction.markDamageDealt();
                
                System.out.println("[MELEE] " + attacker.getName() + " hit " + 
                                 target.getName() + " with " + attackType + " for " + 
                                 (int)damage + " damage! (HP: " + (int)target.getCurrentHp() + 
                                 "/" + (int)target.getMaxHp() + ")");
            }
        }
    }
    
    /**
     * Checks all active projectiles for collisions with player characters.
     */
    private void checkProjectileHits() {
        projectileManager.checkCollisions(players);
    }
    
    /**
     * Spawns projectiles for characters whose attacks trigger projectile creation.
     * <p>
     * Queries each character for pending projectiles and adds them to the
     * ProjectileManager for tracking and collision detection.
     * </p>
     */
    private void spawnProjectiles() {
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            String assetPath = player.getCharacter().getTemplate().getAssetPath();
            
            Projectile projectile = player.getCharacter().checkAndSpawnProjectile(assetPath, i);
            
            if (projectile != null) {
                projectileManager.addProjectile(projectile);
                System.out.println("[PROJECTILE] " + player.getPlayerName() + 
                             " spawned a projectile! (Player Index: " + i + ")");
            }
        }
    }

    /**
     * Updates the round timer, decrementing it by 1 second each second.
     * <p>
     * Uses nanosecond precision to track time between updates without
     * relying on frame timing.
     * </p>
     * 
     * @param now current system time in nanoseconds
     */
    private void updateTimer(long now) {
        if (now - lastSecondUpdate >= 1_000_000_000) {
            if (remainingTime > 0) {
                remainingTime--;
            }
            lastSecondUpdate = now;
        }
    }

    /**
     * Updates all HUD elements (health bars, energy bars, timer display).
     * <p>
     * Synchronizes HUD values with current character state. This is called
     * every frame after all game logic updates.
     * </p>
     */
    private void updateHUD() {

        if (timerDisplay != null) {
            timerDisplay.updateTime(remainingTime);
        }

        if (healthBar1 != null && healthBar2 != null) {

            Character c1 = players.get(0).getCharacter();
            Character c2 = players.get(1).getCharacter();

            healthBar1.updateHp(c1.getCurrentHp());
            healthBar2.updateHp(c2.getCurrentHp());

            healthBar1.updateEnergy(c1.getCurrentEnergy());
            healthBar2.updateEnergy(c2.getCurrentEnergy());
        }
    }

    /**
     * Renders all game elements on screen.
     * <p>
     * Called once per frame after all fixed updates complete.
     * Delegates to each player's render method.
     * </p>
     */
    private void render() {
        players.forEach(Player::render);
    }

    /**
     * Checks for match-ending conditions: K.O., timeout, or draw.
     * <p>
     * Priority:
     * 1. If either player's HP drops to 0 or below, they lose
     * 2. If time runs out (0 seconds), the player with more HP wins
     * 3. If both players have equal HP at timeout, it's a draw
     * 
     * When a win/loss condition is detected, triggers the appropriate
     * animations and end-game sequence.
     * </p>
     */
    private void checkGameEnd() {
        if (endSequenceStarted) return;

        Character c1 = players.get(0).getCharacter();
        Character c2 = players.get(1).getCharacter();

        // K.O. Player 1
        if (c1.getCurrentHp() <= 0) {
            endSequenceStarted = true;
            System.out.println("[GameController] P1 K.O. → Triggering death + P2 win");
            
            c1.triggerDeath();
            c2.triggerWin();
            
            endGame(GameEndEvent.ResultType.PLAYER2_WIN);
            return;
        }
        
        // K.O. Player 2
        if (c2.getCurrentHp() <= 0) {
            endSequenceStarted = true;
            System.out.println("[GameController] P2 K.O. → Triggering death + P1 win");
            
            c2.triggerDeath();
            c1.triggerWin();
            
            endGame(GameEndEvent.ResultType.PLAYER1_WIN);
            return;
        }
        
        // Timeout
        if (remainingTime <= 0 && !endSequenceStarted) {
            endSequenceStarted = true;
            System.out.println("[GameController] Time expired → Comparing HP");

            if (c1.getCurrentHp() > c2.getCurrentHp()) {
                c1.triggerWin();
                c2.triggerDeath();
                endGame(GameEndEvent.ResultType.PLAYER1_WIN);
            } else if (c2.getCurrentHp() > c1.getCurrentHp()) {
                c2.triggerWin();
                c1.triggerDeath();
                endGame(GameEndEvent.ResultType.PLAYER2_WIN);
            } else {
                // Draw: both players have equal HP
                endGame(GameEndEvent.ResultType.DRAW);
            }
        }
    }

    /**
     * Initiates the end-game sequence with the specified result type.
     * <p>
     * Stops the main game loop and creates a GameEndEvent to display
     * the match result and trigger any post-game animations.
     * </p>
     * 
     * @param resultType the match outcome (PLAYER1_WIN, PLAYER2_WIN, or DRAW)
     */
    private void endGame(GameEndEvent.ResultType resultType) {
        if (gameEnded) {
            return;
        }

        gameEnded = true;
        System.out.println("[GameController] ========== MATCH END ==========");
        System.out.println("[GameController] Result: " + resultType);

        Player c1 = players.get(0);
        Player c2 = players.get(1);

        GameEndEvent event = new GameEndEvent(
            resultType,
            c1,
            c2,
            gamePane,
            gameWidth,
            menuGame,
            this
        );
        
        event.execute();
    }

    /**
     * Starts the game loop animation timer.
     * <p>
     * This should be called once the scene is fully initialized and ready
     * for rendering. Calling start() multiple times has no effect if the
     * loop is already running.
     * </p>
     */
    public void start() {
        if (gameLoop != null) {
            gameLoop.start();
        }
    }

    /**
     * Stops the game loop animation timer and clears active projectiles.
     * <p>
     * Used when pausing the game or returning to the main menu.
     * </p>
     */
    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
            projectileManager.clear();
        }
    }

    // ==================== INPUT HANDLING ====================
    
    /**
     * Processes a key press event.
     * <p>
     * When the game has ended, all input is blocked to prevent interference
     * with end-game animations. During active gameplay, the key is added
     * to the pressed keys set and delegated to players for handling.
     * </p>
     * 
     * @param code the JavaFX key code that was pressed
     */
    public void handleKeyPressed(KeyCode code) {
        if (gameEnded) {
            System.out.println("[GameController] Input blocked (match ended)");
            return;
        }
        
        pressedKeys.add(code);
        players.forEach(p -> p.handleKeyPressed(code, pressedKeys, gamePane));
    }

    /**
     * Processes a key release event.
     * <p>
     * During active gameplay, removes the key from the pressed set and
     * notifies players. When the game has ended, input is ignored.
     * </p>
     * 
     * @param code the JavaFX key code that was released
     */
    public void handleKeyReleased(KeyCode code) {
        if (gameEnded) {
            return;
        }
        
        pressedKeys.remove(code);
        players.forEach(p -> p.handleKeyReleased(code, pressedKeys));
    }

    // ==================== GETTERS / SETTERS ====================
    
    /**
     * Gets a player by index (0 for player 1, 1 for player 2).
     * 
     * @param index the player index
     * @return the Player object
     */
    public Player getPlayer(int index) {
        return players.get(index);
    }

    /**
     * Gets the remaining time in the current round.
     * 
     * @return remaining seconds
     */
    public int getRemainingTime() {
        return remainingTime;
    }

    /**
     * Checks if the match has ended.
     * 
     * @return true if the match is over
     */
    public boolean isGameEnded() {
        return gameEnded;
    }

    /**
     * Sets the timer display HUD element.
     * 
     * @param timerDisplay the TimerDisplay to update
     */
    public void setTimerDisplay(TimerDisplay timerDisplay) {
        this.timerDisplay = timerDisplay;
    }

    /**
     * Sets the health bar HUD elements for both players.
     * 
     * @param h1 health bar for player 1
     * @param h2 health bar for player 2
     */
    public void setHealthBars(HealthBar h1, HealthBar h2) {
        this.healthBar1 = h1;
        this.healthBar2 = h2;
    }

    /**
     * Sets the pause menu reference.
     * 
     * @param menuGame the pause menu instance
     */
    public void setMenuGame(MenuGame menuGame) {
        this.menuGame = menuGame;
    }
}