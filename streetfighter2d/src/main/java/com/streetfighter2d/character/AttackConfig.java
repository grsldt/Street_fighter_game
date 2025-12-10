package com.streetfighter2d.character;

import java.util.HashMap;
import java.util.Map;

import com.streetfighter2d.enums.AttackType;

/**
 * Attack configuration for a character.
 * <p>
 * This class centralizes all data related to a character's attacks:
 * damage, energy cost, timing (frames), hitbox, movement, and projectiles.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see AttackType
 */
public class AttackConfig {
    
    /**
     * Complete data for an attack.
     * <p>
     * This nested class contains all information necessary
     * to manage an attack: damage, timing, hitbox, movement, etc.
     * </p>
     */
    public static class AttackData {
        /** Damage inflicted by the attack */
        public final double damage;
        
        /** Energy cost (0 for normal attacks) */
        public final double energyCost;
        
        /** Number of frames before hitbox activation (at 60 FPS) */
        public final int startupFrames;
        
        /** Number of frames the hitbox is active (at 60 FPS) */
        public final int activeFrames;
        
        /** Number of recovery frames after the attack (at 60 FPS) */
        public final int recoveryFrames;
        
        /** Horizontal hitbox range in pixels */
        public final double attackRangeX;
        
        /** Vertical hitbox range in pixels */
        public final double attackRangeY;
        
        /** Horizontal hitbox offset from the character */
        public final double attackOffsetX;
        
        /** Horizontal movement during the attack */
        public final double movementX;
        
        /** Vertical movement during the attack */
        public final double movementY;
        
        /** Indicates if this attack spawns a projectile */
        public final boolean spawnsProjectile;
        
        /**
         * Full constructor for AttackData.
         * 
         * @param damage the damage inflicted
         * @param energyCost the energy cost
         * @param startupFrames frames before activation
         * @param activeFrames frames of hitbox activity
         * @param recoveryFrames recovery frames
         * @param attackRangeX horizontal range
         * @param attackRangeY vertical range
         * @param attackOffsetX hitbox offset
         * @param movementX horizontal movement
         * @param movementY vertical movement
         * @param spawnsProjectile if the attack creates a projectile
         */
        public AttackData(double damage, double energyCost,
                         int startupFrames, int activeFrames, int recoveryFrames,
                         double attackRangeX, double attackRangeY, double attackOffsetX,
                         double movementX, double movementY,
                         boolean spawnsProjectile) {
            this.damage = damage;
            this.energyCost = energyCost;
            this.startupFrames = startupFrames;
            this.activeFrames = activeFrames;
            this.recoveryFrames = recoveryFrames;
            this.attackRangeX = attackRangeX;
            this.attackRangeY = attackRangeY;
            this.attackOffsetX = attackOffsetX;
            this.movementX = movementX;
            this.movementY = movementY;
            this.spawnsProjectile = spawnsProjectile;
        }
        
        /**
         * Simplified constructor for basic attacks.
         * 
         * @param damage the damage inflicted
         * @param startupFrames frames before activation
         * @param activeFrames activity frames
         * @param recoveryFrames recovery frames
         * @param attackRangeX horizontal range
         * @param attackRangeY vertical range
         */
        public AttackData(double damage, int startupFrames, int activeFrames, 
                         int recoveryFrames, double attackRangeX, double attackRangeY) {
            this(damage, 0, startupFrames, activeFrames, recoveryFrames,
                 attackRangeX, attackRangeY, 10, 0, 0, false);
        }
        
        /**
         * Constructor for special attacks.
         * 
         * @param damage the damage inflicted
         * @param energyCost the energy cost
         * @param startupFrames frames before activation
         * @param activeFrames activity frames
         * @param recoveryFrames recovery frames
         * @param attackRangeX horizontal range
         * @param attackRangeY vertical range
         * @param spawnsProjectile if the attack creates a projectile
         */
        public AttackData(double damage, double energyCost,
                         int startupFrames, int activeFrames, int recoveryFrames,
                         double attackRangeX, double attackRangeY,
                         boolean spawnsProjectile) {
            this(damage, energyCost, startupFrames, activeFrames, recoveryFrames,
                 attackRangeX, attackRangeY, 10, 0, 0, spawnsProjectile);
        }
    }
    
    private final Map<AttackType, AttackData> attacks = new HashMap<>();
    
    /**
     * Adds an attack to the configuration.
     * 
     * @param type the attack type
     * @param data the attack data
     */
    public void addAttack(AttackType type, AttackData data) {
        attacks.put(type, data);
    }
    
    /**
     * Retrieves the data for an attack.
     * 
     * @param type the attack type
     * @return the attack data, or null if it doesn't exist
     */
    public AttackData getAttack(AttackType type) {
        return attacks.get(type);
    }
    
    /**
     * Checks if an attack exists for this character.
     * 
     * @param type the attack type to check
     * @return true if the attack exists, false otherwise
     */
    public boolean hasAttack(AttackType type) {
        return attacks.containsKey(type);
    }
    
    /**
     * Creates the attack configuration for Akuma.
     * <p>
     * Contains 6 basic attacks (3 punches, 3 kicks) and 3 special attacks.
     * Special 3 (Messatsu Gou Hadou) spawns a projectile.
     * </p>
     * 
     * @return Akuma's complete attack configuration
     */
    public static AttackConfig createAkumaConfig() {
        AttackConfig config = new AttackConfig();
        
        config.addAttack(AttackType.PUNCH_1, 
            new AttackData(150, 8, 4, 12, 100, 80));
        
        config.addAttack(AttackType.PUNCH_2, 
            new AttackData(120, 10, 5, 15, 150, 80));
        
        config.addAttack(AttackType.PUNCH_3, 
            new AttackData(250, 15, 6, 20, 120, 90));
        
        config.addAttack(AttackType.KICK_1, 
            new AttackData(180, 9, 5, 13, 110, 100));
        
        config.addAttack(AttackType.KICK_2, 
            new AttackData(150, 11, 6, 16, 170, 100));
        
        config.addAttack(AttackType.KICK_3, 
            new AttackData(300, 18, 7, 22, 130, 110));
        
        config.addAttack(AttackType.SPECIAL_1, 
            new AttackData(400, 1000, 12, 8, 18, 200, 100, false));
        
        config.addAttack(AttackType.SPECIAL_2, 
            new AttackData(500, 1500, 20, 10, 25, 300, 80, false));
        
        // Special 3: MESSATSU GOU HADOU (projectile)
        config.addAttack(AttackType.SPECIAL_3, 
            new AttackData(600, 2000, 25, 15, 30, 250, 120, true));
        
        return config;
    }
    
    /**
     * Creates the attack configuration for Chef-Li (Chun-Li).
     * <p>
     * Contains 6 fast basic attacks and 3 special attacks.
     * Special 3 (Kikoshou) spawns a stationary projectile.
     * </p>
     * 
     * @return Chef-Li's complete attack configuration
     */
    public static AttackConfig createChunConfig() {
        AttackConfig config = new AttackConfig();
        
        config.addAttack(AttackType.PUNCH_1, 
            new AttackData(100, 5, 3, 8, 80, 70));
        
        config.addAttack(AttackType.PUNCH_2, 
            new AttackData(80, 6, 4, 10, 130, 70));
        
        config.addAttack(AttackType.PUNCH_3, 
            new AttackData(140, 7, 4, 11, 90, 75));
        
        config.addAttack(AttackType.KICK_1, 
            new AttackData(200, 8, 5, 12, 100, 95));
        
        config.addAttack(AttackType.KICK_2, 
            new AttackData(180, 10, 6, 14, 160, 95));
        
        config.addAttack(AttackType.KICK_3, 
            new AttackData(350, 16, 7, 20, 190, 110));
        
        config.addAttack(AttackType.SPECIAL_1, 
            new AttackData(380, 1000, 10, 8, 16, 180, 90, false));
        
        config.addAttack(AttackType.SPECIAL_2, 
            new AttackData(480, 1500, 18, 10, 22, 220, 100, false));
        
        // Special 3: KIKOSHOU (spherical energy projectile)
        config.addAttack(AttackType.SPECIAL_3, 
            new AttackData(580, 2000, 30, 12, 28, 280, 120, true));
        
        return config;
    }
}