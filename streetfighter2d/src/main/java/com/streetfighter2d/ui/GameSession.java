package com.streetfighter2d.ui;

/**
 * Session storage for player pseudos/usernames.
 * <p>
 * This static utility class stores the usernames of both players for the current
 * match. It acts as a bridge between the character selection screen and the game
 * viewport, allowing player identities to be passed through the UI without tight
 * coupling between components.
 * </p>
 * <p>
 * The stored names are displayed in the HUD during gameplay and in post-match
 * result screens.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see CharacterSelectView
 * @see GameMap
 */
public class GameSession {
    
    private static String player1Name;
    private static String player2Name;
    
    /**
     * Sets the names of both players for the current session.
     * 
     * @param p1 player 1's pseudo/username
     * @param p2 player 2's pseudo/username
     */
    public static void setPlayers(String p1, String p2) {
        player1Name = p1;
        player2Name = p2;
    }
    
    /**
     * Gets player 1's stored name.
     * 
     * @return player 1's pseudo
     */
    public static String getPlayer1() {
        return player1Name;
    }
    
    /**
     * Gets player 2's stored name.
     * 
     * @return player 2's pseudo
     */
    public static String getPlayer2() {
        return player2Name;
    }
    
    /**
     * Clears both player names from the session.
     * <p>
     * Called when returning to the main menu to reset the session state.
     * </p>
     */
    public static void reset() {
        player1Name = null;
        player2Name = null;
    }
}