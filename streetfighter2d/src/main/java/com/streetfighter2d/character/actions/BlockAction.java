package com.streetfighter2d.character.actions;

import com.streetfighter2d.enums.CharacterState;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;

/**
 * Represents the blocking/defending action of a character.
 * <p>
 * When blocking, the character reduces incoming damage by a percentage
 * and does not move. The block is maintained as long as the action is active.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class BlockAction implements ActionBehavior {
    
    private boolean active = false;
    
    /** Blocks 80% of incoming damage */
    private static final double DAMAGE_REDUCTION = 0.8;
    
    @Override
    public void start(Point2D currentPosition, boolean facingRight, Pane pane) {
        active = true;
    }
    
    @Override
    public Point2D update(Point2D currentPosition, boolean facingRight, Pane pane) {
        return currentPosition; // Blocking does not move the character
    }
    
    @Override
    public boolean isFinished() {
        return false; // Block continues as long as the key is pressed
    }
    
    @Override
    public void stop() {
        active = false;
    }
    
    @Override
    public CharacterState getAnimationState() {
        return CharacterState.BLOCK;
    }
    
    @Override
    public int getFrameDuration(int frameCount) {
        return 80;
    }
    
    @Override
    public boolean isInterruptible() {
        return true;
    }
    
    /**
     * Checks if the block is currently active.
     * 
     * @return true if blocking
     */
    public boolean isActive() {
        return active;
    }
    
    /**
     * Returns the damage reduction percentage when blocking.
     * 
     * @return damage reduction (0.8 = 80% reduction)
     */
    public double getDamageReduction() {
        return DAMAGE_REDUCTION;
    }
}