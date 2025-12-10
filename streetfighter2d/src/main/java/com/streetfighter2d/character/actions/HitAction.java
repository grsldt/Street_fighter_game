package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.AttackType;
import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents the hitstun action when a character is hit.
 * <p>
 * When hit, the character enters a stunned state (hitstun) where they cannot act.
 * The duration and knockback depend on the type of attack received:
 * <ul>
 *   <li><b>Normal attacks (punch/kick):</b> 35 frames, 50px knockback</li>
 *   <li><b>Special attacks:</b> 120 frames (2 seconds), 150px knockback</li>
 * </ul>
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 * @see AttackType
 */
public class HitAction implements ActionBehavior {
    
    /** Hitstun duration for normal attacks (punches/kicks) in frames */
    private static final int HITSTUN_FRAMES_NORMAL = 35;
    
    /** Hitstun duration for special attacks in frames (2 seconds) */
    private static final int HITSTUN_FRAMES_SPECIAL = 120;
    
    /** Knockback distance for normal attacks in pixels */
    private static final double KNOCKBACK_NORMAL = 50;
    
    /** Knockback distance for special attacks in pixels */
    private static final double KNOCKBACK_SPECIAL = 150;
    
    private final boolean knockbackRight;
    private final CharacterState hitState;
    private final int hitstunFrames;
    private final double knockbackDistance;
    
    private double timeElapsed = 0;
    private boolean finished = false;
    private boolean knockbackApplied = false;
    
    /**
     * Creates a hit action with full parameters.
     * 
     * @param knockbackRight true if knockback pushes to the right
     * @param hitState the hit animation state (HIT_PUNCH, HIT_KICK, HIT_SPECIAL)
     * @param attackType the type of attack that caused the hit
     */
    public HitAction(boolean knockbackRight, CharacterState hitState, AttackType attackType) {
        this.knockbackRight = knockbackRight;
        this.hitState = hitState;
        
        if (hitState == CharacterState.HIT_SPECIAL) {
            this.hitstunFrames = HITSTUN_FRAMES_SPECIAL;
            this.knockbackDistance = KNOCKBACK_SPECIAL;
        } else {
            this.hitstunFrames = HITSTUN_FRAMES_NORMAL;
            this.knockbackDistance = KNOCKBACK_NORMAL;
        }
    }
    
    /**
     * Creates a hit action without attack type.
     * 
     * @param knockbackRight true if knockback pushes to the right
     * @param hitState the hit animation state
     */
    public HitAction(boolean knockbackRight, CharacterState hitState) {
        this(knockbackRight, hitState, null);
    }
    
    /**
     * Creates a basic hit action (defaults to HIT_PUNCH).
     * 
     * @param knockbackRight true if knockback pushes to the right
     */
    public HitAction(boolean knockbackRight) {
        this(knockbackRight, CharacterState.HIT_PUNCH, null);
    }
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        finished = false;
        timeElapsed = 0;
        knockbackApplied = false;
    }
    
    /**
     * Updates the hit action with delta time.
     * <p>
     * Applies knockback on the first frame, then keeps the character
     * stunned for the hitstun duration.
     * </p>
     * 
     * @param pos current position
     * @param facingRight character direction (unused during hitstun)
     * @param pane game pane for boundaries
     * @param dt delta time in seconds
     * @return new position after knockback
     */
    public Point2D update(Point2D pos, boolean facingRight, Pane pane, double dt) {
        if (finished) return pos;
        
        timeElapsed += dt;
        int currentFrame = (int) (timeElapsed * 60);
        
        double newX = pos.getX();
        
        // Apply knockback once
        if (!knockbackApplied) {
            double direction = knockbackRight ? 1 : -1;
            newX += knockbackDistance * direction;
            
            double minX = 0;
            double maxX = pane.getWidth() - 200;
            newX = Math.max(minX, Math.min(maxX, newX));
            
            knockbackApplied = true;
        }
        
        // Check if hitstun is over
        if (currentFrame >= hitstunFrames) {
            finished = true;
        }
        
        return new Point2D(newX, pos.getY());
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
        return hitState;
    }
    
    @Override
    public int getFrameDuration(int frameCount) {
        return (int) (1000 * (hitstunFrames / 60.0) / frameCount);
    }
    
    @Override
    public boolean isInterruptible() {
        return false;
    }
}