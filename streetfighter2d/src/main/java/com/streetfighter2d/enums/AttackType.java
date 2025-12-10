package com.streetfighter2d.enums;

/**
 * Enumeration of all available attack types.
 * <p>
 * Attacks are divided into two categories:
 * <ul>
 *   <li><b>Basic attacks:</b> 3 punches and 3 kicks (no energy cost)</li>
 *   <li><b>Special attacks:</b> 3 special moves (require energy)</li>
 * </ul>
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see com.streetfighter2d.character.AttackConfig
 */
public enum AttackType {
    // Basic attacks
    /** Light punch */
    PUNCH_1,
    
    /** Medium punch */
    PUNCH_2,
    
    /** Heavy punch */
    PUNCH_3,
    
    /** Light kick */
    KICK_1,
    
    /** Medium kick */
    KICK_2,
    
    /** Heavy kick */
    KICK_3,
    
    // Special attacks
    /** First special attack (requires energy) */
    SPECIAL_1,
    
    /** Second special attack (requires energy) */
    SPECIAL_2,
    
    /** Third special attack (requires energy, often includes projectile) */
    SPECIAL_3
}