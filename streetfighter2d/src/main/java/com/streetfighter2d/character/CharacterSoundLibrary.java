package com.streetfighter2d.character;

/**
 * Library of sound configurations for characters.
 * <p>
 * This class contains predefined sound profiles used by characters.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see CharacterSound
 */
public class CharacterSoundLibrary {
    
    /**
     * Male sound configuration.
     * <p>
     * Used by male characters like Akuma.
     * Contains deep voices and powerful shouts.
     * </p>
     */
    public static final CharacterSound MALE = new CharacterSound(
        "/assets_fixed/music/jump_sound_man.wav",
        "/assets_fixed/music/damage_akuma.wav",
        "/assets_fixed/music/taunt_akuma.wav",
        "/assets_fixed/music/special1_akuma_x.wav",
        "/assets_fixed/music/special2_akuma_c.wav",
        "/assets_fixed/music/special3_akuma_v.wav",
        "/assets_fixed/music/victoir_akuma.wav"
    );
    
    /**
     * Female sound configuration.
     * <p>
     * Used by female characters like Chun-Li.
     * Contains high-pitched voices and dynamic shouts.
     * </p>
     */
    public static final CharacterSound FEMALE = new CharacterSound(
        "/assets_fixed/music/jump_sound_woman.wav",
        "/assets_fixed/music/damage_chun_li.wav",
        "/assets_fixed/music/taunt_chun.wav",
        "/assets_fixed/music/special1_chun_x.wav",
        "/assets_fixed/music/special2_chun_c.wav",
        "/assets_fixed/music/special3_chun_v.wav",
        "/assets_fixed/music/victoir_chun.wav"
    );
}