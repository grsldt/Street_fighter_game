package com.streetfighter2d.ui;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import com.streetfighter2d.config.KeyBindingsManager;
import com.streetfighter2d.sound.SoundManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Options and key bindings configuration screen.
 * <p>
 * Allows players to:
 * - View all current key bindings for both players
 * - Customize individual key bindings by clicking on a key button and pressing a new key
 * - Adjust the master volume slider
 * - Reset all bindings to default values
 * </p>
 * <p>
 * Key binding changes are automatically saved to KeyBindingsManager and persist
 * across game sessions. The interface prevents duplicate key assignments across
 * different actions.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see KeyBindingsManager
 * @see MainMenu
 */
public class OptionsView {

    private final Stage stage;
    private final KeyBindingsManager keyManager = KeyBindingsManager.getInstance();

    private enum Player {
        PLAYER1, PLAYER2
    }

    private static final String[] MOVEMENT_ACTIONS = {
            "Move Left",
            "Move Right",
            "Jump",
            "Dash",
            "Flip",
            "Taunt"
    };

    private static final String[] COMBAT_ACTIONS = {
            "Punch",
            "Kick",
            "Special1",
            "Special2",
            "Special3",
            "Block"
    };

    private final Map<Player, Map<String, KeyCode>> keyBindings = new EnumMap<>(Player.class);
    private final Map<Player, Map<String, Button>> keyButtons = new EnumMap<>(Player.class);

    private Player waitingPlayer = null;
    private String waitingAction = null;

    private Label infoLabel;

    /**
     * Creates an options view instance.
     * 
     * @param stage the main application window
     */
    public OptionsView(Stage stage) {
        this.stage = stage;
        initBindingsFromManager();
    }

    /**
     * Loads key bindings from the persistent KeyBindingsManager.
     * <p>
     * Called during initialization and after reset to update the UI
     * with the current saved bindings.
     * </p>
     */
    private void initBindingsFromManager() {
        keyBindings.clear();
        keyButtons.clear();

        keyBindings.put(Player.PLAYER1, keyManager.getPlayer1Bindings());
        keyBindings.put(Player.PLAYER2, keyManager.getPlayer2Bindings());

        keyButtons.put(Player.PLAYER1, new HashMap<>());
        keyButtons.put(Player.PLAYER2, new HashMap<>());
    }

    /**
     * Displays the options screen with key binding customization.
     * <p>
     * Sets up a two-column layout showing both players' bindings side-by-side,
     * organized by movement and combat categories. Includes a master volume slider
     * and buttons for reset and back navigation.
     * </p>
     */
    public void show() {
        ImageView background = new ImageView(
                new Image(getClass().getResource("/assets_fixed/Commands.png").toExternalForm())
        );
        background.setFitWidth(1920);
        background.setFitHeight(1080);
        background.setPreserveRatio(false);

        Label title = new Label("COMMANDS & OPTIONS");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Impact", FontWeight.BOLD, 60));
        title.setStyle("""
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.95), 18, 0.0, 0, 6);
        """);

        VBox player1Pane = createPlayerPane(Player.PLAYER1, "PLAYER 1", Pos.CENTER_LEFT);
        VBox player2Pane = createPlayerPane(Player.PLAYER2, "PLAYER 2", Pos.CENTER_RIGHT);

        HBox playersBox = new HBox(40, player1Pane, player2Pane);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.setPadding(new Insets(5, 0, 5, 0));

        ScrollPane scrollPane = new ScrollPane(playersBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPrefHeight(600);

        infoLabel = new Label("Click on a key button then press a new key to rebind it.");
        infoLabel.setTextFill(Color.LIGHTGRAY);
        infoLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 16));
        infoLabel.setStyle("""
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 8, 0.0, 0, 2);
        """);

        Label volumeLabel = new Label("MASTER VOLUME");
        volumeLabel.setTextFill(Color.WHITE);
        volumeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        double savedVolume = keyManager.getVolume() * 100;
        Slider volumeSlider = new Slider(0, 100, savedVolume);
        volumeSlider.setPrefWidth(350);

        Label volumeValue = new Label((int)savedVolume + "%");
        volumeValue.setTextFill(Color.ORANGE);
        volumeValue.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int percent = newVal.intValue();
            volumeValue.setText(percent + "%");
            double volumeDecimal = percent / 100.0;
            SoundManager.setVolume(volumeDecimal);
            keyManager.setVolume(volumeDecimal);
        });

        HBox volumeBox = new HBox(15, volumeLabel, volumeSlider, volumeValue);
        volumeBox.setAlignment(Pos.CENTER);
        volumeBox.setPadding(new Insets(5, 0, 0, 0));

        Button backButton = createMainButton("BACK", 240, "#ffa500", "#ffcc66", "#ffffff");
        backButton.setOnAction(e -> {
            SoundManager.playClick();
            MainMenu menu = new MainMenu(stage);
            menu.showMenu();
        });

        Button resetButton = createMainButton("RESET TO DEFAULT", 260, "#dc3545", "#ff6b7a", "#ffffff");
        resetButton.setOnAction(e -> {
            SoundManager.playClick();
            keyManager.resetToDefaults();
            initBindingsFromManager();
            show();
        });

        HBox buttonsBox = new HBox(20, resetButton, backButton);
        buttonsBox.setAlignment(Pos.CENTER);

        VBox mainLayout = new VBox(20, title, scrollPane, infoLabel, volumeBox, buttonsBox);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(20, 40, 20, 40));

        StackPane root = new StackPane(background, mainLayout);

        Scene scene = new Scene(root, 1920, 1080);

        // Key binding input handler
        scene.setOnKeyPressed(event -> {
            if (waitingPlayer == null || waitingAction == null) {
                return;
            }

            KeyCode newKey = event.getCode();

            if (newKey == KeyCode.ESCAPE) {
                infoLabel.setText("Key binding cancelled.");
                infoLabel.setTextFill(Color.LIGHTGRAY);
                refreshButtonText(waitingPlayer, waitingAction);
                waitingPlayer = null;
                waitingAction = null;
                return;
            }

            if (isKeyAlreadyUsed(newKey, waitingPlayer, waitingAction)) {
                infoLabel.setText("This key is already bound to another action!");
                infoLabel.setTextFill(Color.RED);
                refreshButtonText(waitingPlayer, waitingAction);
            } else {
                keyBindings.get(waitingPlayer).put(waitingAction, newKey);
                
                if (waitingPlayer == Player.PLAYER1) {
                    keyManager.setPlayer1Key(waitingAction, newKey);
                } else {
                    keyManager.setPlayer2Key(waitingAction, newKey);
                }
                
                refreshButtonText(waitingPlayer, waitingAction);
                infoLabel.setText("Key updated: " + waitingAction + " → " + newKey.getName());
                infoLabel.setTextFill(Color.LIMEGREEN);
            }

            waitingPlayer = null;
            waitingAction = null;
        });

        stage.setTitle("StreetFighter2D - Commands & Options");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Creates a pane containing all key bindings for one player.
     * <p>
     * Displays bindings organized by category (movement and combat) with
     * clickable buttons for each action.
     * </p>
     * 
     * @param player the player (PLAYER1 or PLAYER2)
     * @param playerName the display name ("PLAYER 1" or "PLAYER 2")
     * @param alignment the text alignment direction
     * @return a VBox containing the player's full binding configuration
     */
    private VBox createPlayerPane(Player player, String playerName, Pos alignment) {
        Label title = new Label(playerName);
        title.setTextFill(player == Player.PLAYER1 ? Color.ORANGE : Color.CYAN);
        title.setFont(Font.font("Impact", FontWeight.BOLD, 30));
        title.setStyle("""
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 10, 0.0, 0, 3);
        """);

        VBox card = new VBox(12);
        card.setAlignment(alignment);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setMaxWidth(600);
        card.setStyle("""
                -fx-background-color: rgba(15,15,15,0.92);
                -fx-background-radius: 20;
                -fx-border-radius: 20;
                -fx-border-color: rgba(255,255,255,0.25);
                -fx-border-width: 2;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 20, 0.0, 0, 7);
            """);

        card.getChildren().add(title);

        Label movementTitle = new Label("MOVEMENT");
        movementTitle.setTextFill(Color.LIGHTBLUE);
        movementTitle.setFont(Font.font("Impact", FontWeight.BOLD, 22));
        movementTitle.setPadding(new Insets(8, 0, 4, 0));
        card.getChildren().add(movementTitle);

        Map<String, Button> buttonsMap = keyButtons.get(player);

        for (String action : MOVEMENT_ACTIONS) {
            HBox line = createActionLine(player, action, buttonsMap, alignment);
            card.getChildren().add(line);
        }

        Label combatTitle = new Label("COMBAT");
        combatTitle.setTextFill(Color.LIGHTCORAL);
        combatTitle.setFont(Font.font("Impact", FontWeight.BOLD, 22));
        combatTitle.setPadding(new Insets(12, 0, 4, 0));
        card.getChildren().add(combatTitle);

        for (String action : COMBAT_ACTIONS) {
            HBox line = createActionLine(player, action, buttonsMap, alignment);
            card.getChildren().add(line);
        }

        return card;
    }

    /**
     * Creates a single action line with label and key button.
     * 
     * @param player the player owning this binding
     * @param action the action name
     * @param buttonsMap map to store button references
     * @param alignment the layout alignment direction
     * @return an HBox with the action label and key button
     */
    private HBox createActionLine(Player player, String action, Map<String, Button> buttonsMap, Pos alignment) {
        Label actionLabel = new Label(action + " :");
        actionLabel.setTextFill(Color.WHITE);
        actionLabel.setFont(Font.font("Consolas", FontWeight.NORMAL, 18));
        actionLabel.setPrefWidth(130);

        KeyCode code = keyBindings.get(player).get(action);
        Button keyButton = createKeyButton(player, action, code != null ? code.getName() : "UNBOUND");

        buttonsMap.put(action, keyButton);

        HBox line;
        if (player == Player.PLAYER1) {
            line = new HBox(12, actionLabel, keyButton);
            line.setAlignment(Pos.CENTER_LEFT);
        } else {
            line = new HBox(12, keyButton, actionLabel);
            line.setAlignment(Pos.CENTER_RIGHT);
        }

        return line;
    }

    /**
     * Creates a clickable button for a single key binding.
     * <p>
     * When clicked, activates binding mode where the next key press
     * is registered as the new binding for this action.
     * </p>
     * 
     * @param player the player owning this binding
     * @param action the action name
     * @param text the current key name to display
     * @return a styled Button node
     */
    private Button createKeyButton(Player player, String action, String text) {
        Button keyButton = new Button(text);
        keyButton.setPrefWidth(180);
        keyButton.setCursor(Cursor.HAND);
        keyButton.setFocusTraversable(false);

        String baseStyle = keyButtonStyle("#3c3c3c", "#ffffff", false);
        String hoverStyle = keyButtonStyle("#5a5a5a", "#ffffff", true);

        keyButton.setStyle(baseStyle);

        keyButton.setOnAction(e -> {
            SoundManager.playClick();
            waitingPlayer = player;
            waitingAction = action;
            infoLabel.setText("Press a new key for " + playerName(player) + " - " + action);
            infoLabel.setTextFill(Color.LIGHTGRAY);
            keyButton.setText("Press a key...");
        });

        keyButton.setOnMouseEntered(e -> {
            keyButton.setStyle(hoverStyle);
            keyButton.setScaleX(1.05);
            keyButton.setScaleY(1.05);
        });

        keyButton.setOnMouseExited(e -> {
            keyButton.setStyle(baseStyle);
            keyButton.setScaleX(1.0);
            keyButton.setScaleY(1.0);
            refreshButtonText(player, action);
        });

        keyButton.setOnMousePressed(e -> {
            keyButton.setOpacity(0.85);
            keyButton.setTranslateY(2);
        });

        keyButton.setOnMouseReleased(e -> {
            keyButton.setOpacity(1.0);
            keyButton.setTranslateY(0);
        });

        return keyButton;
    }

    /**
     * Gets the display name for a player.
     * 
     * @param p the player enum value
     * @return "PLAYER 1" or "PLAYER 2"
     */
    private String playerName(Player p) {
        return p == Player.PLAYER1 ? "PLAYER 1" : "PLAYER 2";
    }

    /**
     * Checks if a key code is already assigned to another action.
     * <p>
     * Prevents duplicate key bindings across all actions and players.
     * </p>
     * 
     * @param key the key code to check
     * @param currentPlayer the player making the binding
     * @param currentAction the action being bound
     * @return true if the key is already bound to a different action
     */
    private boolean isKeyAlreadyUsed(KeyCode key, Player currentPlayer, String currentAction) {
        for (var entry : keyBindings.entrySet()) {
            Player p = entry.getKey();
            for (var actEntry : entry.getValue().entrySet()) {
                String action = actEntry.getKey();
                KeyCode k = actEntry.getValue();
                if (k == null) continue;

                if (p == currentPlayer && action.equals(currentAction)) {
                    continue;
                }

                if (k == key) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Updates a key button's text to reflect the current binding.
     * <p>
     * Does not update if the button is currently in binding mode
     * (waiting for a key press).
     * </p>
     * 
     * @param player the player who owns this binding
     * @param action the action name
     */
    private void refreshButtonText(Player player, String action) {
        Button btn = keyButtons.get(player).get(action);
        if (btn == null) return;
        KeyCode code = keyBindings.get(player).get(action);
        if (waitingPlayer == player && waitingAction == action) {
            return;
        }
        btn.setText(code != null ? code.getName() : "UNBOUND");
    }

    /**
     * Creates a main menu button with styling.
     * 
     * @param text the button label
     * @param width the button width
     * @param bgColor the background color
     * @param hoverBgColor the hover background color
     * @param textColor the text color
     * @return a styled Button node
     */
    private Button createMainButton(String text, double width,
                                    String bgColor, String hoverBgColor, String textColor) {
        Button button = new Button(text);
        button.setPrefWidth(width);
        button.setCursor(Cursor.HAND);
        button.setFocusTraversable(false);

        String baseStyle = mainButtonStyle(bgColor, textColor, false);
        String hoverStyle = mainButtonStyle(hoverBgColor, textColor, true);

        button.setStyle(baseStyle);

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
     * Generates CSS styling for key binding buttons.
     * 
     * @param bgColor the background color
     * @param textColor the text color
     * @param strong true for stronger styling (hover state)
     * @return a CSS style string
     */
    private static String keyButtonStyle(String bgColor, String textColor, boolean strong) {
        String borderOpacity = strong ? "0.85" : "0.45";
        String shadowOpacity = strong ? "0.9" : "0.6";
        String shadowRadius = strong ? "20" : "12";
        String shadowOffsetY = strong ? "6" : "4";

        return String.format("""
                -fx-font-size: 16px;
                -fx-background-color: %s;
                -fx-text-fill: %s;
                -fx-font-weight: bold;
                -fx-border-radius: 10;
                -fx-background-radius: 10;
                -fx-padding: 8 18 8 18;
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

    /**
     * Generates CSS styling for main menu buttons.
     * 
     * @param bgColor the background color
     * @param textColor the text color
     * @param strongGlow true for stronger glow (hover state)
     * @return a CSS style string
     */
    private static String mainButtonStyle(String bgColor, String textColor, boolean strongGlow) {
        String borderOpacity = strongGlow ? "0.9" : "0.4";
        String shadowOpacity = strongGlow ? "0.9" : "0.6";
        String shadowRadius = strongGlow ? "22" : "14";
        String shadowOffsetY = strongGlow ? "7" : "4";

        return String.format("""
                -fx-font-size: 20px;
                -fx-background-color: %s;
                -fx-text-fill: %s;
                -fx-font-weight: bold;
                -fx-border-radius: 14;
                -fx-background-radius: 14;
                -fx-padding: 10 26 10 26;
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