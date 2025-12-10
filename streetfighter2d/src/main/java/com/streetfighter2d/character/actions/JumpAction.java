package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents a jump action with physics simulation.
 * <p>
 * The jump uses realistic physics with gravity and supports three types:
 * <ul>
 *   <li><b>VERTICAL:</b> Jump straight up</li>
 *   <li><b>FORWARD:</b> Jump forward (in facing direction)</li>
 *   <li><b>BACKWARD:</b> Jump backward (opposite to facing direction)</li>
 * </ul>
 * </p>
 * 
 * <p><b>Physics:</b></p>
 * <ul>
 *   <li>Initial jump velocity: -2000 px/s (upward)</li>
 *   <li>Gravity: 5000 px/s² (downward)</li>
 *   <li>Horizontal speed: 700 px/s (for forward/backward jumps)</li>
 * </ul>
 * 
 * <p><b>Dodge Mechanic:</b></p>
 * <p>
 * The character can dodge projectiles when jumping above a certain height threshold
 * (80 pixels above ground). Use {@link #isHighEnoughToDodge(Point2D)} to check.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class JumpAction implements ActionBehavior {
    
    /**
     * Enum defining the three types of jumps.
     */
    public enum JumpType {
        /** Jump straight up with no horizontal movement */
        VERTICAL,
        
        /** Jump forward in the facing direction */
        FORWARD,
        
        /** Jump backward opposite to facing direction */
        BACKWARD
    }
    
    private final JumpType type;
    
    /** Gravity acceleration in pixels per second squared */
    private static final double GRAVITY = 5000;
    
    /** Initial upward jump velocity in pixels per second */
    private static final double JUMP_SPEED = 2000;
    
    /** Horizontal movement speed for forward/backward jumps */
    private static final double HORIZONTAL_SPEED = 700;
    
    /** Minimum height above ground to dodge projectiles (in pixels) */
    private static final double DODGE_HEIGHT_THRESHOLD = 80;
    
    private double velX = 0;
    private double velY = -JUMP_SPEED;
    private boolean finished = false;
    private double groundY;
    
    /**
     * Creates a jump action of the specified type.
     * 
     * @param type the jump type (VERTICAL, FORWARD, or BACKWARD)
     */
    public JumpAction(JumpType type) {
        this.type = type;
    }
    
    @Override
    public void start(Point2D pos, boolean facingRight, Pane pane) {
        groundY = pos.getY();
        finished = false;
        velY = -JUMP_SPEED;
        
        switch (type) {
            case VERTICAL -> velX = 0;
            case FORWARD -> velX = HORIZONTAL_SPEED * (facingRight ? 1 : -1);
            case BACKWARD -> velX = HORIZONTAL_SPEED * (facingRight ? -1 : 1);
        }
    }
    
    /**
     * Updates the jump with delta time and physics simulation.
     * <p>
     * Applies gravity to vertical velocity and updates position accordingly.
     * Checks for ground collision and map boundaries.
     * </p>
     * 
     * @param pos current position
     * @param facingRight character direction
     * @param pane game pane for boundaries
     * @param dt delta time in seconds
     * @return new position after jump update
     */
    public Point2D update(Point2D pos, boolean facingRight, Pane pane, double dt) {
        if (finished) return pos;
        
        // Apply gravity
        velY += GRAVITY * dt;
        
        double newY = pos.getY() + velY * dt;
        double newX = pos.getX() + velX * dt;
        
        // Ground collision
        if (newY >= groundY) {
            newY = groundY;
            finished = true;
        }
        
        // Map boundaries
        double minX = 0;
        double maxX = pane.getWidth() - 200;
        newX = Math.max(minX, Math.min(maxX, newX));
        
        return new Point2D(newX, newY);
    }
    
    /**
     * Checks if the jump is high enough to dodge projectiles.
     * <p>
     * The character must be at least 80 pixels above the ground
     * to successfully dodge a projectile.
     * </p>
     * 
     * @param currentPos the character's current position
     * @return true if high enough to dodge, false otherwise
     */
    public boolean isHighEnoughToDodge(Point2D currentPos) {
        double heightFromGround = groundY - currentPos.getY();
        return heightFromGround >= DODGE_HEIGHT_THRESHOLD;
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
        return switch (type) {
            case VERTICAL -> CharacterState.JUMP;
            case FORWARD -> CharacterState.JUMP_FORWARD;
            case BACKWARD -> CharacterState.JUMP_BACKWARD;
        };
    }
    
    @Override
    public int getFrameDuration(int frameCount) {
        return 1000 / frameCount;
    }
    
    @Override
    public boolean isInterruptible() {
        return false;
    }
}