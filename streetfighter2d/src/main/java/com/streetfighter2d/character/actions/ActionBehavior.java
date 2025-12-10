package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Interface defining the behavior of a character action.
 * <p>
 * Each action type (jump, dash, walk, attack, etc.) implements this interface.
 * Actions control character movement, animations, and timing.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public interface ActionBehavior {
    
    /**
     * Starts the action.
     *
     * @param currentPosition the character's current position
     * @param facingRight true if the character is facing right
     * @param pane the game area for boundary checking
     */
    void start(Point2D currentPosition, boolean facingRight, Pane pane);
    
    /**
     * Updates the action every frame.
     *
     * @param currentPosition the current position
     * @param facingRight the current direction
     * @param pane the game area
     * @return the character's new position
     */
    Point2D update(Point2D currentPosition, boolean facingRight, Pane pane);
    
    /**
     * Checks if the action is finished.
     *
     * @return true if the action is complete
     */
    boolean isFinished();
    
    /**
     * Stops the action prematurely.
     */
    void stop();
    
    /**
     * Returns the animation state associated with this action.
     *
     * @return the corresponding CharacterState
     */
    CharacterState getAnimationState();
    
    /**
     * Returns the duration of an animation frame.
     *
     * @param frameCount the number of frames in the animation
     * @return the duration in milliseconds
     */
    int getFrameDuration(int frameCount);
    
    /**
     * Indicates if this action can be interrupted by another.
     *
     * @return true if the action is interruptible
     */
    boolean isInterruptible();
}