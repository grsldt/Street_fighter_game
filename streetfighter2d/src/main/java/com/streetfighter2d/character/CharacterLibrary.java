package com.streetfighter2d.character;

import java.util.List;

/**
 * Centralized library of playable characters.
 * <p>
 * This class contains all available character templates (models)
 * in the game as static constants.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see CharacterTemplate
 */
public class CharacterLibrary {
    
    /**
     * Akuma (Akuna-ma-Tata) template.
     * <p>
     * Offensive character with:
     * <ul>
     *   <li>HP: 5000 (High)</li>
     *   <li>Energy: 4500</li>
     *   <li>Speed: 2.5</li>
     *   <li>Powerful projectiles</li>
     * </ul>
     * </p>
     */
    public static final CharacterTemplate AKUMA = new CharacterTemplate(
        "akuma",
        "Akuna-ma-Tata",
        5000,
        4500,
        2.5,
        15.0,
        1.15,
        "/assets_fixed/Akuna-ma-Tata",
        "/assets_fixed/characters_profiles/Akuna-ma-Tata.png",
        CharacterSoundLibrary.MALE,
        1.5
    );
    
    /**
     * Chun-Li (Chef-Li) template.
     * <p>
     * Fast character with:
     * <ul>
     *   <li>HP: 4500</li>
     *   <li>Energy: 5000 (High)</li>
     *   <li>Speed: 2.8 (Fast)</li>
     *   <li>Powerful combos</li>
     * </ul>
     * </p>
     */
    public static final CharacterTemplate CHUN = new CharacterTemplate(
        "Chef-Li",
        "Chef-Li",
        4500,
        5000,
        2.8,
        18.0,
        1.0,
        "/assets_fixed/Chef-Li",
        "/assets_fixed/characters_profiles/Chef-Li.png",
        CharacterSoundLibrary.FEMALE,
        2.5
    );
    
    /**
     * Immutable list of all available characters.
     * <p>
     * Primarily used for the character selection screen.
     * </p>
     */
    public static final List<CharacterTemplate> CHARACTERS = List.of(
        AKUMA,
        CHUN
    );
}