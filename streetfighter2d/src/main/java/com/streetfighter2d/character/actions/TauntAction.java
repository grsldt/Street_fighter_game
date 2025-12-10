package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents a taunt action (provocation animation).
 * <p>
 * The taunt plays for a fixed duration and can be interrupted.
 * The character does not move during the taunt.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class TauntAction implements ActionBehavior {
    
    /** Taunt duration in seconds */
    protected double tauntDuration;
    
    private double timeElapsed = 0;
    private boolean finished = false;
    
    /**
     * Creates a taunt action with a specific duration.
     * 
     * @param tauntDuration the duration in seconds
     */
    public TauntAction(double tauntDuration) {
        this.tauntDuration = tauntDuration;
    }
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        finished = false;
        timeElapsed = 0;
    }
    
    /**
     * Updates the taunt with delta time.
     * 
     * @param pos current position
     * @param facingRight character direction
     * @param pane game pane
     * @param dt delta time in seconds
     * @return unchanged position (taunt doesn't move)
     */
    public Point2D update(Point2D pos, boolean facingRight, Pane pane, double dt) {
        if (finished) return pos;
        
        timeElapsed += dt;
        if (timeElapsed >= this.tauntDuration) {
            finished = true;
        }
        
        return pos;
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
        return CharacterState.TAUNT;
    }
    
    @Override
    public int getFrameDuration(int frameCount) {
        return (int) (1000 * this.tauntDuration / frameCount);
    }
    
    @Override
    public boolean isInterruptible() {
        return true;
    }
}