package com.streetfighter2d.character;

import com.streetfighter2d.utils.AssetLoader;

import javafx.scene.image.Image;

/**
 * Template defining the static characteristics of a character.
 * <p>
 * A CharacterTemplate is a blueprint used to create instances of {@link Character}.
 * It contains all immutable data for a character: statistics, asset paths,
 * sound configuration, etc.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 * @see CharacterLibrary
 */
public class CharacterTemplate {
    
    /** Technical name of the character (used internally) */
    private final String name;
    
    /** Display name of the character (visible to the player) */
    private final String displayName;
    
    /** Maximum health points */
    private final int maxHp;
    
    /** Maximum energy (for special attacks) */
    private final int maxEnergy;
    
    /** Movement speed (pixels per second) */
    private final double moveSpeed;
    
    /** Jump force (maximum height) */
    private final double jumpForce;
    
    /** Sprite display scale (1.0 = normal size) */
    private final double scale;
    
    /** Path to the folder containing all character assets */
    protected final String assetPath;
    
    /** Path to the character's portrait image */
    private final String portraitPath;
    
    /** Preloaded portrait image */
    private final Image portrait;
    
    /** Character's sound configuration */
    private final CharacterSound sound;
    
    /** Taunt animation duration in seconds */
    protected double tauntDuration;

    /**
     * Creates a new character template with all characteristics.
     * 
     * @param name the technical name (e.g., "akuma")
     * @param displayName the display name (e.g., "Akuna-ma-Tata")
     * @param maxHp the maximum health points
     * @param maxEnergy the maximum energy
     * @param moveSpeed the movement speed in pixels/second
     * @param jumpForce the jump force
     * @param scale the sprite scale (1.0 = normal size)
     * @param assetPath the path to the assets folder
     * @param portraitPath the path to the portrait image
     * @param sound the character's sound configuration
     * @param taunt the taunt duration in seconds
     */
    public CharacterTemplate(
        String name,
        String displayName,
        int maxHp,
        int maxEnergy,
        double moveSpeed,
        double jumpForce,
        double scale,
        String assetPath,
        String portraitPath,
        CharacterSound sound,
        double taunt
    ) {
        this.name = name;
        this.displayName = displayName;
        this.maxHp = maxHp;
        this.maxEnergy = maxEnergy;
        this.moveSpeed = moveSpeed;
        this.jumpForce = jumpForce;
        this.scale = scale;
        this.assetPath = assetPath;
        this.portraitPath = portraitPath;
        this.portrait = AssetLoader.loadImage(portraitPath);
        this.sound = sound;
        this.tauntDuration = taunt;
    }

    /**
     * Returns the character's technical name.
     * @return the technical name
     */
    public String getName() { return name; }
    
    /**
     * Returns the character's display name.
     * @return the name visible to the player
     */
    public String getDisplayName() { return displayName; }
    
    /**
     * Returns the maximum health points.
     * @return the max HP
     */
    public int getMaxHp() { return maxHp; }
    
    /**
     * Returns the maximum energy.
     * @return the max energy
     */
    public int getMaxEnergy() { return maxEnergy; }
    
    /**
     * Returns the movement speed.
     * @return the speed in pixels per second
     */
    public double getMoveSpeed() { return moveSpeed; }
    
    /**
     * Returns the jump force.
     * @return the jump force
     */
    public double getJumpForce() { return jumpForce; }
    
    /**
     * Returns the sprite display scale.
     * @return the scale (1.0 = normal size)
     */
    public double getScale() { return scale; }
    
    /**
     * Returns the path to the assets folder.
     * @return the relative path
     */
    public String getAssetPath() { return assetPath; }
    
    /**
     * Returns the path to the portrait image.
     * @return the relative path
     */
    public String getPortraitPath() { return portraitPath; }
    
    /**
     * Returns the preloaded portrait image.
     * @return the portrait Image object
     */
    public Image getPortrait() { return portrait; }
    
    /**
     * Returns the character's sound configuration.
     * @return the CharacterSound object
     */
    public CharacterSound getSound() { return sound; }
    
    /**
     * Returns the taunt animation duration.
     * @return the duration in seconds
     */
    public double getTauntDuration() { return tauntDuration; }
}