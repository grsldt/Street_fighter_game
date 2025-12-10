package com.streetfighter2d.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Circular timer display for the match duration.
 * <p>
 * Shows remaining time in MM:SS format within a circular frame with dynamic
 * color coding:
 * - Green/Gold: 30+ seconds remaining (safe zone)
 * - Orange: 10-30 seconds remaining (warning zone)
 * - Red: Under 10 seconds remaining (critical zone)
 * </p>
 * <p>
 * The display scales slightly in the warning and critical zones to draw
 * visual attention to the time pressure.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 */
public class TimerDisplay extends StackPane {
    
    private final Label timerLabel;
    private final Circle outerRing;
    private final Circle innerCircle;

    /**
     * Creates a new timer display component.
     * <p>
     * Initializes the circular frame and time label with default styling
     * for the "safe" time zone (30+ seconds).
     * </p>
     */
    public TimerDisplay() {
        // Outer ring
        outerRing = new Circle(65);
        outerRing.setFill(Color.TRANSPARENT);
        outerRing.setStroke(Color.web("#ffb347"));
        outerRing.setStrokeWidth(5);
        DropShadow ringShadow = new DropShadow();
        ringShadow.setColor(Color.rgb(0, 0, 0, 0.9));
        ringShadow.setRadius(18);
        ringShadow.setOffsetY(4);
        outerRing.setEffect(ringShadow);

        // Inner circle (background)
        innerCircle = new Circle(58);
        innerCircle.setFill(Color.web("#181818"));
        InnerShadow innerShadow = new InnerShadow();
        innerShadow.setColor(Color.rgb(0, 0, 0, 0.7));
        innerShadow.setRadius(8);
        innerCircle.setEffect(innerShadow);

        // Time label
        timerLabel = new Label("1:30");
        timerLabel.setTextFill(Color.WHITE);
        timerLabel.setFont(Font.font("Impact", FontWeight.BOLD, 40));
        timerLabel.setStyle("""
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 4, 0.0, 0, 2);
            -fx-text-fill: white;
        """);

        this.getChildren().addAll(outerRing, innerCircle, timerLabel);
        this.setAlignment(Pos.CENTER);
        this.setPickOnBounds(false);
    }

    /**
     * Updates the displayed time with color coding based on urgency.
     * <p>
     * Changes the display colors and scale based on remaining time:
     * - 30+ seconds: Gold outline, white text, normal scale
     * - 10-30 seconds: Orange outline, orange text, slight scale up
     * - Under 10 seconds: Red outline, red text, larger scale (1.06x) for emphasis
     * </p>
     * 
     * @param totalSeconds the number of seconds remaining in the round
     */
    public void updateTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        String timeText = String.format("%d:%02d", minutes, seconds);
        timerLabel.setText(timeText);

        if (totalSeconds <= 10) {
            // CRITICAL: Strong red with scale
            timerLabel.setTextFill(Color.web("#ff4b4b"));
            outerRing.setStroke(Color.web("#ff4b4b"));
            innerCircle.setFill(Color.web("#280000"));
            this.setScaleX(1.06);
            this.setScaleY(1.06);
        } else if (totalSeconds <= 30) {
            // WARNING: Orange
            timerLabel.setTextFill(Color.web("#ffb347"));
            outerRing.setStroke(Color.web("#ffb347"));
            innerCircle.setFill(Color.web("#221200"));
            this.setScaleX(1.02);
            this.setScaleY(1.02);
        } else {
            // SAFE: Gold/white
            timerLabel.setTextFill(Color.WHITE);
            outerRing.setStroke(Color.web("#ffd966"));
            innerCircle.setFill(Color.web("#181818"));
            this.setScaleX(1.0);
            this.setScaleY(1.0);
        }
    }
}