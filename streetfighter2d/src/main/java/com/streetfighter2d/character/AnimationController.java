package com.streetfighter2d.character;

import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.streetfighter2d.enums.CharacterState;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Animation controller for characters.
 * <p>
 * This class manages the loading, storage, and playback of character animations.
 * It supports automatic or single-loop animations and precise frame timing with delta time.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see CharacterState
 */
public class AnimationController {

    private final ImageView view;

    // Animation map
    private final Map<CharacterState, List<Image>> animations = new HashMap<>();

    // Current state
    private CharacterState currentState = null;

    // Current animation
    private List<Image> currentFrames = null;
    private int frameIndex = 0;

    // Duration per frame (ms → converted to seconds)
    private double frameDurationSec = 0.05; // default 50ms
    private double frameTimer = 0;

    private boolean loop = true;

    /**
     * Constructs an animation controller for a given ImageView.
     * 
     * @param view the ImageView that will display the animations
     */
    public AnimationController(ImageView view) {
        this.view = view;
    }

    /**
     * Loads and registers all frames of an animation from a folder.
     * <p>
     * Images must be in PNG format and will be sorted alphabetically.
     * </p>
     * 
     * @param state the character state for this animation
     * @param folderPath the path to the folder containing the frames
     */
    public void addAnimation(CharacterState state, String folderPath) {

        List<Image> frames = loadFrames(folderPath);

        if (!frames.isEmpty()) {
            animations.put(state, frames);

            if (view.getImage() == null) {
                view.setImage(frames.get(0));
            }
        }
    }

    /**
     * Starts playing an animation.
     * <p>
     * Some animations will loop automatically (IDLE, WALK), while
     * others only play once (JUMP, ATTACK, DEATH).
     * </p>
     * 
     * @param state the animation state to play
     * @param frameDurationMs the duration of each frame in milliseconds
     */
    public void play(CharacterState state, int frameDurationMs) {

        if (currentState == state)
            return;

        currentState = state;
        currentFrames = animations.get(state);

        if (currentFrames == null || currentFrames.isEmpty()) {
            System.out.println("No frames for state: " + state);
            return;
        }

        frameIndex = 0;
        frameTimer = 0;

        // convert ms → seconds
        this.frameDurationSec = frameDurationMs / 1000.0;

        // Loop based on state
        loop = switch (state) {
            case JUMP, JUMP_FORWARD, JUMP_BACKWARD,
                 DASH_FORWARD, DASH_BACKWARD, 
                 HIT_PUNCH, HIT_KICK, HIT_SPECIAL,
                 PUNCH_1, PUNCH_2, PUNCH_3,
                 KICK_1, KICK_2, KICK_3,
                 WIN, DEATH -> false;
            default -> true;
        };

        // Initial frame
        view.setImage(currentFrames.get(0));
    }

    /**
     * Updates the current animation with delta time.
     * <p>
     * This method should be called every frame of the game loop.
     * </p>
     * 
     * @param dt the time elapsed since the last frame in seconds
     */
    public void update(double dt) {

        if (currentFrames == null || currentFrames.isEmpty())
            return;

        frameTimer += dt;

        if (frameTimer >= frameDurationSec) {

            frameTimer -= frameDurationSec;
            frameIndex++;

            if (frameIndex >= currentFrames.size()) {

                if (loop) {
                    frameIndex = 0;
                } else {
                    frameIndex = currentFrames.size() - 1; // stay on last frame
                }
            }

            view.setImage(currentFrames.get(frameIndex));
        }
    }

    /**
     * Returns the number of frames in a given animation.
     * 
     * @param state the animation state
     * @return the number of frames, or 0 if the animation doesn't exist
     */
    public int getFrameCount(CharacterState state) {
        List<Image> l = animations.get(state);
        return (l != null) ? l.size() : 0;
    }

    /**
     * Loads all PNG images from a resource folder.
     * 
     * @param folderPath the path to the folder (relative to resources)
     * @return the list of loaded images, or an empty list if the folder doesn't exist
     */
    private List<Image> loadFrames(String folderPath) {

        List<Image> frames = new ArrayList<>();
        URL folderURL = getClass().getResource(folderPath);

        if (folderURL == null) {
            System.out.println("Folder not found: " + folderPath);
            return frames;
        }

        try {

            String path = folderURL.toString();

            if (path.startsWith("file:")) {

                var folder = new java.io.File(folderURL.toURI());
                var files = folder.listFiles((dir, name) -> name.endsWith(".png"));

                if (files != null) {
                    Arrays.sort(files);

                    for (var f : files) {
                        Image img = new Image(f.toURI().toString(), false);

                        if (!img.isError())
                            frames.add(img);
                    }
                }
            }

        } catch (URISyntaxException e) {}

        return frames;
    }
}