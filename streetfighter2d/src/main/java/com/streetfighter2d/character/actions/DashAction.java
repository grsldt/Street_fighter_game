package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents a dash action (quick horizontal movement).
 * <p>
 * A dash allows the character to move quickly in a direction for a short duration.
 * The dash is non-interruptible and has a fixed speed and duration.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class DashAction implements ActionBehavior {
    
    private final boolean forward;
    
    /** Dash speed in pixels per second */
    private static final double DASH_SPEED = 1400;
    
    /** Dash duration in seconds */
    private static final double DASH_DURATION = 0.25;
    
    private double timeElapsed = 0;
    private double dashVelocity = 0;
    private boolean finished = false;
    
    /**
     * Creates a dash action in the specified direction.
     * 
     * @param forward true to dash forward, false to dash backward
     */
    public DashAction(boolean forward) {
        this.forward = forward;
    }
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        finished = false;
        timeElapsed = 0;
        double direction = forward
            ? (facingRight ? 1 : -1)
            : (facingRight ? -1 : 1);
        dashVelocity = DASH_SPEED * direction;
    }
    
    /**
     * Updates the dash with delta time.
     * <p>
     * Moves the character at dash speed until the duration expires.
     * Respects map boundaries.
     * </p>
     * 
     * @param pos current position
     * @param facingRight character direction
     * @param pane game pane for boundaries
     * @param dt delta time in seconds
     * @return new position after dashing
     */
    public Point2D update(Point2D pos, boolean facingRight, Pane pane, double dt) {
        if (finished) return pos;
        
        timeElapsed += dt;
        if (timeElapsed >= DASH_DURATION) {
            finished = true;
            return pos;
        }
        
        double newX = pos.getX() + dashVelocity * dt;
        
        double minX = 0;
        double maxX = pane.getWidth() - 150;
        newX = Math.max(minX, Math.min(maxX, newX));
        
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
        return forward ? CharacterState.DASH_FORWARD : CharacterState.DASH_BACKWARD;
    }
    
    @Override
    public int getFrameDuration(int frameCount) {
        return (int) (1000 * DASH_DURATION / frameCount);
    }
    
    @Override
    public boolean isInterruptible() {
        return false;
    }
}