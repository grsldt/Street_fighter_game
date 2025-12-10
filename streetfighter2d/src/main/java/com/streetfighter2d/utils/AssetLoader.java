package com.streetfighter2d.utils;

import javafx.scene.image.Image;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Static utility class for loading game assets (images, sounds, music).
 * <p>
 * Provides convenient methods to load resources from the classpath with
 * proper error handling. All loading operations throw IllegalArgumentException
 * if the resource cannot be found.
 * </p>
 * <p>
 * This class cannot be instantiated (private constructor).
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 */
public final class AssetLoader {
    
    private AssetLoader() {
        // Prevent instantiation
    }

    /**
     * Loads an image from the game resources.
     * <p>
     * Images are cached by JavaFX, so repeated loads of the same path
     * return the same Image instance.
     * </p>
     * 
     * @param path the resource path relative to classpath (e.g., "/assets/portraits/golem.png")
     * @return the loaded Image
     * @throws IllegalArgumentException if the image does not exist
     */
    public static Image loadImage(String path) {
        var url = AssetLoader.class.getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("❌ Image not found: " + path);
        }
        return new Image(url.toExternalForm());
    }

    /**
     * Loads a short sound effect from resources.
     * <p>
     * Uses AudioClip for better performance with short, frequently-played sounds
     * like attack impacts or menu clicks. AudioClip pre-loads the entire audio
     * into memory.
     * </p>
     * 
     * @param path the resource path relative to classpath (e.g., "/assets/sounds/punch.wav")
     * @return the loaded AudioClip
     * @throws IllegalArgumentException if the sound does not exist
     */
    public static AudioClip loadSound(String path) {
        var url = AssetLoader.class.getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("❌ Sound not found: " + path);
        }
        return new AudioClip(url.toExternalForm());
    }

    /**
     * Loads music or long-form audio from resources.
     * <p>
     * Uses MediaPlayer for better memory efficiency with longer audio files.
     * MediaPlayer streams audio rather than loading it entirely into memory.
     * </p>
     * 
     * @param path the resource path relative to classpath (e.g., "/assets/music/theme.mp3")
     * @return a configured MediaPlayer ready to play
     * @throws IllegalArgumentException if the music file does not exist
     */
    public static MediaPlayer loadMusic(String path) {
        var url = AssetLoader.class.getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("❌ Music not found: " + path);
        }
        Media media = new Media(url.toExternalForm());
        return new MediaPlayer(media);
    }
}