package com.streetfighter2d;

import com.streetfighter2d.sound.SoundManager;
import com.streetfighter2d.ui.MainMenu;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main entry point for the StreetFighter2D JavaFX application.
 * <p>
 * This class initializes the application window, loads background music,
 * and displays the main menu on startup. It also handles proper resource
 * cleanup when the application closes.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see MainMenu
 * @see SoundManager
 */
public class App extends Application {
    
    /**
     * Called automatically by JavaFX when the application starts.
     * <p>
     * Initializes background music and displays the main menu.
     * </p>
     * 
     * @param stage the primary application window
     */
    @Override
    public void start(Stage stage) {
        SoundManager.playLoop("/assets_fixed/music/found_music2.wav", 0.3);
        MainMenu menu = new MainMenu(stage);
        menu.showMenu();
    }

    /**
     * Called automatically when the application is closed.
     * <p>
     * Stops all playing audio and releases audio resources.
     * </p>
     */
    @Override
    public void stop() {
        SoundManager.stop();
    }

    /**
     * Main method - Java entry point for the application.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}