/**
 * Module descriptor for StreetFighter2D.
 * <p>
 * Configures module requirements, reflective access permissions for JavaFX,
 * and public API exports.
 * </p>
 * <p>
 * The following packages are opened for JavaFX framework access via reflection:
 * - com.streetfighter2d
 * - com.streetfighter2d.ui
 * - com.streetfighter2d.character
 * - com.streetfighter2d.maps
 * </p>
 * <p>
 * Public exports make the following packages available to other modules:
 * - com.streetfighter2d (main package)
 * - com.streetfighter2d.ui (user interface)
 * - com.streetfighter2d.sound (audio management)
 * - com.streetfighter2d.character (character system)
 * - com.streetfighter2d.collision (collision detection)
 * - com.streetfighter2d.enums (game enumerations)
 * - com.streetfighter2d.maps (map data and management)
 * - com.streetfighter2d.utils (utility classes)
 * - com.streetfighter2d.combat (combat mechanics)
 * </p>
 * 
 * @author T-JAV-501-REN_8
 * @version 1.0
 * @since November 2025
 */
module com.streetfighter2d {
    // JavaFX dependencies
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.media;
    
    // Opens for JavaFX framework (reflection access)
    opens com.streetfighter2d to javafx.graphics, javafx.fxml;
    opens com.streetfighter2d.ui to javafx.graphics, javafx.fxml;
    opens com.streetfighter2d.character to javafx.graphics;
    opens com.streetfighter2d.maps to javafx.graphics;
    
    // Public exports
    exports com.streetfighter2d;
    exports com.streetfighter2d.ui;
    exports com.streetfighter2d.sound;
    exports com.streetfighter2d.character;
    exports com.streetfighter2d.collision;
    exports com.streetfighter2d.enums;
    exports com.streetfighter2d.maps;
    exports com.streetfighter2d.utils;
    exports com.streetfighter2d.combat;
}