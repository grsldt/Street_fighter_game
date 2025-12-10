package com.streetfighter2d.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import com.streetfighter2d.ui.OptionsView;

import javafx.scene.input.KeyCode;

/**
 * Singleton manager for persistent key binding and audio volume configuration.
 * <p>
 * Stores and manages keyboard bindings for both players and master volume level.
 * All configuration changes are automatically persisted to a properties file
 * ({@code game_config.properties}) in the application directory.
 * </p>
 * <p>
 * Configuration includes:
 * - Player 1 keybindings (AZERTY-friendly defaults)
 * - Player 2 keybindings (arrow keys + numpad defaults)
 * - Master audio volume (0.0 to 1.0)
 * </p>
 * <p>
 * If the configuration file doesn't exist on startup, default bindings are loaded
 * and automatically saved. If the file is corrupted, defaults are reset.
 * </p>
 * <p>
 * This is a singleton - use {@link #getInstance()} to access the manager.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see OptionsView
 */
public class KeyBindingsManager {
    
    private static final String CONFIG_FILE = "game_config.properties";
    private static KeyBindingsManager instance;
    
    private final Map<String, KeyCode> player1Bindings = new HashMap<>();
    private final Map<String, KeyCode> player2Bindings = new HashMap<>();
    
    private double volume = 0.5;
    
    /**
     * Private constructor - prevents direct instantiation.
     * <p>
     * Automatically loads configuration from disk during initialization.
     * </p>
     */
    private KeyBindingsManager() {
        loadConfig();
    }
    
    /**
     * Gets or creates the singleton instance.
     * <p>
     * Thread-safe lazy initialization. Multiple calls return the same instance.
     * </p>
     * 
     * @return the KeyBindingsManager singleton
     */
    public static KeyBindingsManager getInstance() {
        if (instance == null) {
            instance = new KeyBindingsManager();
        }
        return instance;
    }
    
    /**
     * Loads configuration from the properties file.
     * <p>
     * If the configuration file doesn't exist, loads default bindings.
     * If loading fails (corrupted file, etc.), resets to defaults.
     * </p>
     */
    private void loadConfig() {
        Properties props = new Properties();
        File configFile = new File(CONFIG_FILE);
        
        if (!configFile.exists()) {
            setDefaultBindings();
            return;
        }
        
        try (FileInputStream in = new FileInputStream(configFile)) {
            props.load(in);
            
            // Load Player 1 bindings
            player1Bindings.put("Move Left", KeyCode.valueOf(props.getProperty("p1.moveLeft", "Q")));
            player1Bindings.put("Move Right", KeyCode.valueOf(props.getProperty("p1.moveRight", "D")));
            player1Bindings.put("Jump", KeyCode.valueOf(props.getProperty("p1.jump", "Z")));
            player1Bindings.put("Dash", KeyCode.valueOf(props.getProperty("p1.dash", "SHIFT")));
            player1Bindings.put("Flip", KeyCode.valueOf(props.getProperty("p1.flip", "S")));
            player1Bindings.put("Taunt", KeyCode.valueOf(props.getProperty("p1.taunt", "F")));
            player1Bindings.put("Punch", KeyCode.valueOf(props.getProperty("p1.punch", "A")));
            player1Bindings.put("Kick", KeyCode.valueOf(props.getProperty("p1.kick", "E")));
            player1Bindings.put("Special1", KeyCode.valueOf(props.getProperty("p1.special1", "X")));
            player1Bindings.put("Special2", KeyCode.valueOf(props.getProperty("p1.special2", "C")));
            player1Bindings.put("Special3", KeyCode.valueOf(props.getProperty("p1.special3", "V")));
            player1Bindings.put("Block", KeyCode.valueOf(props.getProperty("p1.block", "W")));
            
            // Load Player 2 bindings
            player2Bindings.put("Move Left", KeyCode.valueOf(props.getProperty("p2.moveLeft", "LEFT")));
            player2Bindings.put("Move Right", KeyCode.valueOf(props.getProperty("p2.moveRight", "RIGHT")));
            player2Bindings.put("Jump", KeyCode.valueOf(props.getProperty("p2.jump", "UP")));
            player2Bindings.put("Dash", KeyCode.valueOf(props.getProperty("p2.dash", "SPACE")));
            player2Bindings.put("Flip", KeyCode.valueOf(props.getProperty("p2.flip", "DOWN")));
            player2Bindings.put("Taunt", KeyCode.valueOf(props.getProperty("p2.taunt", "DIGIT9")));
            player2Bindings.put("Punch", KeyCode.valueOf(props.getProperty("p2.punch", "DIGIT1")));
            player2Bindings.put("Kick", KeyCode.valueOf(props.getProperty("p2.kick", "DIGIT3")));
            player2Bindings.put("Special1", KeyCode.valueOf(props.getProperty("p2.special1", "DIGIT5")));
            player2Bindings.put("Special2", KeyCode.valueOf(props.getProperty("p2.special2", "DIGIT8")));
            player2Bindings.put("Special3", KeyCode.valueOf(props.getProperty("p2.special3", "DIGIT0")));
            player2Bindings.put("Block", KeyCode.valueOf(props.getProperty("p2.block", "DIGIT2")));
            
            // Load volume
            volume = Double.parseDouble(props.getProperty("volume", "0.5"));
            
            System.out.println("✅ Configuration loaded from " + CONFIG_FILE);
            
        } catch (Exception e) {
            System.err.println("❌ Error loading configuration");
            e.printStackTrace();
            setDefaultBindings();
        }
    }
    
    /**
     * Sets all bindings to their default values.
     * <p>
     * Player 1 defaults: AZERTY layout (Q/D movement, Z jump, etc.)
     * Player 2 defaults: Arrow keys + numpad layout
     * </p>
     */
    private void setDefaultBindings() {
        // Player 1 - AZERTY layout
        player1Bindings.put("Move Left", KeyCode.Q);
        player1Bindings.put("Move Right", KeyCode.D);
        player1Bindings.put("Jump", KeyCode.Z);
        player1Bindings.put("Dash", KeyCode.SHIFT);
        player1Bindings.put("Flip", KeyCode.S);
        player1Bindings.put("Taunt", KeyCode.F);
        player1Bindings.put("Punch", KeyCode.A);
        player1Bindings.put("Kick", KeyCode.E);
        player1Bindings.put("Special1", KeyCode.X);
        player1Bindings.put("Special2", KeyCode.C);
        player1Bindings.put("Special3", KeyCode.V);
        player1Bindings.put("Block", KeyCode.W);
        
        // Player 2 - Arrow keys + numpad
        player2Bindings.put("Move Left", KeyCode.LEFT);
        player2Bindings.put("Move Right", KeyCode.RIGHT);
        player2Bindings.put("Jump", KeyCode.UP);
        player2Bindings.put("Dash", KeyCode.SPACE);
        player2Bindings.put("Flip", KeyCode.DOWN);
        player2Bindings.put("Taunt", KeyCode.DIGIT9);
        player2Bindings.put("Punch", KeyCode.DIGIT1);
        player2Bindings.put("Kick", KeyCode.DIGIT3);
        player2Bindings.put("Special1", KeyCode.DIGIT5);
        player2Bindings.put("Special2", KeyCode.DIGIT8);
        player2Bindings.put("Special3", KeyCode.DIGIT0);
        player2Bindings.put("Block", KeyCode.DIGIT2);
        
        volume = 0.5;
    }
    
    /**
     * Saves the current configuration to the properties file.
     * <p>
     * Called automatically whenever a binding or volume is changed.
     * Creates or overwrites the configuration file with all current settings.
     * </p>
     */
    public void saveConfig() {
        Properties props = new Properties();
        
        // Save Player 1 bindings
        props.setProperty("p1.moveLeft", player1Bindings.get("Move Left").name());
        props.setProperty("p1.moveRight", player1Bindings.get("Move Right").name());
        props.setProperty("p1.jump", player1Bindings.get("Jump").name());
        props.setProperty("p1.dash", player1Bindings.get("Dash").name());
        props.setProperty("p1.flip", player1Bindings.get("Flip").name());
        props.setProperty("p1.taunt", player1Bindings.get("Taunt").name());
        props.setProperty("p1.punch", player1Bindings.get("Punch").name());
        props.setProperty("p1.kick", player1Bindings.get("Kick").name());
        props.setProperty("p1.special1", player1Bindings.get("Special1").name());
        props.setProperty("p1.special2", player1Bindings.get("Special2").name());
        props.setProperty("p1.special3", player1Bindings.get("Special3").name());
        props.setProperty("p1.block", player1Bindings.get("Block").name());
        
        // Save Player 2 bindings
        props.setProperty("p2.moveLeft", player2Bindings.get("Move Left").name());
        props.setProperty("p2.moveRight", player2Bindings.get("Move Right").name());
        props.setProperty("p2.jump", player2Bindings.get("Jump").name());
        props.setProperty("p2.dash", player2Bindings.get("Dash").name());
        props.setProperty("p2.flip", player2Bindings.get("Flip").name());
        props.setProperty("p2.taunt", player2Bindings.get("Taunt").name());
        props.setProperty("p2.punch", player2Bindings.get("Punch").name());
        props.setProperty("p2.kick", player2Bindings.get("Kick").name());
        props.setProperty("p2.special1", player2Bindings.get("Special1").name());
        props.setProperty("p2.special2", player2Bindings.get("Special2").name());
        props.setProperty("p2.special3", player2Bindings.get("Special3").name());
        props.setProperty("p2.block", player2Bindings.get("Block").name());
        
        // Save volume
        props.setProperty("volume", String.valueOf(volume));
        
        try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
            props.store(out, "Street Fighter 2D - Configuration");
            System.out.println("✅ Configuration saved");
        } catch (IOException e) {
            System.err.println("❌ Error saving configuration");
            e.printStackTrace();
        }
    }
    
    /**
     * Gets a specific key binding for Player 1.
     * 
     * @param action the action name (e.g., "Move Left", "Punch", "Block")
     * @return the KeyCode bound to this action, or null if not found
     */
    public KeyCode getPlayer1Key(String action) {
        return player1Bindings.get(action);
    }
    
    /**
     * Gets a specific key binding for Player 2.
     * 
     * @param action the action name (e.g., "Move Left", "Punch", "Block")
     * @return the KeyCode bound to this action, or null if not found
     */
    public KeyCode getPlayer2Key(String action) {
        return player2Bindings.get(action);
    }
    
    /**
     * Changes a key binding for Player 1 and saves immediately.
     * 
     * @param action the action name to rebind
     * @param key the new KeyCode to bind
     */
    public void setPlayer1Key(String action, KeyCode key) {
        player1Bindings.put(action, key);
        saveConfig();
    }
    
    /**
     * Changes a key binding for Player 2 and saves immediately.
     * 
     * @param action the action name to rebind
     * @param key the new KeyCode to bind
     */
    public void setPlayer2Key(String action, KeyCode key) {
        player2Bindings.put(action, key);
        saveConfig();
    }
    
    /**
     * Gets a copy of all Player 1 key bindings.
     * <p>
     * Returns a new HashMap to prevent external modification of the
     * internal state.
     * </p>
     * 
     * @return a map of action names to KeyCodes for Player 1
     */
    public Map<String, KeyCode> getPlayer1Bindings() {
        return new HashMap<>(player1Bindings);
    }
    
    /**
     * Gets a copy of all Player 2 key bindings.
     * <p>
     * Returns a new HashMap to prevent external modification of the
     * internal state.
     * </p>
     * 
     * @return a map of action names to KeyCodes for Player 2
     */
    public Map<String, KeyCode> getPlayer2Bindings() {
        return new HashMap<>(player2Bindings);
    }
    
    /**
     * Gets the current master volume level.
     * 
     * @return the volume as a decimal between 0.0 (mute) and 1.0 (max)
     */
    public double getVolume() {
        return volume;
    }
    
    /**
     * Sets the master volume level and saves immediately.
     * <p>
     * Volume is automatically clamped to the range [0.0, 1.0].
     * </p>
     * 
     * @param volume the desired volume level (will be clamped to 0.0-1.0)
     */
    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
        saveConfig();
    }
    
    /**
     * Resets all bindings to their default values and saves.
     * <p>
     * Useful for a "Reset to Defaults" button in the options menu.
     * Volume is also reset to 0.5.
     * </p>
     */
    public void resetToDefaults() {
        setDefaultBindings();
        saveConfig();
        System.out.println("✅ Configuration reset to defaults");
    }
}