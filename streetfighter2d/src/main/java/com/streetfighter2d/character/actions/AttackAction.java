package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.AttackType;
import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents an attack action performed by a character.
 * <p>
 * This class manages all aspects of an attack including:
 * <ul>
 *   <li>Frame-based timing (startup, active, recovery)</li>
 *   <li>Hitbox positioning and dimensions</li>
 *   <li>Movement during the attack</li>
 *   <li>Damage dealing and energy cost</li>
 *   <li>Projectile spawning</li>
 * </ul>
 * </p>
 * 
 * <p><b>Attack Phases:</b></p>
 * <ul>
 *   <li><b>Startup:</b> Frames before the hitbox becomes active</li>
 *   <li><b>Active:</b> Frames during which the hitbox can hit the opponent</li>
 *   <li><b>Recovery:</b> Frames after the attack where the character cannot act</li>
 * </ul>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see AttackType
 * @see Character
 */
public class AttackAction implements ActionBehavior {
    
    private final AttackType attackType;
    private final double damage;
    private final double energyCost;
    private final boolean isSpecial;
    
    // Frame-based timing (at 60 FPS)
    private final int startupFrames;   // frames before hitbox is active
    private final int activeFrames;    // frames where hitbox is active
    private final int recoveryFrames;  // recovery frames
    
    private final double totalDuration; // total duration in seconds
    
    // Movement during attack
    private final double movementX;
    private final double movementY;
    
    // Attack hitbox (during active frames)
    private final double attackRangeX;  // horizontal range
    private final double attackRangeY;  // vertical range
    private final double attackOffsetX; // hitbox offset
    
    // Projectile
    private final boolean spawnsProjectile;
    
    // State
    private double timeElapsed = 0;
    private int currentFrame = 0;
    private boolean finished = false;
    private boolean hasSpawnedProjectile = false;
    
    // CRITICAL FLAG: prevents hitting multiple times with the same attack
    private boolean damageDealt = false;
    
    /**
     * Full constructor for an attack action.
     * 
     * @param type the attack type
     * @param damage the damage dealt
     * @param energyCost the energy cost (0 for basic attacks)
     * @param startupFrames frames before hitbox activation
     * @param activeFrames frames where hitbox is active
     * @param recoveryFrames recovery frames after the attack
     * @param attackRangeX horizontal hitbox range
     * @param attackRangeY vertical hitbox range
     * @param attackOffsetX hitbox horizontal offset
     * @param movementX horizontal movement during attack
     * @param movementY vertical movement during attack
     * @param spawnsProjectile if this attack spawns a projectile
     */
    public AttackAction(AttackType type, double damage, double energyCost,
                       int startupFrames, int activeFrames, int recoveryFrames,
                       double attackRangeX, double attackRangeY, double attackOffsetX,
                       double movementX, double movementY,
                       boolean spawnsProjectile) {
        this.attackType = type;
        this.damage = damage;
        this.energyCost = energyCost;
        this.startupFrames = startupFrames;
        this.activeFrames = activeFrames;
        this.recoveryFrames = recoveryFrames;
        this.totalDuration = (startupFrames + activeFrames + recoveryFrames) / 60.0; // 60 FPS
        this.attackRangeX = attackRangeX;
        this.attackRangeY = attackRangeY;
        this.attackOffsetX = attackOffsetX;
        this.movementX = movementX;
        this.movementY = movementY;
        this.spawnsProjectile = spawnsProjectile;
        this.isSpecial = energyCost > 0;
    }
    
    /**
     * Simplified constructor for basic attacks (no energy cost, no projectile).
     * 
     * @param type the attack type
     * @param damage the damage dealt
     * @param startupFrames frames before hitbox activation
     * @param activeFrames frames where hitbox is active
     * @param recoveryFrames recovery frames
     * @param attackRangeX horizontal hitbox range
     * @param attackRangeY vertical hitbox range
     */
    public AttackAction(AttackType type, double damage,
                       int startupFrames, int activeFrames, int recoveryFrames,
                       double attackRangeX, double attackRangeY) {
        this(type, damage, 0, startupFrames, activeFrames, recoveryFrames,
             attackRangeX, attackRangeY, 50, 0, 0, false);
    }
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        finished = false;
        timeElapsed = 0;
        currentFrame = 0;
        hasSpawnedProjectile = false;
        damageDealt = false; // RESET damage flag
    }
    
    /**
     * Updates the attack action with delta time.
     * <p>
     * Handles movement during the attack and checks if the attack is finished.
     * </p>
     * 
     * @param pos current position
     * @param facingRight character direction
     * @param pane game pane for boundaries
     * @param dt delta time in seconds
     * @return new position after movement
     */
    public Point2D update(Point2D pos, boolean facingRight, Pane pane, double dt) {
        if (finished) return pos;
        
        timeElapsed += dt;
        currentFrame = (int) (timeElapsed * 60); // convert to frames
        
        // Apply movement during startup and active frames
        double newX = pos.getX();
        double newY = pos.getY();
        
        if (movementX != 0 && currentFrame < startupFrames + activeFrames) {
            double direction = facingRight ? 1 : -1;
            newX += movementX * direction * dt;
            
            // Map boundaries
            double minX = 0;
            double maxX = pane.getWidth() - 200;
            newX = Math.max(minX, Math.min(maxX, newX));
        }
        
        if (movementY != 0) {
            newY += movementY * dt;
        }
        
        // End of attack
        if (currentFrame >= startupFrames + activeFrames + recoveryFrames) {
            finished = true;
        }
        
        return new Point2D(newX, newY);
    }
    
    @Override
    public Point2D update(Point2D p, boolean f, Pane pane) {
        return p;
    }
    
    @Override
    public boolean isFinished() {
        return finished;
    }
    
    @Override
    public void stop() {
        finished = true;
    }
    
    @Override
    public CharacterState getAnimationState() {
        return CharacterState.valueOf(attackType.name());
    }
    
    @Override
    public int getFrameDuration(int frameCount) {
        return (int) (1000 * totalDuration / frameCount);
    }
    
    @Override
    public boolean isInterruptible() {
        return false;
    }
    
    // ==================== COMBAT SYSTEM ====================
    
    /**
     * Checks if the attack hitbox is active (during active frames).
     * 
     * @return true if the hitbox is currently active
     */
    public boolean isHitboxActive() {
        return currentFrame >= startupFrames && 
               currentFrame < startupFrames + activeFrames &&
               !finished;
    }
    
    /**
     * Checks if the attack is in startup frames.
     * 
     * @return true if in startup phase
     */
    public boolean isInStartup() {
        return currentFrame < startupFrames;
    }
    
    /**
     * Checks if the attack is in recovery frames.
     * 
     * @return true if in recovery phase
     */
    public boolean isInRecovery() {
        return currentFrame >= startupFrames + activeFrames;
    }
    
    /**
     * Checks if the attack should deal damage.
     * <p>
     * Returns true only if the hitbox is active AND damage hasn't been dealt yet.
     * This prevents multiple hits from a single attack.
     * </p>
     * 
     * @return true if damage should be dealt now
     */
    public boolean shouldDealDamage() {
        return isHitboxActive() && !damageDealt;
    }
    
    /**
     * Marks damage as dealt (prevents multi-hits).
     * <p>
     * This method should be called after successfully hitting an opponent.
     * </p>
     */
    public void markDamageDealt() {
        damageDealt = true;
    }
    
    /**
     * Resets the damage flag (useful for intentional multi-hit attacks).
     */
    public void resetDamageFlag() {
        damageDealt = false;
    }
    
    // ==================== PROJECTILES ====================
    
    /**
     * Checks if a projectile should be spawned now.
     * <p>
     * Projectiles are spawned at the start of active frames.
     * </p>
     * 
     * @return true if a projectile should be created
     */
    public boolean shouldSpawnProjectile() {
        // Spawn projectile at the start of active frames
        if (spawnsProjectile && !hasSpawnedProjectile && 
            currentFrame == startupFrames) {
            hasSpawnedProjectile = true;
            return true;
        }
        return false;
    }
    
    // ==================== GETTERS ====================
    
    /**
     * Returns the damage dealt by this attack.
     * @return damage value
     */
    public double getDamage() {
        return damage;
    }
    
    /**
     * Returns the energy cost of this attack.
     * @return energy cost (0 for basic attacks)
     */
    public double getEnergyCost() {
        return energyCost;
    }
    
    /**
     * Checks if this is a special attack.
     * @return true if this attack costs energy
     */
    public boolean isSpecial() {
        return isSpecial;
    }
    
    /**
     * Returns the attack type.
     * @return the AttackType enum value
     */
    public AttackType getAttackType() {
        return attackType;
    }
    
    /**
     * Returns the horizontal hitbox range.
     * @return range in pixels
     */
    public double getAttackRangeX() {
        return attackRangeX;
    }
    
    /**
     * Returns the vertical hitbox range.
     * @return range in pixels
     */
    public double getAttackRangeY() {
        return attackRangeY;
    }
    
    /**
     * Returns the hitbox horizontal offset.
     * @return offset in pixels
     */
    public double getAttackOffsetX() {
        return attackOffsetX;
    }
    
    /**
     * Checks if this attack spawns a projectile.
     * @return true if projectile is spawned
     */
    public boolean spawnsProjectile() {
        return spawnsProjectile;
    }
    
    /**
     * Returns the total number of frames for this attack.
     * @return total frames (startup + active + recovery)
     */
    public int getTotalFrames() {
        return startupFrames + activeFrames + recoveryFrames;
    }
    
    /**
     * Returns the current frame number.
     * @return current frame
     */
    public int getCurrentFrame() {
        return currentFrame;
    }
    
    /**
     * Returns the number of startup frames.
     * @return startup frames
     */
    public int getStartupFrames() {
        return startupFrames;
    }
    
    /**
     * Returns the number of active frames.
     * @return active frames
     */
    public int getActiveFrames() {
        return activeFrames;
    }
    
    /**
     * Returns the number of recovery frames.
     * @return recovery frames
     */
    public int getRecoveryFrames() {
        return recoveryFrames;
    }
}