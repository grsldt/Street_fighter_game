package com.streetfighter2d;

import com.streetfighter2d.ui.MenuGame;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Manages the end-of-match sequence and result display.
 * <p>
 * Timeline:
 * - T+0s: Win/death animations play on characters
 * - T+3s: Result panel fades in with winner announcement
 * - T+5s (implicit): Menu becomes available
 * </p>
 * <p>
 * Handles three match outcomes:
 * - PLAYER1_WIN: Player 1 defeats Player 2
 * - PLAYER2_WIN: Player 2 defeats Player 1
 * - DRAW: Both players have equal HP at timeout
 * </p>
 * <p>
 * The result display is animated with fade-in and scale-up effects for
 * visual polish and dramatic emphasis.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see GameController
 */
public class GameEndEvent {

    /**
     * Enumeration of possible match outcomes.
     */
    public enum ResultType {
        /** Player 1 wins */
        PLAYER1_WIN,
        /** Player 2 wins */
        PLAYER2_WIN,
        /** Both players tie */
        DRAW
    }

    private final ResultType resultType;
    private final Player player1;
    private final Player player2;
    private final Pane gamePane;
    private final double gameWidth;
    private final MenuGame menuGame;
    private final GameController gameController;

    /**
     * Creates a game end event with the specified result.
     * 
     * @param resultType the match outcome type
     * @param player1 the first player
     * @param player2 the second player
     * @param gamePane the game rendering pane
     * @param gameWidth the viewport width (used for centering)
     * @param menuGame the pause menu instance (for reference)
     * @param gameController the game controller
     */
    public GameEndEvent(ResultType resultType,
                       Player player1,
                       Player player2,
                       Pane gamePane,
                       double gameWidth,
                       MenuGame menuGame,
                       GameController gameController) {

        this.resultType = resultType;
        this.player1 = player1;
        this.player2 = player2;
        this.gamePane = gamePane;
        this.gameWidth = gameWidth;
        this.menuGame = menuGame;
        this.gameController = gameController;

        System.out.println("[GameEndEvent] Created with result: " + resultType);
    }

    /**
     * Executes the complete end-game sequence.
     * <p>
     * Schedules the result panel display after a 3-second delay to allow
     * character animations to complete. Runs on the JavaFX application thread.
     * </p>
     */
    public void execute() {
        Platform.runLater(() -> {
            System.out.println("[GameEndEvent] ========== SEQUENCE START ==========");
            System.out.println("[GameEndEvent] T+0s: Animations triggered");

            // Wait 3 seconds for character animations to play
            PauseTransition wait = new PauseTransition(Duration.seconds(3));
            wait.setOnFinished(e -> {
                System.out.println("[GameEndEvent] T+3s: Displaying result");
                displayResultPanel();
            });
            wait.play();
        });
    }

    /**
     * Displays the match result panel with animations.
     * <p>
     * Creates a centered panel with:
     * - Victory/draw title
     * - Decorative line separator
     * - Player names and outcome
     * 
     * Animates the panel with fade-in and scale-up effects.
     * </p>
     */
    private void displayResultPanel() {

        // Full-screen overlay
        StackPane fullScreenContainer = new StackPane();
        fullScreenContainer.setPrefSize(gamePane.getWidth(), gamePane.getHeight());
        fullScreenContainer.setStyle("-fx-background-color: rgba(0, 0, 0, 0.2);");
        fullScreenContainer.setAlignment(Pos.CENTER);

        // Result panel
        StackPane resultPanel = new StackPane();
        resultPanel.setMaxSize(700, 280);

        VBox content = new VBox(25);
        content.setAlignment(Pos.CENTER);
        content.setPrefWidth(600);

        // Title
        Label titleLabel = new Label(getTitleText());
        titleLabel.setStyle("""
            -fx-font-size: 30px;
            -fx-font-weight: bold;
            -fx-text-fill: linear-gradient(to bottom, #FFD700, #FF8C00);
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 20, 0.7, 0, 8);
            -fx-padding: 10 0 0 0;
        """);

        // Decorative line
        Label decorLine = new Label("━━━━━━━━━━━━━━━━━━━━━━");
        decorLine.setStyle("""
            -fx-font-size: 20px;
            -fx-text-fill: #FFD700;
            -fx-opacity: 0.7;
        """);

        // Subtitle with player names
        Label subtitleLabel = new Label(getSubtitleText());
        subtitleLabel.setStyle("""
            -fx-font-size: 20px;
            -fx-font-weight: bold;
            -fx-text-fill: white;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 15, 0.7, 0, 5);
        """);

        content.getChildren().addAll(titleLabel, decorLine, subtitleLabel);

        StackPane framedContent = new StackPane(content);
        framedContent.setStyle("""
            -fx-background-color: rgba(20, 20, 20, 0.75);
            -fx-background-radius: 30px;
            -fx-border-color: rgba(255, 215, 0, 0.6);
            -fx-border-width: 3px;
            -fx-border-radius: 30px;
            -fx-padding: 70px 120px;
            -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 35, 0.5, 0, 10);
        """);

        resultPanel.getChildren().add(framedContent);
        fullScreenContainer.getChildren().add(resultPanel);

        gamePane.getChildren().add(fullScreenContainer);

        // Setup animations
        fullScreenContainer.setOpacity(0);
        resultPanel.setScaleX(0.5);
        resultPanel.setScaleY(0.5);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), fullScreenContainer);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        ScaleTransition scaleUp = new ScaleTransition(Duration.seconds(0.6), resultPanel);
        scaleUp.setFromX(0.5);
        scaleUp.setFromY(0.5);
        scaleUp.setToX(1.0);
        scaleUp.setToY(1.0);
        scaleUp.setInterpolator(javafx.animation.Interpolator.EASE_OUT);

        SequentialTransition animation = new SequentialTransition(fadeIn, scaleUp);
        animation.play();

        System.out.println("[GameEndEvent] Panel displayed: " + getTitleText());
    }

    /**
     * Generates the title text based on the match result.
     * 
     * @return the trophy-decorated result title
     */
    private String getTitleText() {
        return switch (resultType) {
            case PLAYER1_WIN -> "🏆 PLAYER 1 WINS! 🏆";
            case PLAYER2_WIN -> "🏆 PLAYER 2 WINS! 🏆";
            case DRAW -> "⚔️ IT'S A TIE! ⚔️";
        };
    }

    /**
     * Generates the subtitle with player names based on the result.
     * 
     * @return text showing who won or the matchup for a draw
     */
    private String getSubtitleText() {
        return switch (resultType) {
            case PLAYER1_WIN -> player1.getPlayerName() + " defeats " + player2.getPlayerName();
            case PLAYER2_WIN -> player2.getPlayerName() + " defeats " + player1.getPlayerName();
            case DRAW -> player1.getPlayerName() + " VS " + player2.getPlayerName();
        };
    }

    /**
     * Gets the match result type.
     * 
     * @return the ResultType enum value
     */
    public ResultType getResultType() {
        return resultType;
    }
}