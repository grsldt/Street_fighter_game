package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents the victory action of a character.
 * <p>
 * This action plays the victory animation and keeps the character
 * in the victory pose. It cannot be interrupted or stopped.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class WinAction implements ActionBehavior {
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        // Victory animation
    }
    
    @Override
    public Point2D update(Point2D currentPosition, boolean facingRight, Pane pane) {
        return currentPosition;
    }
    
    @Override
    public boolean isFinished() {
        return true; // The victory pose remains displayed
    }
    
    @Override
    public void stop() {
        // Cannot be stopped
    }
    
    @Override
    public CharacterState getAnimationState() {
        return CharacterState.WIN;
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