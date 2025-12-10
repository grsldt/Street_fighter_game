package com.streetfighter2d.maps;

import java.util.List;
import java.util.Random;

/**
 * Library of available combat maps.
 * <p>
 * Provides access to different arenas and allows random selection.
 * Each map consists of a name and background image path.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see MapInfo
 */
public class MapLibrary {
    
    private static final Random RANDOM = new Random();
    
    /** Jungle arena */
    private static final MapInfo JUNGLE = new MapInfo(
        "Jungle",
        "/assets_fixed/map/jungle.png"
    );
    
    /** War zone arena */
    private static final MapInfo WAR = new MapInfo(
        "War Zone",
        "/assets_fixed/map/war.png"
    );
    
    /** Basketball court arena */
    private static final MapInfo BASKETBALL = new MapInfo(
        "Basketball Court",
        "/assets_fixed/map/basketball.png"
    );
    
    /** Christmas-themed arena */
    private static final MapInfo CHRISTMAS = new MapInfo(
        "Christmas",
        "/assets_fixed/map/christmas.png"
    );
    
    /** Australian outback arena */
    private static final MapInfo AUSTRALIE = new MapInfo(
        "Australia",
        "/assets_fixed/map/australie.png"
    );
    
    /** Street arena */
    private static final MapInfo RUE = new MapInfo(
        "Street",
        "/assets_fixed/map/rue.png"
    );
    
    /** Ancient ruins arena */
    private static final MapInfo RUINE = new MapInfo(
        "Ruins",
        "/assets_fixed/map/ruine.png"
    );
    
    /** Space station arena */
    private static final MapInfo SPACE = new MapInfo(
        "Space",
        "/assets_fixed/map/space.png"
    );
    
    /** Helicopter arena */
    private static final MapInfo HELICOPTERE = new MapInfo(
        "Helicopter",
        "/assets_fixed/map/helicoptere.png"
    );
    
    /** Default fallback arena */
    private static final MapInfo DEFAULT = new MapInfo(
        "Default",
        "/assets_fixed/map/default.png"
    );
    
    /** List of all available maps (excluding default) */
    public static final List<MapInfo> MAPS = List.of(
        JUNGLE,
        WAR,
        BASKETBALL,
        CHRISTMAS,
        AUSTRALIE,
        RUE,
        RUINE,
        SPACE,
        HELICOPTERE
    );
    
    /**
     * Randomly selects a map from the available maps.
     *
     * @return a random map
     */
    public static MapInfo getRandomMap() {
        return MAPS.get(RANDOM.nextInt(MAPS.size()));
    }
    
    /**
     * Represents combat map information.
     * <p>
     * Contains the map's display name and background image path.
     * </p>
     */
    public static class MapInfo {
        private final String name;
        private final String backgroundPath;
        
        /**
         * Creates map information.
         *
         * @param name the map name
         * @param backgroundPath the path to the background image
         */
        public MapInfo(String name, String backgroundPath) {
            this.name = name;
            this.backgroundPath = backgroundPath;
        }
        
        /**
         * Returns the map name.
         *
         * @return the name
         */
        public String getName() {
            return name;
        }
        
        /**
         * Returns the path to the background image.
         *
         * @return the image path
         */
        public String getBackgroundPath() {
            return backgroundPath;
        }
    }
}