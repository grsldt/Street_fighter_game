package com.streetfighter2d.ui;

import com.streetfighter2d.GameController;
import com.streetfighter2d.character.Character;
import com.streetfighter2d.character.CharacterTemplate;
import com.streetfighter2d.maps.MapLibrary;
import com.streetfighter2d.maps.MapLibrary.MapInfo;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Game viewport displaying the combat arena and HUD.
 * <p>
 * Initializes and manages:
 * - The combat arena (game pane) with background map
 * - Player characters positioned on screen
 * - Health bars for both players
 * - Round timer display
 * - ESC key binding for pause menu
 * - The game controller for combat logic
 * </p>
 * <p>
 * The GameMap is the final step in the startup pipeline after character selection.
 * It creates the Scene that will be displayed on the main Stage.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see GameController
 * @see HealthBar
 * @see MenuGame
 */
public class GameMap {

    private static final double WIDTH = 1920;
    private static final double HEIGHT = 1080;

    private final Pane gamePane;
    private final StackPane root;
    private final Scene scene;

    private final GameController controller;
    private final HealthBar healthBar1;
    private final HealthBar healthBar2;
    private final TimerDisplay timerDisplay;
    private final MenuGame pauseMenu;

    private final MapInfo mapInfo;

    /**
     * Creates a new game map and initializes combat.
     * <p>
     * Sets up:
     * - Random map selection from MapLibrary
     * - Both character instances with starting positions
     * - HUD elements (health bars, timer)
     * - Game controller and main game loop
     * - Pause menu binding
     * - Scene for display
     * </p>
     * 
     * @param pseudo1 player 1's username
     * @param t1 player 1's character template
     * @param pseudo2 player 2's username
     * @param t2 player 2's character template
     * @param stage the main application window
     */
    public GameMap(String pseudo1, CharacterTemplate t1,
                   String pseudo2, CharacterTemplate t2,
                   Stage stage) {

        this.mapInfo = MapLibrary.getRandomMap();

        this.gamePane = createGamePane();

        this.controller = new GameController(gamePane, WIDTH, HEIGHT, t1, t2);

        Character c1 = controller.getPlayer(0).getCharacter();
        Character c2 = controller.getPlayer(1).getCharacter();

        this.healthBar1 = new HealthBar(pseudo1, c1.getMaxHp(), c1.getMaxEnergy(), false);
        this.healthBar2 = new HealthBar(pseudo2, c2.getMaxHp(), c2.getMaxEnergy(), true);
        this.timerDisplay = new TimerDisplay();

        // Link health bars to characters for automatic updates
        c1.setHealthBar(healthBar1);
        c2.setHealthBar(healthBar2);

        System.out.println("[debug] HealthBar linked to " + c1.getName());
        System.out.println("[debug] HealthBar linked to " + c2.getName());

        controller.setTimerDisplay(timerDisplay);
        controller.setHealthBars(healthBar1, healthBar2);

        HBox hud = createHUD();
        gamePane.getChildren().add(hud);

        this.pauseMenu = new MenuGame(controller, stage, pseudo1, t1, pseudo2, t2);

        this.root = new StackPane(gamePane, pauseMenu);
        StackPane.setAlignment(gamePane, Pos.CENTER);

        this.scene = new Scene(root, WIDTH, HEIGHT);

        initInputs();

        controller.start();
        gamePane.requestFocus();

        setupStage(stage);
    }

    /**
     * Creates the main game pane with background.
     * 
     * @return a Pane with the game background applied
     */
    private Pane createGamePane() {
        Pane pane = new Pane();
        pane.setPrefSize(WIDTH, HEIGHT);
        setBackground(pane);
        return pane;
    }

    /**
     * Creates the HUD layout with health bars and timer.
     * <p>
     * Arranges elements horizontally with the timer centered and
     * health bars on left and right edges.
     * </p>
     * 
     * @return an HBox containing all HUD elements
     */
    private HBox createHUD() {
        HBox hud = new HBox();
        hud.setAlignment(Pos.TOP_CENTER);
        hud.setPadding(new Insets(25, 70, 0, 70));
        hud.setPrefWidth(WIDTH);

        Region left = new Region();
        Region right = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        hud.getChildren().addAll(healthBar1, left, timerDisplay, right, healthBar2);
        return hud;
    }

    /**
     * Sets up keyboard input handling for the game scene.
     * <p>
     * ESC key toggles the pause menu. All other input is delegated to
     * the GameController unless the pause menu is active.
     * </p>
     */
    private void initInputs() {

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                pauseMenu.toggle();
                return;
            }
            if (!pauseMenu.isShowing()) {
                controller.handleKeyPressed(e.getCode());
            }
        });

        scene.setOnKeyReleased(e -> {
            if (!pauseMenu.isShowing()) {
                controller.handleKeyReleased(e.getCode());
            }
        });
    }

    /**
     * Configures the application stage with the game scene.
     * 
     * @param stage the main window to update
     */
    private void setupStage(Stage stage) {
        stage.setScene(scene);
        stage.setTitle("StreetFighter 2D - " + mapInfo.getName());
        stage.setResizable(true);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Applies the map background to the game pane.
     * <p>
     * Loads the background image from assets. If loading fails,
     * falls back to a solid black background.
     * </p>
     * 
     * @param target the Pane to apply the background to
     */
    private void setBackground(Pane target) {
        try {
            var url = getClass().getResource(mapInfo.getBackgroundPath());
            if (url == null) throw new IllegalArgumentException("Background not found!");

            BackgroundImage bg = new BackgroundImage(
                    new Image(url.toExternalForm()),
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(WIDTH, HEIGHT, false, false, false, false)
            );

            target.setBackground(new Background(bg));
        } catch (Exception e) {
            target.setStyle("-fx-background-color: black;");
        }
    }

    /**
     * Gets the game scene for display on the stage.
     * 
     * @return the Scene containing the game view
     */
    public Scene getScene() {
        return scene;
    }

    /**
     * Gets the current map's display name.
     * 
     * @return the map name
     */
    public String getMapName() {
        return mapInfo.getName();
    }
}