package com.streetfighter2d.enums;

/**
 * Enumeration of all possible character states and animations.
 * <p>
 * Each state corresponds to a specific animation and behavior:
 * <ul>
 *   <li><b>Movement:</b> IDLE, WALK, DASH, JUMP</li>
 *   <li><b>Combat:</b> PUNCH, KICK, SPECIAL attacks</li>
 *   <li><b>Reactions:</b> HIT, BLOCK, DEATH</li>
 *   <li><b>Special:</b> TAUNT, WIN</li>
 * </ul>
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see com.streetfighter2d.character.Character
 */
public enum CharacterState {
    // Basic states
    /** Standing still */
    IDLE,
    
    /** Walking forward */
    WALK_FORWARD,
    
    /** Walking backward */
    WALK_BACKWARD,
    
    /** Dashing forward */
    DASH_FORWARD,
    
    /** Dashing backward */
    DASH_BACKWARD,
    
    /** Jumping vertically */
    JUMP,
    
    /** Jumping forward */
    JUMP_FORWARD,
    
    /** Jumping backward */
    JUMP_BACKWARD,
    
    // Combat states
    /** Taunting the opponent */
    TAUNT,
    
    /** Blocking/defending */
    BLOCK,
    
    /** Victory pose */
    WIN,
    
    /** Hit by a punch */
    HIT_PUNCH,
    
    /** Hit by a kick */
    HIT_KICK,
    
    /** Hit by a special attack */
    HIT_SPECIAL,
    
    /** Death/knockout animation */
    DEATH,
    
    // Basic attacks - Punch
    /** Light punch attack */
    PUNCH_1,
    
    /** Medium punch attack */
    PUNCH_2,
    
    /** Heavy punch attack */
    PUNCH_3,
    
    // Basic attacks - Kick
    /** Light kick attack */
    KICK_1,
    
    /** Medium kick attack */
    KICK_2,
    
    /** Heavy kick attack */
    KICK_3,
    
    // Special attacks
    /** First special attack */
    SPECIAL_1,
    
    /** Second special attack */
    SPECIAL_2,
    
    /** Third special attack (often projectile-based) */
    SPECIAL_3
}