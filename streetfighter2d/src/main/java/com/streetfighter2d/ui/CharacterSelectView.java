package com.streetfighter2d.ui;

import java.util.List;

import com.streetfighter2d.character.CharacterLibrary;
import com.streetfighter2d.character.CharacterTemplate;
import com.streetfighter2d.sound.SoundManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Character selection screen for both players before combat starts.
 * <p>
 * This view allows each player to:
 * - Browse available characters using left/right navigation arrows
 * - View character portraits and names
 * - Enter their pseudo/username for the match
 * - Start the game once both pseudos are set
 * </p>
 * <p>
 * The screen displays two player boxes side-by-side, each with a character
 * portrait, navigation controls, and a pseudo input field. A start button at
 * the bottom initiates the match once all required fields are filled.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see CharacterTemplate
 * @see CharacterLibrary
 * @see GameMap
 */
public class CharacterSelectView {

    private static final double PORTRAIT_SIZE = 320;
    private static final double ARROW_SIZE = 70;

    private final Stage stage;
    private final List<CharacterTemplate> characters;

    private int indexP1 = 0;
    private int indexP2 = 0;

    private TextField pseudoField1;
    private TextField pseudoField2;

    /**
     * Creates a character selection view.
     * 
     * @param stage the main application window
     */
    public CharacterSelectView(Stage stage) {
        this.stage = stage;
        this.characters = CharacterLibrary.CHARACTERS;
    }

    /**
     * Displays the character selection screen.
     * <p>
     * This method constructs and shows the complete UI with:
     * - Background image
     * - Title text
     * - Two player selection boxes with navigation
     * - Pseudo input fields
     * - Start game button
     * - Back to menu button
     * </p>
     */
    public void show() {
        ImageView background = createBackground();

        Text title = createTitle();

        VBox player1Box = createPlayerBox(true);
        VBox player2Box = createPlayerBox(false);

        HBox playersBox = new HBox(160, player1Box, player2Box);
        playersBox.setAlignment(Pos.CENTER);

        // Start button
        Button startButton = createMenuButton(
                "COMMENCER LE COMBAT !",
                380,
                "#ffa500",
                "#ffcc66",
                "#000000"
        );
        startButton.setOnAction(e -> {
            SoundManager.playFight();
            startGame();
        });

        attachPseudoListeners(startButton);

        VBox centerLayout = new VBox(60, title, playersBox, startButton);
        centerLayout.setAlignment(Pos.CENTER);

        // Back button
        Button backButton = createMenuButton(
                "RETOUR",
                180,
                "red",
                "#5a5a5a",
                "#ffffff"
        );
        backButton.setOnAction(e -> {
            SoundManager.playClick();
            MainMenu mainMenu = new MainMenu(stage);
            mainMenu.showMenu();
        });

        StackPane root = new StackPane(background, centerLayout, backButton);
        StackPane.setAlignment(centerLayout, Pos.CENTER);
        StackPane.setAlignment(backButton, Pos.TOP_LEFT);
        StackPane.setMargin(backButton, new Insets(30, 0, 0, 30));

        Scene scene = new Scene(root, 1920, 1080);

        stage.setScene(scene);
        stage.setTitle("Sélection des personnages");
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Creates and configures the background image for the selection screen.
     * 
     * @return an ImageView containing the background
     */
    private ImageView createBackground() {
        ImageView background = new ImageView(
                new Image(getClass().getResource("/assets_fixed/Select_Player_Background.png").toExternalForm())
        );
        background.setFitWidth(1920);
        background.setFitHeight(1080);
        background.setPreserveRatio(false);
        return background;
    }

    /**
     * Creates the title text with styling and drop shadow effect.
     * 
     * @return a Text node with the selection title
     */
    private Text createTitle() {
        Text title = new Text("SÉLECTION DES COMBATTANTS");
        title.setFont(Font.font("Impact", FontWeight.BOLD, 70));
        title.setFill(Color.WHITE);
        title.setStyle("""
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.95), 18, 0.0, 0, 6);
        """);
        return title;
    }

    /**
     * Creates a player selection card containing character portrait,
     * name, navigation arrows, and pseudo input field.
     * 
     * @param isPlayer1 true for player 1, false for player 2
     * @return a VBox containing the complete player card UI
     */
    private VBox createPlayerBox(boolean isPlayer1) {
        int index = isPlayer1 ? indexP1 : indexP2;

        ImageView portrait = new ImageView(characters.get(index).getPortrait());
        portrait.setFitHeight(PORTRAIT_SIZE);
        portrait.setFitWidth(PORTRAIT_SIZE);

        Text name = new Text(characters.get(index).getDisplayName());
        name.setFont(Font.font("Impact", FontWeight.BOLD, 30));
        name.setFill(Color.BEIGE);

        TextField pseudoField = new TextField();
        pseudoField.setPromptText("Pseudo du " + (isPlayer1 ? "Joueur 1" : "Joueur 2"));
        pseudoField.setMaxWidth(220);
        pseudoField.setDisable(false);

        if (isPlayer1) {
            pseudoField1 = pseudoField;
        } else {
            pseudoField2 = pseudoField;
        }

        HBox navigation = createNavigation(isPlayer1, portrait, name);

        VBox playerCard = new VBox(25, name, portrait, navigation, pseudoField);
        playerCard.setAlignment(Pos.CENTER);
        playerCard.setPadding(new Insets(25));
        playerCard.setStyle("""
                -fx-background-color: rgba(0, 0, 0, 0.55);
                -fx-background-radius: 20;
                -fx-border-radius: 20;
                -fx-border-color: rgba(255, 255, 255, 0.35);
                -fx-border-width: 2;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.75), 18, 0.0, 0, 6);
            """);

        return playerCard;
    }

    /**
     * Creates navigation controls (left/right arrows) for character selection.
     * 
     * @param isPlayer1 true for player 1, false for player 2
     * @param portrait the ImageView to update when character changes
     * @param name the Text node to update with character name
     * @return an HBox containing navigation arrows
     */
    private HBox createNavigation(boolean isPlayer1, ImageView portrait, Text name) {
        StackPane leftArrow = createArrow(true);
        StackPane rightArrow = createArrow(false);

        leftArrow.setOnMouseClicked(e -> {
            SoundManager.playClick();
            updateCharacterSelection(isPlayer1, -1, portrait, name);
        });
        rightArrow.setOnMouseClicked(e -> {
            SoundManager.playClick();
            updateCharacterSelection(isPlayer1, 1, portrait, name);
        });

        HBox navigation = new HBox(35, leftArrow, rightArrow);
        navigation.setAlignment(Pos.CENTER);

        return navigation;
    }

    /**
     * Creates a styled arrow button for character navigation.
     * <p>
     * The arrow is displayed in a circular container with hover and
     * press effects for visual feedback.
     * </p>
     * 
     * @param left true to create a left-pointing arrow, false for right-pointing
     * @return a StackPane containing the styled arrow button
     */
    private StackPane createArrow(boolean left) {
        StackPane circle = new StackPane();
        circle.setPrefSize(ARROW_SIZE, ARROW_SIZE);
        circle.setCursor(Cursor.HAND);

        String baseStyle = """
            -fx-background-color: linear-gradient(to bottom, #2c3e50, #000000);
            -fx-background-radius: 999;
            -fx-border-radius: 999;
            -fx-border-color: rgba(255,255,255,0.55);
            -fx-border-width: 2;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 16, 0.0, 0, 5);
        """;

        String hoverStyle = """
            -fx-background-color: linear-gradient(to bottom, #3498db, #1b4f72);
            -fx-background-radius: 999;
            -fx-border-radius: 999;
            -fx-border-color: rgba(255,255,255,0.95);
            -fx-border-width: 2;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.95), 22, 0.0, 0, 7);
        """;

        circle.setStyle(baseStyle);

        Polygon arrow = new Polygon();
        if (left) {
            arrow.getPoints().addAll(45.0, 20.0, 25.0, 35.0, 45.0, 50.0);
        } else {
            arrow.getPoints().addAll(25.0, 20.0, 45.0, 35.0, 25.0, 50.0);
        }
        arrow.setFill(Color.WHITE);

        circle.getChildren().add(arrow);
        circle.setAlignment(Pos.CENTER);

        circle.setOnMouseEntered(e -> {
            circle.setStyle(hoverStyle);
            circle.setScaleX(1.12);
            circle.setScaleY(1.12);
        });

        circle.setOnMouseExited(e -> {
            circle.setStyle(baseStyle);
            circle.setScaleX(1.0);
            circle.setScaleY(1.0);
            circle.setOpacity(1.0);
        });

        circle.setOnMousePressed(e -> {
            circle.setOpacity(0.8);
            circle.setTranslateY(2);
        });

        circle.setOnMouseReleased(e -> {
            circle.setOpacity(1.0);
            circle.setTranslateY(0);
        });

        return circle;
    }

    /**
     * Creates a styled menu button with customizable colors.
     * <p>
     * The button includes hover effects, scaling, and glow shadows.
     * </p>
     * 
     * @param text the button label text
     * @param width the button width in pixels
     * @param bgColor the background color (CSS format)
     * @param hoverBgColor the hover background color
     * @param textColor the text color
     * @return a styled Button node
     */
    private Button createMenuButton(String text, double width,
            String bgColor, String hoverBgColor, String textColor) {

        Button button = new Button(text);
        button.setPrefWidth(width);
        button.setCursor(Cursor.HAND);

        String baseStyle = buttonStyle(bgColor, textColor, false);
        String hoverStyle = buttonStyle(hoverBgColor, textColor, true);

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
     * Generates CSS styling for a button based on colors and state.
     * 
     * @param bgColor the background color (CSS format)
     * @param textColor the text color
     * @param strongGlow true for stronger glow effect (hover state)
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
                -fx-padding: 14 28 14 28;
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
     * Updates the character selection for a player by cycling through available characters.
     * 
     * @param isPlayer1 true for player 1, false for player 2
     * @param direction -1 to select previous character, 1 for next character
     * @param portrait the ImageView to update with new character portrait
     * @param name the Text node to update with character name
     */
    private void updateCharacterSelection(boolean isPlayer1, int direction, ImageView portrait, Text name) {
        if (isPlayer1) {
            indexP1 = (indexP1 + direction + characters.size()) % characters.size();
            portrait.setImage(characters.get(indexP1).getPortrait());
            name.setText(characters.get(indexP1).getDisplayName());
        } else {
            indexP2 = (indexP2 + direction + characters.size()) % characters.size();
            portrait.setImage(characters.get(indexP2).getPortrait());
            name.setText(characters.get(indexP2).getDisplayName());
        }
    }

    /**
     * Attaches validation listeners to the pseudo input fields.
     * <p>
     * The start button is enabled only when both players have entered
     * non-empty pseudos.
     * </p>
     * 
     * @param startButton the start game button to enable/disable
     */
    private void attachPseudoListeners(Button startButton) {
        Runnable updateState = () -> {
            boolean p1Ok = pseudoField1 != null && !pseudoField1.getText().isBlank();
            boolean p2Ok = pseudoField2 != null && !pseudoField2.getText().isBlank();
            startButton.setDisable(!(p1Ok && p2Ok));
        };

        if (pseudoField1 != null) {
            pseudoField1.textProperty().addListener((obs, oldVal, newVal) -> updateState.run());
        }
        if (pseudoField2 != null) {
            pseudoField2.textProperty().addListener((obs, oldVal, newVal) -> updateState.run());
        }

        updateState.run();
    }

    /**
     * Initializes the game by creating players and transitioning to the game map.
     * <p>
     * This method extracts pseudos and selected characters, stores them in GameSession,
     * creates a new GameMap instance, and displays it on the stage.
     * </p>
     */
    private void startGame() {
        String pseudo1 = pseudoField1.getText().trim();
        String pseudo2 = pseudoField2.getText().trim();

        CharacterTemplate template1 = characters.get(indexP1);
        CharacterTemplate template2 = characters.get(indexP2);

        GameSession.setPlayers(pseudo1, pseudo2);

        GameMap map = new GameMap(pseudo1, template1, pseudo2, template2, stage);
        stage.setScene(map.getScene());
        stage.setFullScreen(false);
        stage.show();
    }
}