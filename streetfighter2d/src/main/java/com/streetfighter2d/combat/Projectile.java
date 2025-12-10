package com.streetfighter2d.combat;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

/**
 * Represents a projectile attack in the game.
 * <p>
 * Projectiles are ranged attacks that travel across the screen and can hit opponents.
 * They support:
 * <ul>
 *   <li>Animated sprites with multiple frames</li>
 *   <li>Rotation effects</li>
 *   <li>Automatic lifetime management</li>
 *   <li>Hit detection with optimized hitboxes</li>
 *   <li>Single-hit mechanics (prevents hitting the same character multiple times)</li>
 * </ul>
 * </p>
 * 
 * <p><b>Hitbox System:</b></p>
 * <p>
 * The hitbox is centered on the visible part of the projectile sprite,
 * ignoring transparent edges. This provides more accurate collision detection.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see ProjectileManager
 * @see Character
 */
public class Projectile {

    private final ImageView view;
    private Point2D position;
    private final double speed;
    private final double damage;
    private final boolean movingRight;
    private boolean active = true;
    private final String ownerTemplateName;
    private final int ownerPlayerIndex;

    /** List of characters that have already been hit by this projectile */
    private final List<String> processedCharacters = new ArrayList<>();

    private double lifetime = 0;
    
    /** Maximum lifetime before automatic deactivation (in seconds) */
    private static final double MAX_LIFETIME = 5.0;

    // Animation system
    private final List<Image> frames = new ArrayList<>();
    private int currentFrame = 0;
    private double animationTimer = 0;
    private double frameDuration = 0.05;
    private boolean hasAnimation = false;

    // Rotation system
    private double rotationAngle = 0;
    private double rotationSpeed = 0;
    private boolean shouldRotate = false;

    /**
     * Creates a projectile with a single static image.
     * 
     * @param startPosition the starting position
     * @param movingRight true if moving to the right
     * @param damage the damage dealt
     * @param speed the movement speed in pixels per second
     * @param ownerTemplateName the owner character's template name
     * @param ownerPlayerIndex the owner's player index (0 or 1)
     * @param projectileImage the projectile sprite
     */
    public Projectile(Point2D startPosition, boolean movingRight, 
                     double damage, double speed, String ownerTemplateName, int ownerPlayerIndex,
                     Image projectileImage) {
        this.position = startPosition;
        this.movingRight = movingRight;
        this.damage = damage;
        this.speed = speed;
        this.ownerTemplateName = ownerTemplateName;
        this.ownerPlayerIndex = ownerPlayerIndex;

        this.view = new ImageView(projectileImage);
        this.view.setFitHeight(80);
        this.view.setPreserveRatio(true);
        this.view.setScaleX(movingRight ? 1 : -1);

        updatePosition();
    }

    /**
     * Creates an animated projectile with multiple frames.
     * 
     * @param startPosition the starting position
     * @param movingRight true if moving to the right
     * @param damage the damage dealt
     * @param speed the movement speed in pixels per second
     * @param ownerTemplateName the owner character's template name
     * @param ownerPlayerIndex the owner's player index (0 or 1)
     * @param animationFrames the list of animation frames
     * @param frameDuration the duration of each frame in seconds
     */
    public Projectile(Point2D startPosition, boolean movingRight,
                     double damage, double speed, String ownerTemplateName, int ownerPlayerIndex,
                     List<Image> animationFrames, double frameDuration) {
        this(startPosition, movingRight, damage, speed, ownerTemplateName, ownerPlayerIndex,
             animationFrames.isEmpty() ? null : animationFrames.get(0));

        if (animationFrames.size() > 1) {
            this.frames.addAll(animationFrames);
            this.frameDuration = frameDuration;
            this.hasAnimation = true;
            this.view.setImage(frames.get(0));
        }
        this.view.setScaleX(movingRight ? -1 : 1);
    }

    /**
     * Enables rotation effect for the projectile.
     * 
     * @param rotationSpeed the rotation speed in degrees per second
     */
    public void enableRotation(double rotationSpeed) {
        this.shouldRotate = true;
        this.rotationSpeed = rotationSpeed;
    }

    /**
     * Sets the display height of the projectile.
     * 
     * @param height the height in pixels
     */
    public void setSize(double height) {
        view.setFitHeight(height);
    }

    /**
     * Updates the projectile state.
     * <p>
     * Handles:
     * <ul>
     *   <li>Animation frame updates</li>
     *   <li>Rotation effects</li>
     *   <li>Movement</li>
     *   <li>Lifetime tracking</li>
     *   <li>Boundary checking and deactivation</li>
     * </ul>
     * </p>
     * 
     * @param dt delta time in seconds
     * @param gamePane the game pane for boundary checking
     */
    public void update(double dt, Pane gamePane) {
        if (!active) return;

        lifetime += dt;

        // Update animation
        if (hasAnimation && frames.size() > 1) {
            animationTimer += dt;
            while (animationTimer >= frameDuration) {
                animationTimer -= frameDuration;
                currentFrame = (currentFrame + 1) % frames.size();
                view.setImage(frames.get(currentFrame));
            }
        }

        // Update rotation
        if (shouldRotate) {
            rotationAngle += rotationSpeed * dt;
            view.setRotate(rotationAngle);
        }

        // Update position
        double direction = movingRight ? 1 : -1;
        double newX = position.getX() + speed * direction * dt;
        position = new Point2D(newX, position.getY());
        updatePosition();

        // Check boundaries and lifetime
        if (newX < -150 || newX > gamePane.getWidth() + 150 || lifetime > MAX_LIFETIME) {
            deactivate();
        }
    }

    /**
     * Updates the visual position on screen.
     */
    private void updatePosition() {
        view.setTranslateX(position.getX());
        view.setTranslateY(position.getY());
    }

    /**
     * Deactivates the projectile (marks for removal).
     */
    public void deactivate() {
        active = false;
    }

    /**
     * Checks if the projectile is still active.
     * 
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Returns the JavaFX view of the projectile.
     * 
     * @return the ImageView
     */
    public ImageView getView() {
        return view;
    }

    /**
     * Returns the current position of the projectile.
     * 
     * @return the position
     */
    public Point2D getPosition() {
        return position;
    }

    /**
     * Returns the damage dealt by this projectile.
     * 
     * @return the damage value
     */
    public double getDamage() {
        return damage;
    }

    /**
     * Returns the owner character's template name.
     * 
     * @return the template name
     */
    public String getOwnerTemplateName() {
        return ownerTemplateName;
    }

    /**
     * Returns the owner's player index.
     * 
     * @return the player index (0 or 1)
     */
    public int getOwnerPlayerIndex() {
        return ownerPlayerIndex;
    }

    /**
     * Checks if a character has already been hit by this projectile.
     * 
     * @param characterTemplateName the character's template name
     * @return true if already processed
     */
    public boolean hasProcessed(String characterTemplateName) {
        return processedCharacters.contains(characterTemplateName);
    }

    /**
     * Marks a character as hit by this projectile.
     * <p>
     * Prevents hitting the same character multiple times.
     * </p>
     * 
     * @param characterTemplateName the character's template name
     */
    public void markAsProcessed(String characterTemplateName) {
        if (!processedCharacters.contains(characterTemplateName)) {
            processedCharacters.add(characterTemplateName);
        }
    }

    /**
     * Returns the X coordinate of the projectile's hitbox.
     * <p>
     * CRITICAL FIX: Hitbox centered on the visible part of the projectile,
     * ignoring transparent edges. Starts at 25% of the sprite width.
     * </p>
     * 
     * @return the hitbox X coordinate
     */
    public double getHitboxX() {
        double fullX = view.getBoundsInParent().getMinX();
        double fullWidth = view.getBoundsInParent().getWidth();
        return fullX + fullWidth * 0.25; // Start at 25% to ignore edges
    }

    /**
     * Returns the Y coordinate of the projectile's hitbox.
     * <p>
     * CRITICAL: Hitbox centered on the visible average area.
     * Starts at 40% of the sprite height.
     * </p>
     * 
     * @return the hitbox Y coordinate
     */
    public double getHitboxY() {
        double fullY = view.getBoundsInParent().getMinY();
        double fullHeight = view.getBoundsInParent().getHeight();
        return fullY + fullHeight * 0.4; // Start at 40% of height
    }

    /**
     * Returns the width of the projectile's hitbox.
     * <p>
     * 50% of the sprite width for more accurate collision.
     * </p>
     * 
     * @return the hitbox width
     */
    public double getHitboxWidth() {
        return view.getBoundsInParent().getWidth() * 0.5; // 50% width
    }

    /**
     * Returns the height of the projectile's hitbox.
     * <p>
     * 30% of the sprite height, centered on the visible part.
     * </p>
     * 
     * @return the hitbox height
     */
    public double getHitboxHeight() {
        return view.getBoundsInParent().getHeight() * 0.3; // 30% centered height
    }
}