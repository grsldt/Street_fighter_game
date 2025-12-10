package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents the death/defeat action of a character.
 * <p>
 * This action plays the death animation and keeps the character
 * in the defeated pose. It cannot be interrupted or stopped.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class DeathAction implements ActionBehavior {
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        // Death animation
    }
    
    @Override
    public Point2D update(Point2D currentPosition, boolean facingRight, Pane pane) {
        return currentPosition;
    }
    
    @Override
    public boolean isFinished() {
        return true; // The defeat pose remains displayed
    }
    
    @Override
    public void stop() {
        // Cannot be stopped
    }
    
    @Override
    public CharacterState getAnimationState() {
        return CharacterState.DEATH;
    }
    
    @Override
    public int getFrameDuration(int frameCount) {
        return 100;
    }
    
    @Override
    public boolean isInterruptible() {
        return false;
    }
}