package com.streetfighter2d.ui;

import com.streetfighter2d.utils.AssetLoader;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * Health and energy bar display for a character.
 * <p>
 * Shows:
 * - Player name with icon
 * - Health bar with gradient coloring (red to orange to yellow)
 * - Energy bar with gradient coloring (purple to cyan)
 * - Current/maximum values for both health and energy
 * - Red blinking border when energy falls below critical threshold (1500)
 * </p>
 * <p>
 * The health bar updates in real-time during combat. The energy bar triggers
 * a blinking red alert border when energy is critically low, warning the player
 * that special attacks are unavailable.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Character
 */
public class HealthBar extends VBox {

    private final Label nameLabel;
    private final Label hpValueLabel;
    private final Label energyValueLabel;

    private final Rectangle hpBar;
    private final Rectangle energyBar;

    private final double maxHp;
    private final double maxEnergy;

    private final double barWidth = 400;
    private final double barHeight = 25;

    private final StackPane frameContainer;

    private static final double ENERGY_ALERT_THRESHOLD = 1500.0;
    private final Rectangle alertBorder;
    private final FadeTransition energyAlertFade;

    private static final String NORMAL_STYLE = """
        -fx-border-radius: 16;
        -fx-background-radius: 16;
        -fx-border-color: rgba(255,255,255,0.35);
        -fx-border-width: 2;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.85), 18, 0.0, 0, 5);
    """;

    /**
     * Creates a health bar for a character.
     * 
     * @param playerName the character's name to display
     * @param maxHp the character's maximum health
     * @param maxEnergy the character's maximum energy
     * @param alignRight true to align on the right side (player 2), false for left
     */
    public HealthBar(String playerName, double maxHp, double maxEnergy, boolean alignRight) {
        this.maxHp = maxHp;
        this.maxEnergy = maxEnergy;

        ImageView heartView = createIcon("/assets_fixed/healthBar/hp.png", 22, 22);
        ImageView lightningView = createIcon("/assets_fixed/healthBar/power.png", 22, 22);

        // Player name
        nameLabel = new Label(playerName);
        nameLabel.setTextFill(Color.WHITE);
        nameLabel.setFont(Font.font("Impact", FontWeight.BOLD, 28));
        nameLabel.setStyle("""
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 4, 0.0, 0, 2);
        """);

        // HP bar (red to orange gradient)
        hpBar = createColoredBar(
                new LinearGradient(
                        0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#ff4b4b")),
                        new Stop(0.5, Color.web("#ff9933")),
                        new Stop(1.0, Color.web("#ffcc66"))
                )
        );
        hpValueLabel = new Label((int) maxHp + " / " + (int) maxHp);
        hpValueLabel.setTextFill(Color.WHITE);
        hpValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        StackPane hpContainer = createBarContainer(hpBar, heartView, hpValueLabel);

        // Energy bar (purple to cyan gradient)
        energyBar = createColoredBar(
                new LinearGradient(
                        0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#7b2cff")),
                        new Stop(0.5, Color.web("#c557ff")),
                        new Stop(1.0, Color.web("#66ccff"))
                )
        );
        energyValueLabel = new Label("0 / " + (int) maxEnergy);
        energyValueLabel.setTextFill(Color.WHITE);
        energyValueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        StackPane energyContainer = createBarContainer(energyBar, lightningView, energyValueLabel);

        // Internal content (name + bars)
        VBox contentBox = new VBox(10);
        contentBox.getChildren().addAll(nameLabel, hpContainer, energyContainer);
        contentBox.setAlignment(alignRight ? Pos.TOP_RIGHT : Pos.TOP_LEFT);

        // Frame container (card background)
        frameContainer = new StackPane();
        frameContainer.setPadding(new Insets(10, 16, 12, 16));
        frameContainer.setBackground(new Background(
                new BackgroundFill(Color.rgb(10, 10, 10, 0.9), new CornerRadii(16), Insets.EMPTY)
        ));
        frameContainer.setStyle(NORMAL_STYLE);

        // Red blinking border (not participating in layout)
        alertBorder = new Rectangle();
        alertBorder.setFill(Color.TRANSPARENT);
        alertBorder.setStroke(Color.RED);
        alertBorder.setStrokeWidth(3);
        alertBorder.setArcWidth(32);
        alertBorder.setArcHeight(32);
        alertBorder.setMouseTransparent(true);
        alertBorder.setManaged(false);
        alertBorder.setOpacity(0.0);

        frameContainer.layoutBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
            alertBorder.setWidth(newBounds.getWidth());
            alertBorder.setHeight(newBounds.getHeight());
        });

        frameContainer.getChildren().addAll(contentBox, alertBorder);

        // HealthBar container
        this.setAlignment(alignRight ? Pos.TOP_RIGHT : Pos.TOP_LEFT);
        this.getChildren().add(frameContainer);

        if (alignRight) {
            flipContainer(hpContainer, heartView, hpValueLabel);
            flipContainer(energyContainer, lightningView, energyValueLabel);
            nameLabel.setAlignment(Pos.CENTER_RIGHT);
        }

        // Blinking animation for energy alert (red border only)
        energyAlertFade = new FadeTransition(Duration.millis(300), alertBorder);
        energyAlertFade.setFromValue(0.0);
        energyAlertFade.setToValue(1.0);
        energyAlertFade.setAutoReverse(true);
        energyAlertFade.setCycleCount(Animation.INDEFINITE);

        updateFrameStyleBasedOnEnergy(0);
    }

    /**
     * Creates and loads an icon from assets with specified dimensions.
     * 
     * @param path the asset path (e.g., "/assets_fixed/healthBar/hp.png")
     * @param width the icon width in pixels
     * @param height the icon height in pixels
     * @return an ImageView with the loaded icon
     */
    private ImageView createIcon(String path, double width, double height) {
        try {
            var image = AssetLoader.loadImage(path);
            var view = new ImageView(image);
            view.setFitWidth(width);
            view.setFitHeight(height);
            return view;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return new ImageView();
        }
    }

    /**
     * Creates a colored bar rectangle with drop shadow effect.
     * 
     * @param paint the fill color/gradient for the bar
     * @return a Rectangle with the specified styling
     */
    private Rectangle createColoredBar(javafx.scene.paint.Paint paint) {
        Rectangle rect = new Rectangle(barWidth, barHeight);
        rect.setFill(paint);
        rect.setArcWidth(10);
        rect.setArcHeight(10);

        DropShadow glow = new DropShadow();
        glow.setColor(Color.rgb(0, 0, 0, 0.7));
        glow.setRadius(10);
        glow.setOffsetY(2);
        rect.setEffect(glow);

        return rect;
    }

    /**
     * Creates a container holding a bar, icon, and value label.
     * 
     * @param bar the bar rectangle to display
     * @param icon the icon image
     * @param value the value label
     * @return a StackPane containing all elements
     */
    private StackPane createBarContainer(Rectangle bar, ImageView icon, Label value) {
        StackPane container = new StackPane();

        Rectangle background = new Rectangle(barWidth, barHeight, Color.web("#121212"));
        background.setArcWidth(10);
        background.setArcHeight(10);
        background.setStroke(Color.rgb(255, 255, 255, 0.15));
        background.setStrokeWidth(1.5);

        HBox content = new HBox(8, icon, value);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(0, 12, 0, 12));

        container.getChildren().addAll(background, bar, content);
        container.setPadding(new Insets(4));
        container.setAlignment(Pos.CENTER_LEFT);

        return container;
    }

    /**
     * Flips a container's content for right-side display.
     * <p>
     * Used for player 2's health bar to mirror the layout.
     * </p>
     * 
     * @param container the container to flip
     * @param icon the icon to flip
     * @param label the label to flip
     */
    private void flipContainer(StackPane container, ImageView icon, Label label) {
        container.setScaleX(-1);
        icon.setScaleX(-1);
        label.setScaleX(-1);
    }

    /**
     * Updates the energy bar width and value label.
     * 
     * @param currentEnergy the current energy value
     */
    private void updateEnergyVisual(double currentEnergy) {
        double ratio = Math.max(0, Math.min(1, currentEnergy / maxEnergy));
        energyBar.setWidth(barWidth * ratio);
        energyValueLabel.setText((int) currentEnergy + " / " + (int) maxEnergy);
    }

    /**
     * Updates the displayed health value and bar width.
     * 
     * @param currentHp the current health value
     */
    public void updateHp(double currentHp) {
        double ratio = Math.max(0, Math.min(1, currentHp / maxHp));
        hpBar.setWidth(barWidth * ratio);
        hpValueLabel.setText((int) currentHp + " / " + (int) maxHp);
    }

    /**
     * Updates energy and triggers alert if below threshold.
     * 
     * @param currentEnergy the current energy value
     */
    public void updateEnergy(double currentEnergy) {
        updateEnergyVisual(currentEnergy);
        updateFrameStyleBasedOnEnergy(currentEnergy);
    }

    /**
     * Updates energy with an optional required energy parameter.
     * <p>
     * Currently only uses currentEnergy; requiredEnergy is reserved for
     * future enhancement.
     * </p>
     * 
     * @param currentEnergy the current energy value
     * @param requiredEnergy the energy needed for next action (unused)
     */
    public void updateEnergy(double currentEnergy, double requiredEnergy) {
        updateEnergy(currentEnergy);
    }

    /**
     * Updates the frame border styling based on energy level.
     * <p>
     * Shows a blinking red border when energy falls below the critical
     * threshold (1500). Otherwise, displays a normal gray border.
     * </p>
     * 
     * @param currentEnergy the current energy value
     */
    private void updateFrameStyleBasedOnEnergy(double currentEnergy) {
        frameContainer.setStyle(NORMAL_STYLE);

        if (currentEnergy < ENERGY_ALERT_THRESHOLD) {
            if (energyAlertFade.getStatus() != Animation.Status.RUNNING) {
                energyAlertFade.playFromStart();
            }
        } else {
            if (energyAlertFade.getStatus() == Animation.Status.RUNNING) {
                energyAlertFade.stop();
            }
            alertBorder.setOpacity(0.0);
        }
    }
}