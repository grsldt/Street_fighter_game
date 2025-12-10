package com.streetfighter2d.utils;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import javafx.scene.image.Image;

/**
 * Loader for projectile animations and sprites.
 * <p>
 * Handles loading animated projectiles from:
 * - File system directories (e.g., user-provided assets)
 * - Java class resources (e.g., bundled assets)
 * </p>
 * <p>
 * Animation frames are sorted alphabetically by filename to ensure
 * proper frame ordering (frame_0.png, frame_1.png, etc.).
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see AssetLoader
 */
public class ProjectileLoader {
    
    /**
     * Loads an animation sequence from a file system directory.
     * <p>
     * Searches the specified folder for all PNG files, sorts them alphabetically,
     * and loads them as Image objects in order. Useful for loading custom or
     * dynamically-generated projectile animations.
     * </p>
     * 
     * @param folderPath the absolute or relative path to the folder containing animation frames
     * @return a List of Image objects in frame order, empty if folder not found or no PNGs present
     */
    public static List<Image> loadProjectileAnimation(String folderPath) {
        List<Image> frames = new ArrayList<>();
        
        try {
            File folder = new File(folderPath);
            
            if (!folder.exists() || !folder.isDirectory()) {
                System.out.println("[ProjectileLoader] Folder not found: " + folderPath);
                return frames;
            }
            
            // Get all PNG files
            File[] files = folder.listFiles((dir, name) -> 
                name.toLowerCase().endsWith(".png")
            );
            
            if (files == null || files.length == 0) {
                System.out.println("[ProjectileLoader] No PNG files found in: " + folderPath);
                return frames;
            }
            
            // Sort by filename for proper frame ordering
            Arrays.sort(files, Comparator.comparing(File::getName));
            
            // Load each frame
            for (File file : files) {
                try {
                    Image frame = new Image(file.toURI().toString());
                    frames.add(frame);
                } catch (Exception e) {
                    System.out.println("[ProjectileLoader] Failed to load: " + file.getName());
                }
            }
            
            System.out.println("[ProjectileLoader] Loaded " + frames.size() + " frames from: " + folderPath);
            
        } catch (Exception e) {
            System.out.println("[ProjectileLoader] Error loading animation: " + e.getMessage());
            e.printStackTrace();
        }
        
        return frames;
    }
    
    /**
     * Loads an animation sequence from the Java class resources (bundled assets).
     * <p>
     * Searches the specified resource path for all PNG files, sorts them, and
     * loads them as Image objects. Useful for loading projectile animations that
     * are packaged with the application.
     * </p>
     * 
     * @param resourcePath the resource path relative to classpath (e.g., "/assets/projectiles/fireball/")
     * @return a List of Image objects in frame order, empty if resource not found or no PNGs present
     */
    public static List<Image> loadProjectileAnimationFromResources(String resourcePath) {
        List<Image> frames = new ArrayList<>();
        
        try {
            // Attempt to load from resources
            var resource = ProjectileLoader.class.getResource(resourcePath);
            
            if (resource == null) {
                System.out.println("[ProjectileLoader] Resource not found: " + resourcePath);
                return frames;
            }
            
            File folder = new File(resource.toURI());
            
            if (!folder.exists() || !folder.isDirectory()) {
                System.out.println("[ProjectileLoader] Not a valid directory: " + resourcePath);
                return frames;
            }
            
            // Get and sort PNG files
            File[] files = folder.listFiles((dir, name) -> 
                name.toLowerCase().endsWith(".png")
            );
            
            if (files == null || files.length == 0) {
                System.out.println("[ProjectileLoader] No PNG files in resources: " + resourcePath);
                return frames;
            }
            
            Arrays.sort(files, Comparator.comparing(File::getName));
            
            // Load frames
            for (File file : files) {
                try {
                    Image frame = new Image(file.toURI().toString());
                    frames.add(frame);
                } catch (Exception e) {
                    System.out.println("[ProjectileLoader] Failed to load frame: " + file.getName());
                }
            }
            
            System.out.println("[ProjectileLoader] Loaded " + frames.size() + " frames from resources: " + resourcePath);
            
        } catch (Exception e) {
            System.out.println("[ProjectileLoader] Error: " + e.getMessage());
            e.printStackTrace();
        }
        
        return frames;
    }
    
    /**
     * Loads a single projectile image from resources.
     * <p>
     * Convenience method for non-animated projectiles or when a single
     * sprite frame is all that's needed.
     * </p>
     * 
     * @param imagePath the resource path to the image (e.g., "/assets/projectiles/fireball.png")
     * @return the loaded Image, or null if loading fails
     */
    public static Image loadProjectileImage(String imagePath) {
        try {
            return AssetLoader.loadImage(imagePath);
        } catch (Exception e) {
            System.out.println("[ProjectileLoader] Failed to load image: " + imagePath);
            return null;
        }
    }
}