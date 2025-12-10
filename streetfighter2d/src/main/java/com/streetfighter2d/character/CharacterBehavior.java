package com.streetfighter2d.character;

import com.streetfighter2d.enums.AttackType;

import javafx.scene.layout.Pane;

/**
 * Interface defining the basic behaviors of a combat character.
 * <p>
 * This interface specifies all the actions a character must be able to perform
 * in the game, including movement, attacks, damage handling,
 * and update/render methods.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public interface CharacterBehavior {
    
    /**
     * Moves the character forward.
     * <p>
     * The "forward" direction depends on the character's orientation (facingRight).
     * </p>
     *
     * @param pane the game pane
     */
    void moveForward(Pane pane);
    
    /**
     * Moves the character backward.
     * <p>
     * The "backward" direction depends on the character's orientation (facingRight).
     * </p>
     *
     * @param pane the game pane
     */
    void moveBackward(Pane pane);
    
    /**
     * Stops the character's movement.
     */
    void stopMoving();
    
    /**
     * Makes the character jump.
     */
    void jump();
    
    /**
     * Performs an attack.
     *
     * @param type the attack type
     */
    void attack(AttackType type);
    
    /**
     * Performs a special attack.
     */
    void specialAttack();
    
    /**
     * Inflicts damage to the character.
     *
     * @param amount the amount of damage
     * @param attackType the type of attack that caused the damage
     */
    void takeDamage(double amount, AttackType attackType);
    
    /**
     * Renders the character on screen.
     */
    void render();
    
    /**
     * Updates the character's state.
     *
     * @param dt the time elapsed since the last frame (delta time) in seconds
     */
    void update(double dt);
}