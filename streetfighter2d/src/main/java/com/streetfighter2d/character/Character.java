package com.streetfighter2d.character;

import java.util.List;

import com.streetfighter2d.character.actions.ActionBehavior;
import com.streetfighter2d.character.actions.AttackAction;
import com.streetfighter2d.character.actions.BlockAction;
import com.streetfighter2d.character.actions.DashAction;
import com.streetfighter2d.character.actions.DeathAction;
import com.streetfighter2d.character.actions.HitAction;
import com.streetfighter2d.character.actions.IdleAction;
import com.streetfighter2d.character.actions.JumpAction;
import com.streetfighter2d.character.actions.TauntAction;
import com.streetfighter2d.character.actions.WalkAction;
import com.streetfighter2d.character.actions.WinAction;
import com.streetfighter2d.combat.AttackHitbox;
import com.streetfighter2d.combat.Projectile;
import com.streetfighter2d.enums.AttackType;
import com.streetfighter2d.enums.CharacterState;
import com.streetfighter2d.ui.HealthBar;

import javafx.geometry.Point2D;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

/**
 * Represents a playable character in the Street Fighter 2D game.
 * <p>
 * This class manages all character behaviors, including:
 * <ul>
 *   <li>Movement (walk, dash, jump)</li>
 *   <li>Attacks (punches, kicks, specials)</li>
 *   <li>Defense (block, hitstun)</li>
 *   <li>Health and energy management</li>
 *   <li>Animations and visual rendering</li>
 * </ul>
 * </p>
 * 
 * <p><b>Combat System:</b></p>
 * <p>
 * The character can take damage via {@link #takeDamage(double, AttackType)}.
 * When two characters attack simultaneously, they perform a "trade":
 * both take damage without entering hitstun, allowing combat continuity.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see CharacterBehavior
 * @see CharacterTemplate
 */
public class Character implements CharacterBehavior {

    private final CharacterTemplate template;
    private double currentHp;
    private double currentEnergy;

    private Point2D position;
    private boolean facingRight;
    private final double tauntDuration;
    private final double GROUND_Y;
    private final Pane gamePane;
    private boolean loopTaunt = false;

    private final ImageView view;
    private final AnimationController animator;
    private boolean needsAlignment = true;
    private int alignmentAttempts = 0;

    private ActionBehavior currentAction;
    private final IdleAction idleAction;
    private boolean isRealJump = false;

    private final AttackConfig attackConfig;
    private boolean isBlocking = false;
    private boolean isInHitstun = false;
    private boolean isDead = false;

    private HealthBar healthBar;

    /**
     * Constructs a new character with the specified parameters.
     * 
     * @param template The character template containing stats and assets
     * @param startFacingRight true if the character faces right, false otherwise
     * @param position The initial position of the character in the world
     * @param gamePane The game pane where the character will be displayed
     * @param taunt The taunt animation duration in seconds
     */
    public Character(CharacterTemplate template, boolean startFacingRight,
                     Point2D position, Pane gamePane, double taunt) {
        this.template = template;
        this.currentHp = template.getMaxHp();
        this.currentEnergy = template.getMaxEnergy();
        this.GROUND_Y = position.getY();
        this.gamePane = gamePane;
        this.position = position;
        this.facingRight = startFacingRight;
        this.tauntDuration = taunt;

        this.view = new ImageView();
        this.view.setFitHeight(450 * template.getScale());
        this.view.setPreserveRatio(true);

        this.animator = new AnimationController(view);
        loadAnimations(template.getAssetPath());

        this.idleAction = new IdleAction();
        this.currentAction = idleAction;
        playCurrentAction();

        this.view.setScaleX(startFacingRight ? -1 : 1);
        updatePosition();

        this.attackConfig = loadAttackConfig(template.getName());

        System.out.println("Character created: " + template.getDisplayName()
                + " | HP: " + currentHp + " | Energy: " + currentEnergy);
    }

    /**
     * Associates a health and energy bar with this character.
     * <p>
     * This bar will be automatically updated when the character's
     * health and energy change.
     * </p>
     * 
     * @param healthBar The health bar to associate with the character
     */
    public void setHealthBar(HealthBar healthBar) {
        this.healthBar = healthBar;
        System.out.println("[debug][" + getName() + "] HealthBar linked to character.");
    }

    /**
     * Returns the health bar associated with this character.
     * 
     * @return The health bar, or null if none is associated
     */
    public HealthBar getHealthBar() {
        return healthBar;
    }

    /**
     * Loads the character-specific attack configuration.
     * 
     * @param characterName The character's name
     * @return The corresponding attack configuration
     */
    private AttackConfig loadAttackConfig(String characterName) {
        return switch (characterName.toLowerCase()) {
            case "akuma", "akuna-ma-tata" -> AttackConfig.createAkumaConfig();
            case "chun", "chef-li" -> AttackConfig.createChunConfig();
            default -> AttackConfig.createAkumaConfig();
        };
    }

    /**
     * Inflicts damage to the character.
     * <p>
     * This method automatically handles:
     * <ul>
     *   <li>Damage reduction when blocking</li>
     *   <li>Triggering hitstun (if applicable)</li>
     *   <li>The "trade" system during simultaneous attacks</li>
     *   <li>Character death if HP reaches 0</li>
     * </ul>
     * </p>
     * 
     * <p><b>Special Rules:</b></p>
     * <ul>
     *   <li>If blocking a punch/kick: reduced damage, no hitstun</li>
     *   <li>If attacking at the same time: full damage, no hitstun (trade)</li>
     *   <li>If already in hitstun: damage is applied but no new hitstun</li>
     * </ul>
     * 
     * @param amount The amount of damage to inflict (before reduction)
     * @param attackType The type of attack (PUNCH, KICK, SPECIAL)
     */
    @Override
    public void takeDamage(double amount, AttackType attackType) {
        if (isDead) return;
        
        boolean wasBlocking = isBlocking && currentAction instanceof BlockAction;
        
        if (wasBlocking) {
            BlockAction blockAction = (BlockAction) currentAction;
            double reduction = blockAction.getDamageReduction();
            amount *= (1.0 - reduction);
            System.out.println(template.getDisplayName() + " blocked! Reduced damage: " + amount);
        }
        if (amount > 0 && template.getSound() != null) {
            template.getSound().playDamage();
        }
        
        currentHp = Math.max(0, currentHp - amount);
        System.out.println(template.getDisplayName() + " took " + amount + " damage. HP: " + (int)currentHp + "/" + (int)template.getMaxHp());
        
        // If blocking or attacking, no hitstun (trade or block)
        if (currentHp > 0 && !(currentAction instanceof HitAction)) {
            boolean shouldTriggerHit = true;
            
            // Trade: if attacking at the same time, no hitstun
            if (currentAction instanceof AttackAction) {
                shouldTriggerHit = false;
                System.out.println(template.getDisplayName() + " traded hits! No hitstun.");
            }
            
            // Block: blocked punch/kick don't cause hitstun
            if (wasBlocking) {
                if (attackType == AttackType.PUNCH_1 || attackType == AttackType.PUNCH_2 || 
                    attackType == AttackType.PUNCH_3 || attackType == AttackType.KICK_1 || 
                    attackType == AttackType.KICK_2 || attackType == AttackType.KICK_3) {
                    shouldTriggerHit = false;
                    System.out.println(template.getDisplayName() + " blocked the hit! No hitstun.");
                }
            }
            
            if (shouldTriggerHit) {
                triggerHit(attackType);
            }
        } else if (currentHp <= 0 && !isDead) {
            triggerDeath();
        }
    }
    
    /**
     * Triggers the hitstun state for this character.
     * <p>
     * Hitstun is the state where the character is temporarily stunned
     * after receiving a hit. The duration and knockback intensity
     * depend on the type of attack received.
     * </p>
     * 
     * @param attackType The type of attack that caused the hitstun
     */
    private void triggerHit(AttackType attackType) {
        boolean knockbackRight = !facingRight;
        CharacterState hitState = getHitStateForAttack(attackType);
        HitAction hitAction = new HitAction(knockbackRight, hitState, attackType);
        setAction(hitAction);
        isInHitstun = true;
    }

    /**
     * Determines the hitstun animation state based on the attack type received.
     * 
     * @param attackType The attack type
     * @return The corresponding hitstun state (HIT_PUNCH, HIT_KICK, HIT_SPECIAL)
     */
    private CharacterState getHitStateForAttack(AttackType attackType) {
        return switch (attackType) {
            case PUNCH_1, PUNCH_2, PUNCH_3 -> CharacterState.HIT_PUNCH;
            case KICK_1, KICK_2, KICK_3 -> CharacterState.HIT_KICK;
            case SPECIAL_1, SPECIAL_2, SPECIAL_3 -> CharacterState.HIT_SPECIAL;
            default -> CharacterState.HIT_PUNCH;
        };
    }
    
    /**
     * Triggers the character's death animation.
     * <p>
     * This method is automatically called when HP reaches 0.
     * The character can no longer perform any action after death.
     * </p>
     */
    public void triggerDeath() {
        if (isDead) return;

        isDead = true;
        isInHitstun = false;
        DeathAction deathAction = new DeathAction();
        setAction(deathAction);

        System.out.println(template.getDisplayName() + " is dead!");
    }

    /**
     * Triggers the character's victory animation.
     * <p>
     * Also plays the victory music and stops the combat music.
     * </p>
     */
    public void triggerWin() {
        if (isDead) return;

        isInHitstun = false;
        isBlocking = false;
        loopTaunt = false;

        com.streetfighter2d.sound.SoundManager.stop();

        if (template.getSound() != null) {
            System.out.println("[WIN] template.getSound() != null, calling playWin()");
            template.getSound().playWin();
        }else {
        System.out.println("[WIN][ERROR] template.getSound() == null for " + template.getDisplayName());
        }

        WinAction winAction = new WinAction();
        setAction(winAction);

        System.out.println(template.getDisplayName() + " wins!");
    }

    /**
     * Consumes energy.
     * 
     * @param amount The amount of energy to consume
     */
    public void useEnergy(double amount) {
        currentEnergy = Math.max(0, currentEnergy - amount);
    }

    /**
     * Recharges the character's energy.
     * 
     * @param amount The amount of energy to recharge
     */
    public void rechargeEnergy(double amount) {
        currentEnergy = Math.min(template.getMaxEnergy(), currentEnergy + amount);
    }

    /**
     * Returns the character's display name.
     * 
     * @return The character's name
     */
    public String getName() {
        return template.getDisplayName();
    }

    /**
     * Returns the character's current health points.
     * 
     * @return The current HP
     */
    public double getCurrentHp() {
        return currentHp;
    }

    /**
     * Returns the character's maximum health points.
     * 
     * @return The maximum HP
     */
    public double getMaxHp() {
        return template.getMaxHp();
    }

    /**
     * Returns the character's current energy.
     * 
     * @return The current energy
     */
    public double getCurrentEnergy() {
        return currentEnergy;
    }

    /**
     * Returns the character's maximum energy.
     * 
     * @return The maximum energy
     */
    public double getMaxEnergy() {
        return template.getMaxEnergy();
    }

    /**
     * Returns the character template.
     * 
     * @return The associated CharacterTemplate
     */
    public CharacterTemplate getTemplate() {
        return template;
    }

    /**
     * Aligns the character to the ground based on their visual height.
     * <p>
     * This method is automatically called at the beginning to adjust
     * the character's Y position once the image is loaded.
     * </p>
     */
    private void alignToGround() {
        alignmentAttempts++;
        double visualHeight = view.getBoundsInParent().getHeight();

        if (visualHeight > 0) {
            double adjustedY = GROUND_Y - visualHeight;
            position = new Point2D(position.getX(), adjustedY);
            updatePosition();
            needsAlignment = false;
            System.out.println(getName() + " aligned to ground. Visual Height: " + visualHeight + ", Final Y: " + adjustedY);
        } else if (alignmentAttempts > 60) {
            needsAlignment = false;
            System.out.println(getName() + " alignment failed - image not loaded");
        }
    }

    /**
     * Loads all character animations from the file system.
     * 
     * @param assetPath The path to the folder containing the character's assets
     */
    private void loadAnimations(String assetPath) {
        animator.addAnimation(CharacterState.IDLE, assetPath + "/neutral");
        animator.addAnimation(CharacterState.WALK_BACKWARD, assetPath + "/move backward");
        animator.addAnimation(CharacterState.WALK_FORWARD, assetPath + "/move forward");
        animator.addAnimation(CharacterState.DASH_FORWARD, assetPath + "/dash forward");
        animator.addAnimation(CharacterState.DASH_BACKWARD, assetPath + "/dash backward");
        animator.addAnimation(CharacterState.JUMP, assetPath + "/jump");
        animator.addAnimation(CharacterState.JUMP_FORWARD, assetPath + "/jump forward");
        animator.addAnimation(CharacterState.JUMP_BACKWARD, assetPath + "/jump backward");

        tryLoadAnimation(CharacterState.HIT_PUNCH, assetPath + "/hit/punch");
        tryLoadAnimation(CharacterState.HIT_KICK, assetPath + "/hit/kick");
        tryLoadAnimation(CharacterState.HIT_SPECIAL, assetPath + "/hit/special");
        tryLoadAnimation(CharacterState.BLOCK, assetPath + "/block");
        tryLoadAnimation(CharacterState.TAUNT, assetPath + "/taunt");
        tryLoadAnimation(CharacterState.WIN, assetPath + "/win");
        tryLoadAnimation(CharacterState.DEATH, assetPath + "/death");

        tryLoadAnimation(CharacterState.PUNCH_1, assetPath + "/attacks/punch/1");
        tryLoadAnimation(CharacterState.PUNCH_2, assetPath + "/attacks/punch/2");
        tryLoadAnimation(CharacterState.PUNCH_3, assetPath + "/attacks/punch/3");

        tryLoadAnimation(CharacterState.KICK_1, assetPath + "/attacks/kick/1");
        tryLoadAnimation(CharacterState.KICK_2, assetPath + "/attacks/kick/2");
        tryLoadAnimation(CharacterState.KICK_3, assetPath + "/attacks/kick/3");

        tryLoadAnimation(CharacterState.SPECIAL_1, assetPath + "/attacks/special_1");
        tryLoadAnimation(CharacterState.SPECIAL_2, assetPath + "/attacks/special_2");
        tryLoadAnimation(CharacterState.SPECIAL_3, assetPath + "/attacks/special_3");
    }

    /**
     * Attempts to load an optional animation.
     * <p>
     * If the animation doesn't exist, it is simply ignored without error.
     * </p>
     * 
     * @param state The character state for this animation
     * @param path The path to the folder containing the frames
     */
    private void tryLoadAnimation(CharacterState state, String path) {
        try {
            animator.addAnimation(state, path);
        } catch (Exception e) {
            // Ignore if animation doesn't exist
        }
    }

    /**
     * Updates the character's visual position on screen.
     */
    private void updatePosition() {
        view.setTranslateX(position.getX());
        view.setTranslateY(position.getY());
    }

    /**
     * Changes the character's current action.
     * <p>
     * This method automatically handles:
     * <ul>
     *   <li>Stopping the previous action</li>
     *   <li>Checking interruptibility</li>
     *   <li>Starting the new action</li>
     *   <li>Launching the corresponding animation</li>
     * </ul>
     * </p>
     * 
     * @param newAction The new action to perform
     */
    private void setAction(ActionBehavior newAction) {
        if (currentAction != null
                && !(newAction instanceof WalkAction)
                && currentAction.getClass().equals(newAction.getClass())
                && currentAction.getAnimationState() == newAction.getAnimationState()) {
            return;
        }

        if (currentAction != null && !currentAction.isInterruptible()) {
            return;
        }

        if (currentAction != null) {
            currentAction.stop();
        }

        currentAction = newAction;
        currentAction.start(position, facingRight, gamePane);
        playCurrentAction();
    }

    /**
     * Plays the animation corresponding to the current action.
     */
    private void playCurrentAction() {
        CharacterState state = currentAction.getAnimationState();
        int frameCount = animator.getFrameCount(state);
        int frameDuration = currentAction.getFrameDuration(frameCount);
        animator.play(state, frameDuration);
    }

    /**
     * Flips the character's direction (left/right).
     */
    public void flipDirection() {
        if (!currentAction.isInterruptible() || isDead) return;
        facingRight = !facingRight;
        view.setScaleX(facingRight ? -1 : 1);
        playCurrentAction();
    }

    /**
     * Sets a new position for the character.
     * 
     * @param newPosition The new position in the world
     */
    public void setPosition(Point2D newPosition) {
        this.position = newPosition;
        updatePosition();
    }

    /**
     * Returns the width of the character's bounding box.
     * 
     * @return The width in pixels
     */
    public double getWidth() {
        return view.getBoundsInParent().getWidth();
    }

    /**
     * Returns the height of the character's bounding box.
     * 
     * @return The height in pixels
     */
    public double getHeight() {
        return view.getBoundsInParent().getHeight();
    }

    /**
     * Moves the character forward.
     * 
     * @param pane The game pane
     */
    @Override
    public void moveForward(Pane pane) {
        if (isDead) return;
        WalkAction walkAction = new WalkAction(template.getMoveSpeed(), true);
        setAction(walkAction);
    }

    /**
     * Moves the character backward.
     * 
     * @param pane The game pane
     */
    @Override
    public void moveBackward(Pane pane) {
        if (isDead) return;
        WalkAction walkAction = new WalkAction(template.getMoveSpeed(), false);
        setAction(walkAction);
    }

    /**
     * Stops the character's movement and returns to idle state.
     */
    @Override
    public void stopMoving() {
        if (currentAction.isInterruptible() && !isDead) {
            setAction(idleAction);
        }
    }

    /**
     * Makes the character dash forward.
     * 
     * @param pane The game pane
     */
    public void dashForward(Pane pane) {
        if (isDead) return;
        DashAction dashAction = new DashAction(true);
        setAction(dashAction);
    }

    /**
     * Makes the character dash backward.
     * 
     * @param pane The game pane
     */
    public void dashBackward(Pane pane) {
        if (isDead) return;
        DashAction dashAction = new DashAction(false);
        setAction(dashAction);
    }

    /**
     * Makes the character jump vertically.
     */
    @Override
    public void jump() {
        if (isJumping() || isDead) return;
        isRealJump = true;
        JumpAction jumpAction = new JumpAction(JumpAction.JumpType.VERTICAL);

        if (template.getSound() != null) {
            template.getSound().playJump();
        }

        setAction(jumpAction);
    }

    /**
     * Makes the character jump forward.
     */
    public void jumpForward() {
        if (isJumping() || isDead) return;
        isRealJump = true;
        JumpAction jumpAction = new JumpAction(JumpAction.JumpType.FORWARD);

        if (template.getSound() != null) {
            template.getSound().playJump();
        }

        setAction(jumpAction);
    }

    /**
     * Makes the character jump backward.
     */
    public void jumpBackward() {
        if (isJumping() || isDead) return;
        isRealJump = true;
        JumpAction jumpAction = new JumpAction(JumpAction.JumpType.BACKWARD);

        if (template.getSound() != null) {
            template.getSound().playJump();
        }

        setAction(jumpAction);
    }

    /**
     * Performs an attack according to the specified type.
     * <p>
     * This method automatically checks:
     * <ul>
     *   <li>If the attack exists for this character</li>
     *   <li>If the character has enough energy (for specials)</li>
     *   <li>Consumes the necessary energy</li>
     *   <li>Launches the attack animation</li>
     *   <li>Plays the corresponding sound</li>
     * </ul>
     * </p>
     * 
     * @param type The attack type to perform
     */
    @Override
    public void attack(AttackType type) {
        if (isDead) return;

        if (!attackConfig.hasAttack(type)) {
            System.out.println(getName() + " doesn't have attack: " + type);
            return;
        }

        AttackConfig.AttackData data = attackConfig.getAttack(type);

        if (data.energyCost > 0 && currentEnergy < data.energyCost) {
            System.out.println(getName() + " not enough energy for " + type
                    + " (need " + data.energyCost + ", has " + (int) currentEnergy + ")");

            if (healthBar != null) {
                System.out.println("[debug][" + getName()
                        + "] calling updateEnergy(current, required) : "
                        + (int) currentEnergy + " / " + (int) data.energyCost);
                healthBar.updateEnergy(currentEnergy, data.energyCost);
            } else {
                System.out.println("[debug][" + getName()
                        + "] no HealthBar associated (healthBar == null)");
            }

            return;
        }

        AttackAction attackAction = new AttackAction(
                type, data.damage, data.energyCost,
                data.startupFrames, data.activeFrames, data.recoveryFrames,
                data.attackRangeX, data.attackRangeY, data.attackOffsetX,
                data.movementX, data.movementY,
                data.spawnsProjectile
        );

        setAction(attackAction);

        if (template.getSound() != null) {
            switch (type) {
                case SPECIAL_1 -> template.getSound().playSpecial1();
                case SPECIAL_2 -> template.getSound().playSpecial2();
                case SPECIAL_3 -> template.getSound().playSpecial3();
                default -> {}
            }
        }

        if (data.energyCost > 0) {
            useEnergy(data.energyCost);
        }

        if (healthBar != null) {
            healthBar.updateEnergy(currentEnergy);
        }

        System.out.println(getName() + " attacks with " + type);
    }

    /**
     * Performs the character's special attack 1.
     */
    @Override
    public void specialAttack() {
        attack(AttackType.SPECIAL_1);
    }

    /**
     * Activates the character's block.
     */
    public void startBlock() {
        if (isDead) return;
        if (currentAction.isInterruptible()) {
            BlockAction blockAction = new BlockAction();
            setAction(blockAction);
            isBlocking = true;
        }
    }

    /**
     * Deactivates the character's block.
     */
    public void stopBlock() {
        if (currentAction instanceof BlockAction) {
            isBlocking = false;
            setAction(idleAction);
        }
    }
    
    /**
     * Starts the taunt animation.
     */
    public void startTaunt() {
        if (isDead) return;
        if (currentAction.isInterruptible()) {
            TauntAction tauntAction = new TauntAction(this.tauntDuration);
            setAction(tauntAction);
        } 
    }

    /**
     * Stops the taunt animation.
     */
    public void stopTaunt() {
        if (currentAction instanceof TauntAction) {
            setAction(idleAction);
        }
    }
    
    /**
     * Retrieves the character's active attack hitbox.
     * 
     * @return The attack hitbox if an attack is in progress and active, null otherwise
     */
    public AttackHitbox getActiveAttackHitbox() {
        if (isDead) return null;
        if (currentAction instanceof AttackAction attack && attack.isHitboxActive()) {
            return AttackHitbox.getAttackHitbox(this, attack);
        }
        return null;
    }

    /**
     * Inflicts projectile damage to the character while jumping without causing hitstun.
     * <p>
     * This method is used to avoid freezing the character
     * when hit by a projectile mid-jump.
     * </p>
     * 
     * @param amount The amount of damage to inflict
     */
    public void takeProjectileDamageWhileJumping(double amount) {
        if (isDead) return;
        
        currentHp = Math.max(0, currentHp - amount);
        System.out.println(template.getDisplayName() + " took projectile damage while jumping: " + 
                         amount + " HP (no hitstun). HP: " + (int)currentHp + "/" + (int)template.getMaxHp());
        
        if (currentHp <= 0 && !isDead) {
            triggerDeath();
        }
    }

    /**
     * Checks if the character should spawn a projectile and creates it if necessary.
     * <p>
     * This method handles the creation of different projectile types:
     * <ul>
     *   <li>Standard projectiles (Akuma's Hadouken)</li>
     *   <li>Stationary projectiles (Chef-Li's Kikoshou)</li>
     * </ul>
     * Projectiles are automatically positioned and sized according
     * to the character and attack type.
     * </p>
     * 
     * @param assetPath The path to the character's assets
     * @param playerIndex The player index (0 or 1)
     * @return The created projectile, or null if no projectile should be spawned
     */
    public Projectile checkAndSpawnProjectile(String assetPath, int playerIndex) {
        if (isDead) return null;

        if (currentAction instanceof AttackAction attack && attack.shouldSpawnProjectile()) {
            AttackConfig.AttackData data = attackConfig.getAttack(attack.getAttackType());

            double characterCenterX = position.getX() + getWidth() / 2;
            double characterCenterY = position.getY() + getHeight() / 2;

            double projectileSize = 500;
            double offsetX = projectileSize / 2 + 100;

            boolean isKikoshou = template.getName().equalsIgnoreCase("Chef-Li") && 
                               attack.getAttackType() == com.streetfighter2d.enums.AttackType.SPECIAL_3;
            
            double spawnX;
            double spawnY;
            
            if (isKikoshou) {
                spawnX = facingRight
                        ? characterCenterX - 70
                        : characterCenterX - 325;
                spawnY = characterCenterY - (1200 * 0.15);
            } else {
                spawnX = facingRight
                        ? characterCenterX + 0
                        : characterCenterX - offsetX;
                spawnY = characterCenterY - (2350 * 0.15);
            }

            Point2D spawnPos = new Point2D(spawnX, spawnY);
            
            List<javafx.scene.image.Image> frames;
            if (isKikoshou) {
                frames = com.streetfighter2d.utils.ProjectileLoader.loadProjectileAnimationFromResources(
                    assetPath + "/attacks/boule_energie"
                );
            } else {
                frames = com.streetfighter2d.utils.ProjectileLoader.loadProjectileAnimationFromResources(
                    assetPath + "/attacks/projectile"
                );
            }
            
            Projectile projectile;
            if (isKikoshou) {
                projectile = new com.streetfighter2d.combat.StationaryProjectile(
                    spawnPos,
                    facingRight,
                    data.damage,
                    template.getName(),
                    playerIndex,
                    frames,
                    0.025
                );
                projectile.setSize(350);
            } else {
                projectile = new Projectile(
                    spawnPos,
                    facingRight,
                    data.damage,
                    1200,
                    template.getName(),
                    playerIndex,
                    frames,
                    0.025
                );
                projectile.setSize(projectileSize);
            }

            System.out.println("[SPAWN] " + (isKikoshou ? "Kikoshou" : "Projectile") + 
                             " from " + template.getName() + " at X=" + (int)spawnX + " Y=" + (int)spawnY);

            return projectile;
        }

        return null;
    }

    /**
     * Updates the character's state every frame.
     * <p>
     * This method is called every game frame and handles:
     * <ul>
     *   <li>Initial ground alignment</li>
     *   <li>Automatic energy recharge</li>
     *   <li>Animation updates</li>
     *   <li>Current action updates</li>
     *   <li>Automatic transition to idle when an action finishes</li>
     * </ul>
     * </p>
     * 
     * @param dt The time elapsed since the last frame (delta time) in seconds
     */
    @Override
    public void update(double dt) {
        if (needsAlignment) {
            alignToGround();
        }

        if (!isDead) {
            rechargeEnergy(dt * 100); // 100 energy / second
            if (healthBar != null) {
                healthBar.updateEnergy(currentEnergy);
            }
        }

        animator.update(dt);

        if (currentAction != null) {
            Point2D newPosition;

            if (currentAction instanceof WalkAction walk) {
                newPosition = walk.update(position, facingRight, gamePane, dt);

            } else if (currentAction instanceof DashAction dash) {
                newPosition = dash.update(position, facingRight, gamePane, dt);

            } else if (currentAction instanceof JumpAction jump) {
                newPosition = jump.update(position, facingRight, gamePane, dt);

            } else if (currentAction instanceof AttackAction attack) {
                newPosition = attack.update(position, facingRight, gamePane, dt);

            } else if (currentAction instanceof HitAction hit) {
                newPosition = hit.update(position, facingRight, gamePane, dt);

                if (hit.isFinished()) {
                    isInHitstun = false;
                    System.out.println(getName() + " hitstun ended during update");
                }

            } else {
                newPosition = currentAction.update(position, facingRight, gamePane);
            }

            if (!newPosition.equals(position)) {
                position = newPosition;
                updatePosition();
            }

            // End of action: automatic return to idle
            if (currentAction.isFinished() && currentAction != idleAction) {
                if (currentAction instanceof HitAction) {
                    isInHitstun = false;
                }
                
                if (!isDead) {
                    currentAction = idleAction;
                    playCurrentAction();
                }
            }
        }
    }

    /**
     * Renders the character visually.
     * <p>
     * Updates the visual position on screen.
     * </p>
     */
    @Override
    public void render() {
        updatePosition();
    }

    /**
     * Returns the character's JavaFX view.
     * 
     * @return The ImageView representing the character
     */
    public ImageView getView() {
        return view;
    }

    /**
     * Indicates if the character is facing right.
     * 
     * @return true if facing right, false otherwise
     */
    public boolean isFacingRight() {
        return facingRight;
    }

    /**
     * Returns the character's current state.
     * 
     * @return The character state (IDLE, WALK, ATTACK, etc.)
     */
    public CharacterState getCurrentState() {
        return currentAction != null ? currentAction.getAnimationState() : CharacterState.IDLE;
    }

    /**
     * Returns the character's current position in the world.
     * 
     * @return The character's (x, y) position
     */
    public Point2D getPosition() {
        return position;
    }

    /**
     * Indicates if the character is jumping.
     * 
     * @return true if the character is in the air, false otherwise
     */
    public boolean isJumping() {
        return currentAction instanceof JumpAction;
    }

    /**
     * Indicates if the character is dashing.
     * 
     * @return true if the character is dashing, false otherwise
     */
    public boolean isDashing() {
        return currentAction instanceof DashAction;
    }

    /**
     * Indicates if the character is attacking.
     * 
     * @return true if the character is attacking, false otherwise
     */
    public boolean isAttacking() {
        return currentAction instanceof AttackAction;
    }

    /**
     * Indicates if the character is in hitstun state.
     * 
     * @return true if the character is stunned, false otherwise
     */
    public boolean isInHitstun() {
        return isInHitstun;
    }

    /**
     * Indicates if the character is blocking.
     * 
     * @return true if the character is blocking, false otherwise
     */
    public boolean isBlocking() {
        return isBlocking;
    }

    /**
     * Indicates if the character is dead.
     * 
     * @return true if the character is dead (HP at 0), false otherwise
     */
    public boolean isDead() {
        return isDead;
    }

    /**
     * Sets the character's direction.
     * 
     * @param facingRight true to make the character face right
     */
    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    /**
     * Returns the character's current action.
     * 
     * @return The action being executed
     */
    public ActionBehavior getCurrentAction() {
        return currentAction;
    }

    /**
     * Returns the character's attack configuration.
     * 
     * @return The AttackConfig containing all attack data
     */
    public AttackConfig getAttackConfig() {
        return attackConfig;
    }

    /**
     * Indicates if the character is performing a real jump (triggered by the player).
     * 
     * @return true if it's a real jump, false if it's an automatic jump
     */
    public boolean isRealJump() {
        return isRealJump;
    }
}