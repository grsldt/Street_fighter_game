package com.streetfighter2d.character;

import com.streetfighter2d.sound.SoundManager;

/**
 * Sound manager for a character.
 * <p>
 * This class centralizes all paths to a character's audio files
 * and provides methods to play them easily.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see CharacterSoundLibrary
 * @see SoundManager
 */
public class CharacterSound {
    
    /** Path to the jump sound file */
    private final String jumpSoundPath;
    
    /** Path to the damage sound file */
    private final String damageSoundPath;
    
    /** Path to the taunt sound file (loop) */
    private final String tauntSoundPath;
    
    /** Path to the special attack 1 sound file */
    private final String special1SoundPath;
    
    /** Path to the special attack 2 sound file */
    private final String special2SoundPath;
    
    /** Path to the special attack 3 sound file */
    private final String special3SoundPath;
    
    /** Path to the victory sound file */
    private final String winSoundPath;

    /**
     * Constructs a sound configuration for a character.
     * 
     * @param jumpSoundPath path to the jump sound
     * @param damageSoundPath path to the damage sound
     * @param tauntSoundPath path to the taunt sound
     * @param special1SoundPath path to the special 1 sound
     * @param special2SoundPath path to the special 2 sound
     * @param special3SoundPath path to the special 3 sound
     * @param winSoundPath path to the victory sound
     */
    public CharacterSound(
        String jumpSoundPath,
        String damageSoundPath,
        String tauntSoundPath,
        String special1SoundPath,
        String special2SoundPath,
        String special3SoundPath,
        String winSoundPath
    ) {
        this.jumpSoundPath = jumpSoundPath;
        this.damageSoundPath = damageSoundPath;
        this.tauntSoundPath = tauntSoundPath;
        this.special1SoundPath = special1SoundPath;
        this.special2SoundPath = special2SoundPath;
        this.special3SoundPath = special3SoundPath;
        this.winSoundPath = winSoundPath;
    }

    /**
     * Returns the jump sound path.
     * @return the path to the audio file
     */
    public String getJumpSound() {
        return this.jumpSoundPath;
    }
    
    /**
     * Returns the damage sound path.
     * @return the path to the audio file
     */
    public String getDamageSoundPath() {
        return this.damageSoundPath;
    }
    
    /**
     * Returns the taunt sound path.
     * @return the path to the audio file
     */
    public String getTauntSoundPath() {
        return this.tauntSoundPath;
    }
    
    /**
     * Returns the special 1 sound path.
     * @return the path to the audio file
     */
    public String getSpecial1() {
        return this.special1SoundPath;
    }
    
    /**
     * Returns the special 2 sound path.
     * @return the path to the audio file
     */
    public String getSpecial2() {
        return this.special2SoundPath;
    }
    
    /**
     * Returns the special 3 sound path.
     * @return the path to the audio file
     */
    public String getSpecial3() {
        return this.special3SoundPath;
    }
    
    /**
     * Returns the victory sound path.
     * @return the path to the audio file
     */
    public String getWinSoundPath() {
        return this.winSoundPath;
    }

    /**
     * Plays the character's jump sound.
     */
    public void playJump() {
        if (jumpSoundPath != null) {
            SoundManager.playSfxPublic(jumpSoundPath);
        }
    }
    
    /**
     * Plays the damage sound.
     */
    public void playDamage() {
        if (damageSoundPath != null) {
            SoundManager.playSfxPublic(damageSoundPath);
        }
    }
    
    /**
     * Starts the taunt sound loop.
     * <p>
     * The sound loops until {@link #stopTauntLoop()} is called.
     * The volume is reduced to 90% to avoid covering other sounds.
     * </p>
     */
    public void playTauntLoop() {
        if (tauntSoundPath != null) {
            SoundManager.playTauntLoop(tauntSoundPath, 0.9);
        }
    }
    
    /**
     * Stops the taunt sound loop.
     */
    public void stopTauntLoop() {
        SoundManager.stopTauntLoop();
    }
    
    /**
     * Plays the special attack 1 sound.
     */
    public void playSpecial1() {
        if (special1SoundPath != null) {
            SoundManager.playSfxPublic(special1SoundPath);
        }
    }
    
    /**
     * Plays the special attack 2 sound.
     */
    public void playSpecial2() {
        if (special2SoundPath != null) {
            SoundManager.playSfxPublic(special2SoundPath);
        }
    }
    
    /**
     * Plays the special attack 3 sound.
     */
    public void playSpecial3() {
        if (special3SoundPath != null) {
            SoundManager.playSfxPublic(special3SoundPath);
        }
    }
    
    /**
     * Plays the character's victory sound.
     */
    public void playWin() {
        System.out.println("[WIN] playWin() called with path = " + winSoundPath);
        if (winSoundPath != null) {
            SoundManager.playSfxPublic(winSoundPath);
        } else {
            System.out.println("[WIN][ERROR] winSoundPath == null");
        }
    }
}