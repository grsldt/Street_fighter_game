package com.streetfighter2d.ui;

import com.streetfighter2d.sound.SoundManager;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Main menu screen displayed at application startup.
 * <p>
 * The main menu provides access to:
 * - Play: Start character selection and begin a match
 * - Options: Configure settings and key bindings
 * - Quit: Close the application
 * </p>
 * <p>
 * Features a blinking title animation and styled buttons with hover effects.
 * Background music plays continuously while the menu is displayed.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see CharacterSelectView
 * @see OptionsView
 */
public class MainMenu {

    private final Stage stage;
    private final OptionsView optionsView;

    /**
     * Creates a main menu instance.
     * 
     * @param stage the primary application window
     */
    public MainMenu(Stage stage) {
        this.stage = stage;
        this.optionsView = new OptionsView(stage);
    }

    /**
     * Displays the main menu screen.
     * <p>
     * Sets up the background, title with blinking animation, and three menu buttons.
     * Starts background music loop and configures button actions.
     * </p>
     */
    public void showMenu() {

        SoundManager.stopAll();
        SoundManager.playLoop("/assets_fixed/music/found_music2.wav", 0.3);

        // Background
        ImageView background = new ImageView(
                new Image(getClass().getResource("/assets_fixed/Background.png").toExternalForm())
        );
        background.setFitWidth(1920);
        background.setFitHeight(1080);
        background.setPreserveRatio(false);

        // Title
        Text title = new Text("StreetFighter 2D");
        title.setFill(Color.WHITE);
        title.setFont(Font.font("Impact", FontWeight.BOLD, 100));

        HBox titleBox = new HBox(title);
        titleBox.setAlignment(Pos.CENTER);

        // Blinking animation on title
        Timeline blink = new Timeline(
                new KeyFrame(Duration.seconds(0.7), e -> title.setVisible(false)),
                new KeyFrame(Duration.seconds(1.4), e -> title.setVisible(true))
        );
        blink.setCycleCount(Timeline.INDEFINITE);
        blink.play();

        // Styled buttons
        Button playButton = createButton(
                "JOUER",
                300,
                "#00ff80ff",
                "#00ff80ff",
                "black"
        );

        Button optionsButton = createButton(
                "OPTIONS",
                300,
                "#3c3c3c",
                "#5a5a5a",
                "white"
        );

        Button quitButton = createButton(
                "QUITTER",
                300,
                "#f70000",
                "#ff4c4c",
                "white"
        );

        // Button actions
        playButton.setOnAction(e -> {
            SoundManager.playClick();
            CharacterSelectView selectView = new CharacterSelectView(stage);
            selectView.show();
        });

        optionsButton.setOnAction(e -> {
            SoundManager.playClick();
            optionsView.show();
        });

        quitButton.setOnAction(e -> {
            SoundManager.playClick();
            SoundManager.stopAll();
            stage.close();
        });

        VBox menuLayout = new VBox(40, titleBox, playButton, optionsButton, quitButton);
        menuLayout.setAlignment(Pos.CENTER);

        StackPane root = new StackPane(background, menuLayout);
        StackPane.setAlignment(menuLayout, Pos.CENTER);

        Scene scene = new Scene(root, 1920, 1080);

        stage.setTitle("StreetFighter 2D - Menu Principal");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Creates a styled menu button with hover and click effects.
     * <p>
     * Button features:
     * - Scale animation on hover (1.07x)
     * - Color transition between normal and hover states
     * - Press effect with slight translation and opacity change
     * - Drop shadow with dynamic intensity
     * </p>
     * 
     * @param text the button label
     * @param width the button width in pixels
     * @param bgColor the normal background color
     * @param hoverBgColor the hover background color
     * @param textColor the text color
     * @return a styled Button node
     */
    private Button createButton(String text, double width,
                                String bgColor, String hoverBgColor, String textColor) {
        Button button = new Button(text);
        button.setPrefWidth(width);
        button.setCursor(Cursor.HAND);
        button.setFocusTraversable(false);

        String baseStyle = buttonStyle(bgColor, textColor, false);
        String hoverStyle = buttonStyle(hoverBgColor, textColor, true);

        button.setStyle(baseStyle);

        // Hover + scale
        button.setOnMouseEntered(e -> {
            button.setStyle(hoverStyle);
            button.setScaleX(1.07);
            button.setScaleY(1.07);
        });

        button.setOnMouseExited(e -> {
            button.setStyle(baseStyle);
            button.setScaleX(1.0);
            button.setScaleY(1.0);
            button.setOpacity(1.0);
        });

        // Press effect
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
     * Generates CSS styling for a button.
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
                -fx-font-size: 26px;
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
}