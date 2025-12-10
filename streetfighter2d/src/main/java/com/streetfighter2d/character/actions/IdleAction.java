package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Manages the idle state (stationary).
 * <p>
 * The character does not move but may have a breathing animation.
 * This is the default state when no other action is active.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class IdleAction implements ActionBehavior {
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        // Nothing to initialize for idle
    }
    
    @Override
    public Point2D update(Point2D currentPosition, boolean facingRight, Pane pane) {
        return currentPosition;
    }
    
    @Override
    public boolean isFinished() {
        return false;
    }
    
    @Override
    public void stop() {
        // Nothing to stop
    }
    
    @Override
    public CharacterState getAnimationState() {
        return CharacterState.IDLE;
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