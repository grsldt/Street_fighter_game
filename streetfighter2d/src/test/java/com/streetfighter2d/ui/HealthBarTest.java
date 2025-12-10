package com.streetfighter2d.ui;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.scene.shape.Rectangle;

/**
 * Unit tests for the HealthBar class.
 * <p>
 * Tests focus on the energy alert animation behavior when energy
 * levels cross the low-energy threshold.
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 * @see HealthBar
 */
public class HealthBarTest {
    
    /**
     * Initializes JavaFX platform for test execution.
     * <p>
     * This method must run before any tests that use JavaFX components.
     * </p>
     */
    @BeforeAll
    static void initialiserJavaFx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Platform already initialized
        }
    }

    /**
     * Accesses a private field using reflection.
     * <p>
     * This utility method allows testing private implementation details
     * without modifying the HealthBar class.
     * </p>
     * 
     * @param target the object containing the field
     * @param nomChamp the name of the field to access
     * @return the value of the private field
     * @throws Exception if the field cannot be accessed
     */
    private static Object readPrivateAttribut(Object target, String nomChamp) throws Exception {
        Field f = target.getClass().getDeclaredField(nomChamp);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Tests that energy alert animation starts when energy falls below threshold.
     * <p>
     * When energy drops below the low-energy threshold (30% of max),
     * the fade animation should be running.
     * </p>
     * 
     * @throws Exception if reflection fails
     */
    @Test
    void energieInferieureSeuil_declencheClignotement() throws Exception {
        HealthBar healthBar = new HealthBar("Test", 4500, 5000, false);
        healthBar.updateEnergy(1000.0);
        
        FadeTransition fade = (FadeTransition) readPrivateAttribut(healthBar, "energyAlertFade");
        
        assertEquals(Animation.Status.RUNNING, fade.getStatus(),
            "L'animation doit être démarrée quand l'énergie est en dessous du seuil");
    }

    /**
     * Tests that energy alert animation stops when energy rises above threshold.
     * <p>
     * When energy rises back above the threshold, the animation should stop
     * and the alert border should become invisible.
     * </p>
     * 
     * @throws Exception if reflection fails
     */
    @Test
    void energieSuperieureSeuil_arreteClignotement() throws Exception {
        HealthBar healthBar = new HealthBar("Test", 4500, 5000, false);
        healthBar.updateEnergy(1000.0);
        healthBar.updateEnergy(2000.0);
        
        FadeTransition fade = (FadeTransition) readPrivateAttribut(healthBar, "energyAlertFade");
        Rectangle alertBorder = (Rectangle) readPrivateAttribut(healthBar, "alertBorder");
        
        assertEquals(Animation.Status.STOPPED, fade.getStatus(),
            "L'animation doit être arrêtée quand l'énergie remonte au-dessus du seuil");
        assertEquals(0.0, alertBorder.getOpacity(), 0.0001,
            "La bordure rouge doit être invisible quand l'énergie est au-dessus du seuil");
    }

    /**
     * Tests that energy alert does not trigger when energy equals threshold.
     * <p>
     * At exactly the threshold value, the alert should not be active.
     * </p>
     * 
     * @throws Exception if reflection fails
     */
    @Test
    void energieEgaleSeuil_neClignotePas() throws Exception {
        HealthBar healthBar = new HealthBar("Test", 4500, 5000, false);
        healthBar.updateEnergy(1500.0);
        
        FadeTransition fade = (FadeTransition) readPrivateAttribut(healthBar, "energyAlertFade");
        Rectangle alertBorder = (Rectangle) readPrivateAttribut(healthBar, "alertBorder");
        
        assertNotEquals(Animation.Status.RUNNING, fade.getStatus(),
            "L'animation ne doit pas être démarrée quand l'énergie est égale au seuil");
        assertEquals(0.0, alertBorder.getOpacity(), 0.0001,
            "La bordure rouge doit être invisible quand l'énergie est égale au seuil");
    }
}