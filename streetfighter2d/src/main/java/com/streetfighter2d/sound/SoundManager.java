package com.streetfighter2d.sound;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Centralized sound manager for the game.
 * <p>
 * Manages background music loops and punctual sound effects.
 * All methods are static for global access throughout the application.
 * </p>
 * 
 * <p><b>Features:</b></p>
 * <ul>
 *   <li>Background music with infinite loop</li>
 *   <li>Sound effects (one-shot playback)</li>
 *   <li>Taunt sound loops</li>
 *   <li>Volume control</li>
 *   <li>Automatic resource cleanup</li>
 * </ul>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 */
public final class SoundManager {

    /** Player for background music */
    private static MediaPlayer musicPlayer;
    
    /** Player for taunt loops */
    private static MediaPlayer tauntPlayer;

    /**
     * Private constructor to prevent instantiation.
     * This is a utility class with only static methods.
     */
    private SoundManager() {}

    /**
     * Plays background music in an infinite loop.
     * <p>
     * Automatically stops any currently playing music before starting the new one.
     * </p>
     *
     * @param resourcePath the path to the audio file in resources
     * @param volume the music volume (0.0 to 1.0)
     */
    public static void playLoop(String resourcePath, double volume) {
        stop(); // Stop old music if needed

        var url = SoundManager.class.getResource(resourcePath);
        if (url == null) {
            System.err.println("[SoundManager] Music not found: " + resourcePath);
            return;
        }

        try {
            musicPlayer = new MediaPlayer(new Media(url.toExternalForm()));
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            musicPlayer.setVolume(volume);
            musicPlayer.play();
        } catch (Exception ex) {
            System.err.println("[SoundManager] Music ERROR: " + ex);
        }
    }

    /**
     * Stops and releases the current background music.
     */
    public static void stop() {
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.dispose();
            musicPlayer = null;
        }
    }

    /**
     * Stops all sounds managed globally by SoundManager.
     * <p>
     * Currently equivalent to stop(), but extensible for additional MediaPlayers.
     * </p>
     */
    public static void stopAll() {
        stop();
        stopTauntLoop();
    }

    /**
     * Adjusts the background music volume.
     *
     * @param volume the new volume (0.0 to 1.0)
     */
    public static void setVolume(double volume) {
        if (musicPlayer != null) {
            musicPlayer.setVolume(volume);
        }
    }

    /**
     * Plays the button click sound.
     */
    public static void playClick() {
        playSfx("/assets_fixed/music/click_sound_fixed.wav", 0.7);
    }

    /**
     * Plays the "Fight!" sound effect.
     */
    public static void playFight() {
        playSfx("/assets_fixed/music/play_fight.wav", 0.9);
    }

    /**
     * Public method to play a generic SFX.
     * <p>
     * Used by CharacterSound for jumps, damage sounds, etc.
     * </p>
     *
     * @param resourcePath the path to the audio file in resources
     */
    public static void playSfxPublic(String resourcePath) {
        System.out.println("[SoundManager] playSfxPublic -> " + resourcePath);
        playSfx(resourcePath, 0.7); // Default volume
    }

    /**
     * Plays a punctual sound effect.
     * <p>
     * The player is automatically disposed at the end of playback.
     * </p>
     *
     * @param resourcePath the path to the audio file in resources
     * @param volume the sound effect volume (0.0 to 1.0)
     */
    private static void playSfx(String resourcePath, double volume) {
        var url = SoundManager.class.getResource(resourcePath);
        System.out.println("[SoundManager] playSfx: " + resourcePath + " -> " + url);

        if (url == null) {
            System.err.println("[SoundManager] SFX not found: " + resourcePath);
            return;
        }

        try {
            MediaPlayer sfx = new MediaPlayer(new Media(url.toExternalForm()));
            sfx.setVolume(volume);
            sfx.play();
            sfx.setOnEndOfMedia(() -> {
                sfx.stop();
                sfx.dispose();
            });

        } catch (Exception ex) {
            System.err.println("[SoundManager] SFX ERROR: " + ex);
        }
    }

    /**
     * Plays a taunt sound in an infinite loop.
     *
     * @param resourcePath the path to the taunt audio file
     * @param volume the volume (0.0 to 1.0)
     */
    public static void playTauntLoop(String resourcePath, double volume) {
        stopTauntLoop();

        var url = SoundManager.class.getResource(resourcePath);
        if (url == null) {
            System.err.println("[SoundManager] Taunt not found: " + resourcePath);
            return;
        }

        try {
            tauntPlayer = new MediaPlayer(new Media(url.toExternalForm()));
            tauntPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Infinite loop
            tauntPlayer.setVolume(volume);
            tauntPlayer.play();
        } catch (Exception ex) {
            System.err.println("[SoundManager] Taunt ERROR: " + ex);
        }
    }

    /**
     * Stops the taunt loop.
     */
    public static void stopTauntLoop() {
        if (tauntPlayer != null) {
            tauntPlayer.stop();
            tauntPlayer.dispose();
            tauntPlayer = null;
        }
    }
}