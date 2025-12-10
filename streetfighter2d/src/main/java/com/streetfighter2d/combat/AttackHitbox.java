package com.streetfighter2d.combat;

import com.streetfighter2d.character.Character;
import com.streetfighter2d.character.actions.AttackAction;
import com.streetfighter2d.collision.CollisionManager;

import javafx.geometry.Point2D;

/**
 * Manages attack hitboxes and hit detection.
 * <p>
 * This class calculates the position and dimensions of attack hitboxes
 * based on the character's position, facing direction, and attack properties.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see AttackAction
 * @see Character
 */
public class AttackHitbox {
    
    /** X coordinate of the hitbox */
    private final double x;
    
    /** Y coordinate of the hitbox */
    private final double y;
    
    /** Width of the hitbox */
    private final double width;
    
    /** Height of the hitbox */
    private final double height;
    
    /**
     * Creates an attack hitbox.
     * 
     * @param x the X coordinate
     * @param y the Y coordinate
     * @param width the width
     * @param height the height
     */
    public AttackHitbox(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    
    /**
     * Calculates the attack hitbox for a character's attack.
     * <p>
     * The hitbox is positioned based on:
     * <ul>
     *   <li>Character's position and facing direction</li>
     *   <li>Attack's offset and range properties</li>
     *   <li>Character's dimensions</li>
     * </ul>
     * The hitbox is vertically centered on the character.
     * </p>
     * 
     * @param attacker the attacking character
     * @param attack the attack action
     * @return the calculated attack hitbox
     */
    public static AttackHitbox getAttackHitbox(Character attacker, AttackAction attack) {
        Point2D pos = attacker.getPosition();
        boolean facingRight = attacker.isFacingRight();
        
        double offsetX = attack.getAttackOffsetX();
        double rangeX = attack.getAttackRangeX();
        double rangeY = attack.getAttackRangeY();
        
        // Position of attack hitbox
        double hitboxX;
        if (facingRight) {
            hitboxX = pos.getX() + attacker.getWidth() / 2 + offsetX;
        } else {
            hitboxX = pos.getX() + attacker.getWidth() / 2 - offsetX - rangeX;
        }
        
        // Center vertically on the character
        double hitboxY = pos.getY() + (attacker.getHeight() - rangeY) / 2;
        
        return new AttackHitbox(hitboxX, hitboxY, rangeX, rangeY);
    }
    
    /**
     * Checks if this attack hitbox hits a target character.
     * <p>
     * Uses AABB collision detection with the target's character hitbox.
     * </p>
     * 
     * @param target the target character
     * @return true if the attack hits
     */
    public boolean hits(Character target) {
        var targetHitbox = CollisionManager.getCharacterHitbox(target);
        return !(x + width < targetHitbox.x || 
                 targetHitbox.x + targetHitbox.width < x ||
                 y + height < targetHitbox.y || 
                 targetHitbox.y + targetHitbox.height < y);
    }
    
    @Override
    public String toString() {
        return "AttackHitbox[x=" + x + ", y=" + y + ", w=" + width + ", h=" + height + "]";
    }
}