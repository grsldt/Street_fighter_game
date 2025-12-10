package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents a walking action.
 * <p>
 * The character moves at a constant speed in the specified direction
 * until the action is stopped. Walking is interruptible and respects
 * map boundaries.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class WalkAction implements ActionBehavior {
    
    /** Speed value from template (e.g., 6 = 6 px/frame at 60fps) */
    private final double speed;
    
    /** True for forward, false for backward */
    private final boolean forward;
    
    private boolean active = false;
    
    /**
     * Creates a walk action with specified speed and direction.
     * 
     * @param speed the walking speed
     * @param forward true to walk forward, false for backward
     */
    public WalkAction(double speed, boolean forward) {
        this.speed = speed;
        this.forward = forward;
    }
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        active = true;
    }
    
    /**
     * Updates the walk with delta time.
     * <p>
     * Converts the per-frame speed to per-second speed and moves accordingly.
     * Respects map boundaries.
     * </p>
     * 
     * @param currentPosition current position
     * @param facingRight character direction
     * @param pane game pane for boundaries
     * @param dt delta time in seconds
     * @return new position after walking
     */
    public Point2D update(Point2D currentPosition, boolean facingRight, Pane pane, double dt) {
        if (!active) return currentPosition;
        
        double direction = forward
            ? (facingRight ? 1 : -1)
            : (facingRight ? -1 : 1);
        
        // Convert "per frame" speed to "per second"
        double pixelsPerSecond = speed * 144.0;
        double newX = currentPosition.getX() + (pixelsPerSecond * direction * dt);
        
        double minX = 0;
        double maxX = pane.getWidth() - 400;
        newX = Math.max(minX, Math.min(maxX, newX));
        
        return new Point2D(newX, currentPosition.getY());
    }
    
    @Override
    public Point2D update(Point2D currentPosition, boolean facingRight, Pane pane) {
        // Legacy API compatibility: assume 60 fps
        return update(currentPosition, facingRight, pane, 1.0 / 60.0);
    }
    
    @Override
    public boolean isFinished() {
        return false;
    }
    
    @Override
    public void stop() {
        active = false;
    }
    
    @Override
    public CharacterState getAnimationState() {
        return forward ? CharacterState.WALK_FORWARD : CharacterState.WALK_BACKWARD;
    }
    
    @Override
    public int getFrameDuration(int frameCount) {
        return 80;
    }
    
    @Override
    public boolean isInterruptible() {
        return true;
    }
}