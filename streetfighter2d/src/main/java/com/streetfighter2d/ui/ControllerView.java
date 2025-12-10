package com.streetfighter2d.ui;

import com.streetfighter2d.config.KeyBindingsManager;
import com.streetfighter2d.sound.SoundManager;

import javafx.geometry.Pos;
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

/**
 * Displays the control scheme and key bindings for both players.
 * <p>
 * This read-only view shows all keyboard bindings fetched dynamically from
 * the KeyBindingsManager. It displays movement and combat controls for each
 * player in an organized layout with decorative styling.
 * </p>
 * <p>
 * The controls displayed include:
 * - Movement: left, right, jump, dash, flip direction
 * - Combat: punch, kick, specials 1-3, block, taunt
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see KeyBindingsManager
 * @see OptionsView
 */
public class ControllerView {

    private final Stage stage;
    private final Button commandsButton;
    private final KeyBindingsManager keyManager = KeyBindingsManager.getInstance();

    /**
     * Creates a controller view component.
     * <p>
     * Initializes a button that displays the commands menu when clicked.
     * The button is ready to be added to other UI layouts.
     * </p>
     * 
     * @param stage the main application window
     */
    public ControllerView(Stage stage) {
        this.stage = stage;

        this.commandsButton = new Button("COMMANDS");
        this.commandsButton.setPrefWidth(200);
        this.commandsButton.setStyle(buttonStyle("rgba(60,60,60,0.8)", "white"));

        this.commandsButton.setOnAction(e -> {
            SoundManager.playClick();
            showCommandsMenu();
        });
    }

    /**
     * Gets the commands button for embedding in other UI layouts.
     * 
     * @return the Button node
     */
    public Button getButton() {
        return commandsButton;
    }

    /**
     * Displays the full commands menu screen.
     * <p>
     * Shows a two-column layout with player 1 and player 2 controls side-by-side.
     * Controls are fetched from KeyBindingsManager to reflect the player's
     * current key configuration.
     * </p>
     */
    void showCommandsMenu() {
        ImageView background = new ImageView(
                new Image(getClass().getResource("/assets_fixed/Commands.png").toExternalForm())
        );
        background.setFitWidth(1920);
        background.setFitHeight(1080);
        background.setPreserveRatio(false);

        Text title = new Text("COMMANDS");
        title.setFill(Color.WHITE);
        title.setFont(Font.font("Impact", FontWeight.BOLD, 72));

        VBox box1 = createPlayerControlsBox(
                "PLAYER 1",
                buildPlayer1Controls()
        );

        VBox box2 = createPlayerControlsBox(
                "PLAYER 2",
                buildPlayer2Controls()
        );

        HBox commandsLayout = new HBox(80, box1, box2);
        commandsLayout.setAlignment(Pos.CENTER);

        Button backButton = new Button("BACK");
        backButton.setPrefWidth(200);
        backButton.setStyle(buttonStyle("rgba(255,165,0,0.9)", "white"));

        backButton.setOnAction(e -> {
            SoundManager.playClick();
            MainMenu menu = new MainMenu(stage);
            menu.showMenu();
        });

        VBox mainLayout = new VBox(40, title, commandsLayout, backButton);
        mainLayout.setAlignment(Pos.CENTER);

        StackPane root = new StackPane(background, mainLayout);
        Scene scene = new Scene(root, 1920, 1080);
        stage.setTitle("StreetFighter2D - Commands");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Builds the controls text for Player 1.
     * <p>
     * Dynamically retrieves key bindings from KeyBindingsManager for
     * movement keys and hardcodes attack keys that cannot be rebinded.
     * </p>
     * 
     * @return formatted string with all player 1 controls
     */
    private String buildPlayer1Controls() {
        return String.format("""
                MOVEMENT
                Move Left  : %s
                Move Right : %s
                Jump       : %s
                Dash       : %s
                Flip       : %s
                
                COMBAT
                Punch      : A
                Kick       : E
                Special1   : X
                Special2   : C
                Special3   : V
                Block      : W
                Taunt      : F
                """,
                keyManager.getPlayer1Key("Move Left").getName(),
                keyManager.getPlayer1Key("Move Right").getName(),
                keyManager.getPlayer1Key("Jump").getName(),
                keyManager.getPlayer1Key("Dash").getName(),
                keyManager.getPlayer1Key("Flip").getName()
        );
    }

    /**
     * Builds the controls text for Player 2.
     * <p>
     * Dynamically retrieves key bindings from KeyBindingsManager for
     * movement keys and shows numpad bindings for attack actions.
     * </p>
     * 
     * @return formatted string with all player 2 controls
     */
    private String buildPlayer2Controls() {
        return String.format("""
                MOVEMENT
                Move Left  : %s
                Move Right : %s
                Jump       : %s
                Dash       : %s
                Flip       : %s
                
                COMBAT
                Punch      : 1
                Kick       : 3
                Special1   : 5
                Special2   : 8
                Special3   : 0
                Block      : 2
                Taunt      : 9
                """,
                keyManager.getPlayer2Key("Move Left").getName(),
                keyManager.getPlayer2Key("Move Right").getName(),
                keyManager.getPlayer2Key("Jump").getName(),
                keyManager.getPlayer2Key("Dash").getName(),
                keyManager.getPlayer2Key("Flip").getName()
        );
    }

    /**
     * Creates a styled box containing a player's control scheme.
     * 
     * @param playerName the player label (e.g., "PLAYER 1")
     * @param controls the formatted controls text
     * @return a VBox containing the styled controls display
     */
    private VBox createPlayerControlsBox(String playerName, String controls) {
        Text playerTitle = new Text(playerName);
        playerTitle.setFill(Color.ORANGE);
        playerTitle.setFont(Font.font("Impact", FontWeight.BOLD, 36));

        Text playerControls = new Text(controls);
        playerControls.setFill(Color.WHITE);
        playerControls.setFont(Font.font("Consolas", FontWeight.NORMAL, 20));

        VBox box = new VBox(10, playerTitle, playerControls);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /**
     * Generates CSS styling for a button.
     * 
     * @param bgColor the background color (CSS format)
     * @param textColor the text color
     * @return a CSS style string
     */
    private static String buttonStyle(String bgColor, String textColor) {
        return String.format("""
                -fx-font-size: 20px;
                -fx-background-color: %s;
                -fx-text-fill: %s;
                -fx-font-weight: bold;
                -fx-border-radius: 10;
                -fx-background-radius: 10;
                -fx-padding: 15 30 15 30;
            """, bgColor, textColor);
    }
}