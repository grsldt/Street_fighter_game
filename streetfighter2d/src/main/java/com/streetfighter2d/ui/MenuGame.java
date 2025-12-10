package com.streetfighter2d.ui;

import com.streetfighter2d.GameController;
import com.streetfighter2d.character.CharacterTemplate;
import com.streetfighter2d.sound.SoundManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * In-game pause menu displayed when the player presses ESC during a match.
 * <p>
 * The pause menu provides:
 * - Resume: Continue the current match
 * - Restart: Start a new match with the same players and characters
 * - Back to Menu: Return to the main menu
 * - Master Volume slider: Adjust sound output
 * </p>
 * <p>
 * While visible, the game controller is stopped, preventing all updates and
 * input processing until the menu is dismissed.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see GameController
 * @see GameMap
 */
public class MenuGame extends StackPane {

    private final GameController gameController;
    private final Stage stage;
    private boolean isVisible = false;

    private final String pseudo1;
    private final CharacterTemplate template1;
    private final String pseudo2;
    private final CharacterTemplate template2;

    /**
     * Creates an in-game pause menu.
     * <p>
     * Stores references to both the game controller and player information
     * for restart functionality.
     * </p>
     * 
     * @param gameController the active game controller
     * @param stage the main application window
     * @param pseudo1 player 1's username
     * @param template1 player 1's character template
     * @param pseudo2 player 2's username
     * @param template2 player 2's character template
     */
    public MenuGame(GameController gameController, Stage stage,
                    String pseudo1, CharacterTemplate template1,
                    String pseudo2, CharacterTemplate template2) {
        this.gameController = gameController;
        this.stage = stage;
        this.pseudo1 = pseudo1;
        this.template1 = template1;
        this.pseudo2 = pseudo2;
        this.template2 = template2;

        setupMenu();
        this.setVisible(false);
    }

    /**
     * Configures the pause menu UI layout and styling.
     * <p>
     * Creates a semi-transparent dark overlay with title, volume control,
     * and action buttons.
     * </p>
     */
    private void setupMenu() {

        // Dark transparent background
        this.setBackground(new Background(
                new BackgroundFill(Color.rgb(0, 0, 0, 0.80), CornerRadii.EMPTY, Insets.EMPTY)
        ));

        // Title
        Label title = new Label("PAUSE");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Impact", FontWeight.BOLD, 80));

        // Subtitle
        Label subtitle = new Label("JEU EN PAUSE");
        subtitle.setTextFill(Color.rgb(220, 220, 220));
        subtitle.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 20));

        // Volume section
        Label volumeLabel = new Label("MASTER VOLUME");
        volumeLabel.setTextFill(Color.WHITE);
        volumeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        double currentVolume = 50;

        Slider volumeSlider = new Slider(0, 100, currentVolume);
        volumeSlider.setPrefWidth(250);
        volumeSlider.setMaxWidth(250);
        volumeSlider.setMinWidth(250);
        volumeSlider.setShowTickLabels(true);
        volumeSlider.setShowTickMarks(true);
        volumeSlider.setMajorTickUnit(25);

        volumeSlider.setStyle("""
                -fx-control-inner-background: #333;
                -fx-padding: 5;
                -fx-background-radius: 8;
            """);

        Label volumeValue = new Label(String.format("%d%%", (int) currentVolume));
        volumeValue.setTextFill(Color.web("#ffa500"));
        volumeValue.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int volumePercent = newVal.intValue();
            volumeValue.setText(volumePercent + "%");
            SoundManager.setVolume(volumePercent / 100.0);
        });

        VBox volumeBox = new VBox(6, volumeLabel, volumeSlider, volumeValue);
        volumeBox.setAlignment(Pos.CENTER);
        volumeBox.setMaxWidth(300);

        // Action buttons
        Button resumeButton  = createButton("REPRENDRE",   "#ffa500", "#ffcc66", "#000000");
        Button restartButton = createButton("REDÉMARRER",  "#3c3c3c", "#5a5a5a", "#ffffff");
        Button quitButton    = createButton("RETOUR AU MENU", "#f70000", "#ff4c4c", "#ffffff");

        resumeButton.setOnAction(e -> {
            SoundManager.playClick();
            hide();
        });

        restartButton.setOnAction(e -> {
            SoundManager.playClick();
            restartGame();
        });

        quitButton.setOnAction(e -> {
            SoundManager.playClick();
            quitToMenu();
        });

        VBox buttonsBox = new VBox(18, resumeButton, restartButton, quitButton);
        buttonsBox.setAlignment(Pos.CENTER);

        // Main layout
        VBox menu = new VBox(30, title, subtitle, volumeBox, buttonsBox);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(40));

        this.getChildren().add(menu);
        this.setAlignment(Pos.CENTER);
    }

    /**
     * Creates a styled button for the pause menu.
     * <p>
     * Buttons include hover effects, scaling, and dynamic shadow intensity.
     * </p>
     * 
     * @param text the button label
     * @param bgColor the normal background color
     * @param hoverBgColor the hover background color
     * @param textColor the text color
     * @return a styled Button node
     */
    private Button createButton(String text, String bgColor, String hoverBgColor, String textColor) {
        Button button = new Button(text);
        button.setPrefWidth(420);
        button.setCursor(Cursor.HAND);
        button.setFocusTraversable(false);

        String baseStyle = buttonStyle(bgColor, textColor, false);
        String hoverStyle = buttonStyle(hoverBgColor, textColor, true);

        button.setStyle(baseStyle);

        button.setOnMouseEntered(e -> {
            button.setStyle(hoverStyle);
            button.setScaleX(1.05);
            button.setScaleY(1.05);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(baseStyle);
            button.setScaleX(1.0);
            button.setScaleY(1.0);
            button.setOpacity(1.0);
        });

        button.setOnMousePressed(e -> {
            button.setOpacity(0.85);
            button.setTranslateY(2);
        });

        button.setOnMouseReleased(e -> {
            button.setOpacity(1.0);
            button.setTranslateY(0);
        });

        return button;
    }

    /**
     * Generates CSS styling for pause menu buttons.
     * 
     * @param bgColor the background color
     * @param textColor the text color
     * @param strongGlow true for stronger glow (hover state)
     * @return a CSS style string
     */
    private static String buttonStyle(String bgColor, String textColor, boolean strongGlow) {

        String borderOpacity = strongGlow ? "0.9" : "0.4";
        String shadowOpacity = strongGlow ? "0.9" : "0.6";
        String shadowRadius  = strongGlow ? "22" : "14";
        String shadowOffsetY = strongGlow ? "7"  : "4";

        return String.format("""
                -fx-font-size: 24px;
                -fx-background-color: %s;
                -fx-text-fill: %s;
                -fx-font-weight: bold;
                -fx-border-radius: 14;
                -fx-background-radius: 14;
                -fx-padding: 16 34 16 34;
                -fx-border-color: rgba(255, 255, 255, %s);
                -fx-border-width: 2;
                -fx-background-insets: 0;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,%s), %s, 0.0, 0, %s);
                -fx-focus-color: transparent;
                -fx-faint-focus-color: transparent;
            """,
                bgColor,
                textColor,
                borderOpacity,
                shadowOpacity,
                shadowRadius,
                shadowOffsetY
        );
    }

    // ==================== VISIBILITY CONTROL ====================
    
    /**
     * Toggles the pause menu visibility.
     * <p>
     * Shows the menu if hidden, hides it if shown.
     * </p>
     */
    public void toggle() {
        if (isVisible) hide();
        else show();
    }

    /**
     * Shows the pause menu and stops the game.
     */
    public void show() {
        gameController.stop();
        this.setVisible(true);
        isVisible = true;
    }

    /**
     * Hides the pause menu and resumes the game.
     */
    public void hide() {
        gameController.start();
        this.setVisible(false);
        isVisible = false;
    }

    /**
     * Restarts the match with the same players and characters.
     * <p>
     * Creates a new GameMap and displays it on the stage.
     * </p>
     */
    private void restartGame() {
        gameController.stop();
        SoundManager.stopAll();
        SoundManager.playLoop("/assets_fixed/music/found_music2.wav", 0.3);
        GameMap newGame = new GameMap(pseudo1, template1, pseudo2, template2, stage);
        stage.setScene(newGame.getScene());
    }

    /**
     * Returns to the main menu from the current match.
     */
    private void quitToMenu() {
        gameController.stop();
        MainMenu mainMenu = new MainMenu(stage);
        mainMenu.showMenu();
    }

    /**
     * Checks if the pause menu is currently displayed.
     * 
     * @return true if the menu is visible
     */
    public boolean isShowing() {
        return isVisible;
    }
}