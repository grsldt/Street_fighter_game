package com.streetfighter2d;

import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.streetfighter2d.character.Character;
import com.streetfighter2d.enums.AttackType;

import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

/**
 * Wrapper representing a player with their character and input controls.
 * <p>
 * This class bridges keyboard input to character actions, including:
 * - Movement and jumping
 * - Dashing and directional control
 * - Attack input detection with multi-tap system
 * - Blocking and taunting
 * - Direction flipping
 * </p>
 * <p>
 * The attack input system uses a tap-counting mechanism: tapping the same
 * button multiple times within 300ms triggers different attack strengths
 * (e.g., Punch 1, Punch 2, Punch 3). This creates an accessible combo system
 * based on timing rather than complex button sequences.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 * @see AttackType
 */
public class Player {
    
    protected final Character character;
    private final String playerName;
    
    // ==================== CONTROLS ====================
    
    private final KeyCode leftKey;
    private final KeyCode rightKey;
    private final KeyCode jumpKey;
    private final KeyCode dashKey;
    private final KeyCode flipKey;
    private final KeyCode punchKey;
    private final KeyCode kickKey;
    private final KeyCode special1Key;
    private final KeyCode special2Key;
    private final KeyCode special3Key;
    private final KeyCode blockKey;
    private final KeyCode tauntKey;
    
    // ==================== TAP SYSTEM FOR ATTACKS ====================
    
    /** Window in milliseconds for multi-tap detection */
    private static final long TAP_WINDOW_MS = 300;
    
    private long lastPunchTapTime = 0;
    private int punchTapCount = 0;
    private ScheduledExecutorService punchExecutor;
    
    private long lastKickTapTime = 0;
    private int kickTapCount = 0;
    private ScheduledExecutorService kickExecutor;
    
    /**
     * Creates a new player with their character and keybindings.
     * 
     * @param character the Character instance for this player
     * @param playerName the player's display name/pseudo
     * @param leftKey key code for moving left/backward
     * @param rightKey key code for moving right/forward
     * @param jumpKey key code for jumping
     * @param dashKey key code for dashing
     * @param flipKey key code for flipping direction
     * @param punchKey key code for punching attacks
     * @param kickKey key code for kicking attacks
     * @param special1Key key code for special attack 1
     * @param special2Key key code for special attack 2
     * @param special3Key key code for special attack 3
     * @param blockKey key code for blocking
     * @param tauntKey key code for taunting
     */
    public Player(Character character, String playerName, 
                  KeyCode leftKey, KeyCode rightKey, 
                  KeyCode jumpKey, KeyCode dashKey, KeyCode flipKey,
                  KeyCode punchKey, KeyCode kickKey, 
                  KeyCode special1Key, KeyCode special2Key, KeyCode special3Key,
                  KeyCode blockKey, KeyCode tauntKey) {
        
        this.character = character;
        this.playerName = playerName;
        this.leftKey = leftKey;
        this.rightKey = rightKey;
        this.jumpKey = jumpKey;
        this.dashKey = dashKey;
        this.flipKey = flipKey;
        this.punchKey = punchKey;
        this.kickKey = kickKey;
        this.special1Key = special1Key;
        this.special2Key = special2Key;
        this.special3Key = special3Key;
        this.blockKey = blockKey;
        this.tauntKey = tauntKey;
    }
    
    // ==================== INPUT HANDLING ====================
    
    /**
     * Handles continuous input from pressed keys.
     * <p>
     * This is called every frame to process keys that are held down,
     * such as directional movement and blocking. One-time key presses
     * are handled in handleKeyPressed() instead.
     * </p>
     * 
     * @param pressedKeys the set of currently pressed key codes
     * @param pane the game pane for boundary checking
     */
    public void handleInput(Set<KeyCode> pressedKeys, Pane pane) {
        
        if (pressedKeys.contains(flipKey)) {
            character.flipDirection();
            pressedKeys.remove(flipKey);
            return;
        }
        
        // Block only if not in hitstun
        if (pressedKeys.contains(blockKey) && !character.isInHitstun()) {
            character.startBlock();
            return;
        }

        if (pressedKeys.contains(tauntKey)) {
            character.startTaunt();
            return;
        }
        
        if (canMove()) {
            if (pressedKeys.contains(rightKey)) {
                character.moveForward(pane);
            } else if (pressedKeys.contains(leftKey)) {
                character.moveBackward(pane);
            }
        }
    }
    
    /**
     * Checks if the character is in a state that allows movement.
     * <p>
     * Movement is blocked during: dashing, jumping, attacking,
     * hitstun, or when dead.
     * </p>
     * 
     * @return true if the character can move
     */
    private boolean canMove() {
        return !character.isDashing() 
            && !character.isJumping() 
            && !character.isAttacking() 
            && !character.isInHitstun()
            && !character.isDead();
    }
    
    /**
     * Handles a key press event (one-time trigger).
     * <p>
     * Processes attacks, jumps, dashes, and other one-time actions.
     * Respects state constraints (e.g., cannot attack while jumping or dashing).
     * </p>
     * 
     * @param code the key code that was pressed
     * @param pressedKeys the current set of pressed keys
     * @param pane the game pane for movement calculations
     */
    public void handleKeyPressed(KeyCode code, Set<KeyCode> pressedKeys, Pane pane) {
        
        if (code == jumpKey) {
            handleJump(pressedKeys);
            return;
        }
        
        if (code == dashKey) {
            handleDash(pressedKeys, pane);
            return;
        }
        
        if (code == punchKey) {
            if (canAttack()) {
                handlePunchTap();
            }
            return;
        }
        
        if (code == kickKey) {
            if (canAttack()) {
                handleKickTap();
            }
            return;
        }
        
        if (code == special1Key) {
            if (canAttack()) {
                executeAttack(AttackType.SPECIAL_1);
            }
            return;
        }
        
        if (code == special2Key) {
            if (canAttack()) {
                executeAttack(AttackType.SPECIAL_2);
            }
            return;
        }
        
        if (code == special3Key) {
            if (canAttack()) {
                executeAttack(AttackType.SPECIAL_3);
            }
        }
    }
    
    /**
     * Checks if the character is in a state that allows attacks.
     * <p>
     * Attacks are blocked during: jumping, dashing, hitstun, or death.
     * </p>
     * 
     * @return true if the character can perform attacks
     */
    private boolean canAttack() {
        return !character.isJumping() 
            && !character.isDashing() 
            && !character.isInHitstun()
            && !character.isDead();
    }
    
    /**
     * Handles a key release event.
     * <p>
     * Used for stopping continuous actions like movement, blocking, and taunting.
     * </p>
     * 
     * @param code the key code that was released
     * @param pressedKeys the current set of pressed keys
     */
    public void handleKeyReleased(KeyCode code, Set<KeyCode> pressedKeys) {
        
        if (code == leftKey || code == rightKey) {
            if (!pressedKeys.contains(leftKey) && !pressedKeys.contains(rightKey)) {
                character.stopMoving();
            }
        }
        
        if (code == blockKey) {
            character.stopBlock();
        }

        if (code == tauntKey) {
            character.stopTaunt();
        }
    }
    
    // ==================== JUMP AND DASH ====================
    
    /**
     * Handles jump input with directional variants.
     * <p>
     * If a movement key is held during the jump, performs a directional
     * jump (forward or backward) instead of neutral jump.
     * </p>
     * 
     * @param pressedKeys the current set of pressed keys
     */
    private void handleJump(Set<KeyCode> pressedKeys) {
        boolean forwardPressed = pressedKeys.contains(rightKey);
        boolean backwardPressed = pressedKeys.contains(leftKey);
        
        if (forwardPressed) {
            character.jumpForward();
        } else if (backwardPressed) {
            character.jumpBackward();
        } else {
            character.jump();
        }
    }
    
    /**
     * Handles dash input with directional variants.
     * <p>
     * If a movement key is held during the dash, performs a directional
     * dash. If no direction is held, the dash is not performed.
     * </p>
     * 
     * @param pressedKeys the current set of pressed keys
     * @param pane the game pane for boundary checking
     */
    private void handleDash(Set<KeyCode> pressedKeys, Pane pane) {
        boolean forwardPressed = pressedKeys.contains(rightKey);
        boolean backwardPressed = pressedKeys.contains(leftKey);
        
        if (forwardPressed) {
            character.dashForward(pane);
        } else if (backwardPressed) {
            character.dashBackward(pane);
        }
    }
    
    // ==================== MULTI-TAP ATTACK SYSTEM ====================
    
    /**
     * Handles a punch key press with multi-tap detection.
     * <p>
     * Increments the tap counter if pressed within the tap window (300ms),
     * otherwise resets to 1. Schedules the actual attack execution after
     * the tap window expires to detect if more taps are coming.
     * </p>
     */
    private void handlePunchTap() {
        long now = System.currentTimeMillis();
        
        if (punchExecutor != null && !punchExecutor.isShutdown()) {
            punchExecutor.shutdownNow();
        }
        
        if (now - lastPunchTapTime < TAP_WINDOW_MS) {
            punchTapCount++;
        } else {
            punchTapCount = 1;
        }
        
        lastPunchTapTime = now;
        
        punchExecutor = Executors.newSingleThreadScheduledExecutor();
        punchExecutor.schedule(() -> {
            Platform.runLater(this::executePunch);
        }, TAP_WINDOW_MS, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Executes a punch attack based on tap count.
     * <p>
     * - 1 tap: Punch 1 (light)
     * - 2 taps: Punch 2 (medium)
     * - 3+ taps: Punch 3 (heavy)
     * </p>
     */
    private void executePunch() {
        if (punchTapCount == 0) return;
        
        AttackType attackType;
        
        attackType = switch (punchTapCount) {
            case 1 -> selectAvailableAttack(
                    AttackType.PUNCH_1,
                    AttackType.PUNCH_2,
                    AttackType.PUNCH_3
            );
            case 2 -> selectAvailableAttack(
                    AttackType.PUNCH_2,
                    AttackType.PUNCH_3,
                    AttackType.PUNCH_1
            );
            default -> selectAvailableAttack(
                    AttackType.PUNCH_3,
                    AttackType.PUNCH_1,
                    AttackType.PUNCH_2
            );
        };
        
        executeAttack(attackType);
        punchTapCount = 0;
        
        if (punchExecutor != null) {
            punchExecutor.shutdown();
        }
    }
    
    /**
     * Handles a kick key press with multi-tap detection.
     * <p>
     * Works identically to punch tapping, but for kick attacks.
     * </p>
     */
    private void handleKickTap() {
        long now = System.currentTimeMillis();
        
        if (kickExecutor != null && !kickExecutor.isShutdown()) {
            kickExecutor.shutdownNow();
        }
        
        if (now - lastKickTapTime < TAP_WINDOW_MS) {
            kickTapCount++;
        } else {
            kickTapCount = 1;
        }
        
        lastKickTapTime = now;
        
        kickExecutor = Executors.newSingleThreadScheduledExecutor();
        kickExecutor.schedule(() -> {
            Platform.runLater(this::executeKick);
        }, TAP_WINDOW_MS, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Executes a kick attack based on tap count.
     * <p>
     * - 1 tap: Kick 1 (light)
     * - 2 taps: Kick 2 (medium)
     * - 3+ taps: Kick 3 (heavy)
     * </p>
     */
    private void executeKick() {
        if (kickTapCount == 0) return;
        
        AttackType attackType;
        
        attackType = switch (kickTapCount) {
            case 1 -> selectAvailableAttack(
                    AttackType.KICK_1,
                    AttackType.KICK_2,
                    AttackType.KICK_3
            );
            case 2 -> selectAvailableAttack(
                    AttackType.KICK_2,
                    AttackType.KICK_3,
                    AttackType.KICK_1
            );
            default -> selectAvailableAttack(
                    AttackType.KICK_3,
                    AttackType.KICK_1,
                    AttackType.KICK_2
            );
        };
        
        executeAttack(attackType);
        kickTapCount = 0;
        
        if (kickExecutor != null) {
            kickExecutor.shutdown();
        }
    }
    
    // ==================== ATTACK EXECUTION ====================
    
    /**
     * Selects the primary attack if available, otherwise fallback to secondary.
     * <p>
     * This provides a fallback mechanism in case a character doesn't have
     * all attack variations defined.
     * </p>
     * 
     * @param primary the preferred attack type
     * @param secondary fallback if primary unavailable
     * @param tertiary fallback if secondary unavailable
     * @return an available AttackType
     */
    private AttackType selectAvailableAttack(AttackType primary, 
                                            AttackType secondary, 
                                            AttackType tertiary) {
        if (character.getAttackConfig().hasAttack(primary)) {
            return primary;
        } else if (character.getAttackConfig().hasAttack(secondary)) {
            return secondary;
        } else if (character.getAttackConfig().hasAttack(tertiary)) {
            return tertiary;
        }
        
        System.out.println("[WARNING] " + playerName + " has no available attack!");
        return primary;
    }
    
    /**
     * Executes an attack action on the character.
     * 
     * @param attackType the type of attack to perform
     */
    private void executeAttack(AttackType attackType) {
        if (character.getAttackConfig().hasAttack(attackType)) {
            character.attack(attackType);
        } else {
            System.out.println("[" + playerName + "] Attack " + attackType + " not available");
        }
    }
    
    // ==================== UPDATE & RENDER ====================
    
    /**
     * Updates the player and their character for the current frame.
     * 
     * @param dt the timestep in seconds (1/60)
     */
    public void update(double dt) {
        character.update(dt);
    }
    
    /**
     * Renders the player's character graphics.
     */
    public void render() {
        character.render();
    }
    
    // ==================== GETTERS ====================
    
    /**
     * Gets this player's character.
     * 
     * @return the Character instance
     */
    public Character getCharacter() {
        return character;
    }
    
    /**
     * Gets this player's display name.
     * 
     * @return the player's pseudo/username
     */
    public String getPlayerName() {
        return playerName;
    }
    
    // ==================== CLEANUP ====================
    
    /**
     * Cleans up resources used by this player.
     * <p>
     * Shuts down the scheduled executor services used for attack tap timing.
     * Should be called when the game ends or the player disconnects.
     * </p>
     */
    public void cleanup() {
        if (punchExecutor != null && !punchExecutor.isShutdown()) {
            punchExecutor.shutdownNow();
        }
        if (kickExecutor != null && !kickExecutor.isShutdown()) {
            kickExecutor.shutdownNow();
        }
    }
}