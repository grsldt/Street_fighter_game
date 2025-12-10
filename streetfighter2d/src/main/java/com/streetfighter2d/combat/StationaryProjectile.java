package com.streetfighter2d.combat;

import java.util.List;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;

/**
 * Stationary projectile that remains in place (for Chun-Li's Kikoshou).
 * <p>
 * Unlike regular projectiles, this one:
 * <ul>
 *   <li>Does not move (speed = 0)</li>
 *   <li>Has a fixed duration (1 seconds)</li>
 *   <li>Has a larger hitbox for the energy sphere</li>
 * </ul>
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Projectile
 */
public class StationaryProjectile extends Projectile {
    
    /** Duration the Kikoshou remains active (in seconds) */
    private static final double KIKOSHOU_DURATION = 1;
    
    private double elapsedTime = 0;
    
    /**
     * Creates a stationary projectile (Kikoshou).
     * 
     * @param startPosition the spawn position
     * @param movingRight the facing direction (cosmetic only)
     * @param damage the damage dealt
     * @param ownerTemplateName the owner's template name
     * @param ownerPlayerIndex the owner's player index
     * @param animationFrames the animation frames
     * @param frameDuration the frame duration
     */
    public StationaryProjectile(Point2D startPosition, boolean movingRight,
                               double damage, String ownerTemplateName, int ownerPlayerIndex,
                               List<Image> animationFrames, double frameDuration) {
        super(startPosition, movingRight, damage, 0, // speed = 0
              ownerTemplateName, ownerPlayerIndex, animationFrames, frameDuration);
        setSize(350);
        System.out.println("[KIKOSHOU] Created at position: " + startPosition);
    }
    
    @Override
    public void update(double dt, Pane gamePane) {
        if (!isActive()) return;
        
        elapsedTime += dt;
        
        if (elapsedTime >= KIKOSHOU_DURATION) {
            deactivate();
            System.out.println("[KIKOSHOU] Duration expired, deactivating");
            return;
        }
        
        // Continue animation without movement
        super.update(dt, gamePane);
    }
    
    /**
     * OVERRIDE: Specific hitbox for Kikoshou (wider and centered).
     * 
     * @return the hitbox X coordinate
     */
    @Override
    public double getHitboxX() {
        double fullX = getView().getBoundsInParent().getMinX();
        double fullWidth = getView().getBoundsInParent().getWidth();
        return fullX + fullWidth * 0.2; // Kikoshou is wider
    }
    
    /**
     * OVERRIDE: Specific hitbox for Kikoshou.
     * 
     * @return the hitbox Y coordinate
     */
    @Override
    public double getHitboxY() {
        double fullY = getView().getBoundsInParent().getMinY();
        double fullHeight = getView().getBoundsInParent().getHeight();
        return fullY + fullHeight * 0.35; // Centered on energy sphere
    }
    
    /**
     * OVERRIDE: Specific hitbox for Kikoshou.
     * 
     * @return the hitbox width
     */
    @Override
    public double getHitboxWidth() {
        return getView().getBoundsInParent().getWidth() * 0.6; // Wider
    }
    
    /**
     * OVERRIDE: Specific hitbox for Kikoshou.
     * 
     * @return the hitbox height
     */
    @Override
    public double getHitboxHeight() {
        return getView().getBoundsInParent().getHeight() * 0.4; // Taller
    }
    
    @Override
    public String toString() {
        return "StationaryProjectile[Kikoshou] at " + getPosition();
    }
}