package com.streetfighter2d.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.streetfighter2d.Player;
import com.streetfighter2d.character.Character;
import com.streetfighter2d.collision.CollisionManager;
import com.streetfighter2d.collision.CollisionManager.Hitbox;
import com.streetfighter2d.enums.AttackType;

import javafx.scene.layout.Pane;

/**
 * Manages all projectiles in the game.
 * <p>
 * This class handles:
 * <ul>
 *   <li>Projectile lifecycle (creation, update, removal)</li>
 *   <li>Collision detection with characters</li>
 *   <li>Dodge mechanics for jumping characters</li>
 *   <li>Damage application</li>
 * </ul>
 * </p>
 * 
 * <p><b>Dodge System:</b></p>
 * <p>
 * Characters can dodge projectiles by jumping. If the character's feet
 * are above the projectile's top edge (with a threshold), the projectile
 * is successfully dodged and marked as processed without dealing damage.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see Projectile
 * @see Character
 */
public class ProjectileManager {

    private final List<Projectile> projectiles = new ArrayList<>();
    private final Pane gamePane;

    /** Height threshold for successful projectile dodge (in pixels) */
    private static final double DODGE_HEIGHT_THRESHOLD = 50;

    /**
     * Creates a projectile manager for the specified game pane.
     * 
     * @param gamePane the game pane where projectiles will be displayed
     */
    public ProjectileManager(Pane gamePane) {
        this.gamePane = gamePane;
    }

    /**
     * Adds a new projectile to the manager.
     * <p>
     * The projectile's view is automatically added to the game pane.
     * </p>
     * 
     * @param projectile the projectile to add
     */
    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
        gamePane.getChildren().add(projectile.getView());
    }

    /**
     * Updates all active projectiles.
     * <p>
     * Inactive projectiles are automatically removed from the game.
     * </p>
     * 
     * @param dt delta time in seconds
     */
    public void update(double dt) {
        for (Projectile proj : projectiles) {
            proj.update(dt, gamePane);
        }

        Iterator<Projectile> iterator = projectiles.iterator();
        while (iterator.hasNext()) {
            Projectile proj = iterator.next();
            if (!proj.isActive()) {
                gamePane.getChildren().remove(proj.getView());
                iterator.remove();
            }
        }
    }

    /**
     * Checks collisions between projectiles and players.
     * <p>
     * For each active projectile, checks collision with all players
     * except the projectile's owner.
     * </p>
     * 
     * @param players the list of players to check
     */
    public void checkCollisions(List<Player> players) {
        for (Projectile proj : projectiles) {
            if (!proj.isActive()) continue;

            for (int i = 0; i < players.size(); i++) {
                Character character = players.get(i).getCharacter();
                int playerIndex = i;

                // Skip projectile owner
                if (proj.getOwnerPlayerIndex() == playerIndex) continue;

                processProjectileCollision(proj, character);
            }
        }
    }

    /**
     * Processes collision between a projectile and a character.
     * <p>
     * This method implements the full collision system:
     * <ul>
     *   <li>Checks if the character was already hit (skip if processed)</li>
     *   <li>Tests dodge mechanics for jumping characters</li>
     *   <li>Performs AABB collision detection</li>
     *   <li>Applies damage (normal or jumping variant)</li>
     *   <li>Deactivates the projectile on hit</li>
     * </ul>
     * </p>
     * 
     * @param proj the projectile to check
     * @param character the target character
     */
    private void processProjectileCollision(Projectile proj, Character character) {
        String characterTemplateName = character.getTemplate().getName();

        // Skip if already processed
        if (proj.hasProcessed(characterTemplateName)) return;

        // Get full hitboxes
        Hitbox charHitbox = CollisionManager.getCharacterHitbox(character);
        
        // CRITICAL FIX: Use projectile hitbox directly
        double projX = proj.getHitboxX();
        double projY = proj.getHitboxY();
        double projW = proj.getHitboxWidth();
        double projH = proj.getHitboxHeight();

        System.out.println("[COLLISION CHECK] " + character.getName());
        System.out.println("  Projectile: X=" + (int)projX + " Y=" + (int)projY 
                         + " W=" + (int)projW + " H=" + (int)projH);
        System.out.println("  Character: X=" + (int)charHitbox.x + " Y=" + (int)charHitbox.y 
                         + " W=" + (int)charHitbox.width + " H=" + (int)charHitbox.height);

        // DODGE TEST: if jumping AND feet above projectile
        if (character.isJumping()) {
            double characterFeet = charHitbox.y + charHitbox.height;
            double projectileTop = projY;
            
            if (characterFeet < projectileTop + DODGE_HEIGHT_THRESHOLD) {
                System.out.println("[DODGE SUCCESS] " + character.getName() + " dodged!");
                proj.markAsProcessed(characterTemplateName);
                return;
            }
        }

        // ACTUAL COLLISION: simple and robust AABB test
        boolean hit = !(projX + projW < charHitbox.x ||
                        charHitbox.x + charHitbox.width < projX ||
                        projY + projH < charHitbox.y ||
                        charHitbox.y + charHitbox.height < projY);

        if (!hit) {
            System.out.println("  -> NO HIT");
            return;
        }

        // HIT! Apply damage
        System.out.println("[HIT!] " + character.getName() + " hit!");
        
        if (character.isJumping()) {
            character.takeProjectileDamageWhileJumping(proj.getDamage());
        } else {
            character.takeDamage(proj.getDamage(), AttackType.SPECIAL_3);
        }

        proj.deactivate();
        proj.markAsProcessed(characterTemplateName);
    }

    /**
     * Clears all projectiles from the game.
     * <p>
     * Removes all projectile views from the pane and clears the list.
     * </p>
     */
    public void clear() {
        for (Projectile proj : projectiles) {
            gamePane.getChildren().remove(proj.getView());
        }
        projectiles.clear();
    }
}