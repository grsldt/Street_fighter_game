package com.streetfighter2d.collision;

import com.streetfighter2d.character.Character;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;

/**
 * Manages collision detection and resolution between characters.
 * <p>
 * This class provides:
 * <ul>
 *   <li>Optimized hitbox calculation (35% width, 65% height of sprite)</li>
 *   <li>AABB collision detection</li>
 *   <li>Collision resolution with push-back mechanics</li>
 *   <li>Map boundary enforcement</li>
 *   <li>Jump-through collision (characters can pass through each other while jumping)</li>
 * </ul>
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 * @see Hitbox
 */
public class CollisionManager {
    
    /** Hitbox width as a ratio of the sprite width */
    private static final double HITBOX_WIDTH_RATIO = 0.35;
    
    /** Hitbox height as a ratio of the sprite height */
    private static final double HITBOX_HEIGHT_RATIO = 0.65;
    
    /**
     * Calculates the collision hitbox for a character.
     * <p>
     * The hitbox is:
     * <ul>
     *   <li>35% of the sprite width (centered horizontally)</li>
     *   <li>65% of the sprite height (aligned to the bottom)</li>
     * </ul>
     * </p>
     * 
     * @param c the character
     * @return the calculated hitbox
     */
    private static Hitbox getHitbox(Character c) {
        Bounds b = c.getView().getBoundsInParent();
        double w = b.getWidth() * HITBOX_WIDTH_RATIO;
        double h = b.getHeight() * HITBOX_HEIGHT_RATIO;
        double x = b.getMinX() + (b.getWidth() - w) / 2.0;
        double y = b.getMaxY() - h;
        return new Hitbox(x, y, w, h);
    }
    
    /**
     * Checks if two characters are colliding.
     * 
     * @param c1 first character
     * @param c2 second character
     * @return true if hitboxes intersect
     */
    public static boolean checkCollision(Character c1, Character c2) {
        return getHitbox(c1).intersects(getHitbox(c2));
    }
    
    /**
     * Resolves collision between two characters.
     * <p>
     * FIX: Only pushes horizontally if BOTH characters are on the ground.
     * Characters can pass through each other while jumping.
     * </p>
     * 
     * @param c1 first character
     * @param c2 second character
     * @param mapWidth the map width for boundary checking
     */
    public static void resolveCollision(Character c1, Character c2, double mapWidth) {
        clampToMap(c1, mapWidth);
        clampToMap(c2, mapWidth);
        
        // FIX: Don't resolve collision if either is in the air
        if (c1.isJumping() || c2.isJumping()) {
            return; // Characters can cross while jumping
        }
        
        if (!checkCollision(c1, c2)) return;
        
        Hitbox h1 = getHitbox(c1);
        Hitbox h2 = getHitbox(c2);
        
        double left = Math.max(h1.x, h2.x);
        double right = Math.min(h1.x + h1.width, h2.x + h2.width);
        double overlap = right - left;
        
        if (overlap <= 0) return;
        
        double push = overlap / 2.0;
        Point2D p1 = c1.getPosition();
        Point2D p2 = c2.getPosition();
        
        if (h1.x < h2.x) {
            c1.setPosition(new Point2D(p1.getX() - push, p1.getY()));
            c2.setPosition(new Point2D(p2.getX() + push, p2.getY()));
        } else {
            c1.setPosition(new Point2D(p1.getX() + push, p1.getY()));
            c2.setPosition(new Point2D(p2.getX() - push, p2.getY()));
        }
        
        clampToMap(c1, mapWidth);
        clampToMap(c2, mapWidth);
    }
    
    /**
     * Clamps a character's position to map boundaries.
     * 
     * @param c the character to clamp
     * @param mapWidth the map width
     */
    private static void clampToMap(Character c, double mapWidth) {
        Bounds b = c.getView().getBoundsInParent();
        Point2D pos = c.getPosition();
        double x = pos.getX();
        
        if (b.getMinX() < 0) {
            x += -b.getMinX();
        }
        if (b.getMaxX() > mapWidth) {
            x -= (b.getMaxX() - mapWidth);
        }
        
        c.setPosition(new Point2D(x, pos.getY()));
    }
    
    /**
     * Checks if a character is out of map bounds.
     * 
     * @param c the character to check
     * @param mapWidth the map width
     * @return true if out of bounds
     */
    public static boolean isOutOfBounds(Character c, double mapWidth) {
        Bounds b = c.getView().getBoundsInParent();
        return b.getMinX() < 0 || b.getMaxX() > mapWidth;
    }
    
    /**
     * Returns the collision hitbox for a character.
     * <p>
     * Public accessor for external collision checks (e.g., projectiles).
     * </p>
     * 
     * @param c the character
     * @return the character's hitbox
     */
    public static Hitbox getCharacterHitbox(Character c) {
        return getHitbox(c);
    }
    
    /**
     * Represents a rectangular hitbox for collision detection.
     * <p>
     * Uses AABB (Axis-Aligned Bounding Box) for efficient collision testing.
     * </p>
     */
    public static class Hitbox {
        /** X coordinate of the top-left corner */
        public final double x;
        
        /** Y coordinate of the top-left corner */
        public final double y;
        
        /** Width of the hitbox */
        public final double width;
        
        /** Height of the hitbox */
        public final double height;
        
        /**
         * Creates a new hitbox.
         * 
         * @param x the X coordinate
         * @param y the Y coordinate
         * @param w the width
         * @param h the height
         */
        public Hitbox(double x, double y, double w, double h) {
            this.x = x;
            this.y = y;
            this.width = w;
            this.height = h;
        }
        
        /**
         * Checks if this hitbox intersects with another.
         * <p>
         * Uses AABB collision detection algorithm.
         * </p>
         * 
         * @param o the other hitbox
         * @return true if the hitboxes intersect
         */
        public boolean intersects(Hitbox o) {
            return !(x + width < o.x || o.x + o.width < x ||
                     y + height < o.y || o.y + o.height < y);
        }
        
        @Override
        public String toString() {
            return "Hitbox[x=" + x + ", y=" + y + ", w=" + width + ", h=" + height + "]";
        }
    }
}