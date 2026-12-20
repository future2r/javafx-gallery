package name.ulbricht.javafx.gallery.shell;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Checks the texts that [AboutController] fills into `About.fxml`.
class AboutTest {

    @Test
    void versionTextUsesTheModuleVersion() {
        assertEquals("Version 1.2.3", AboutController.versionText(Optional.of("1.2.3")));
        assertEquals("Version 1.0.3-SNAPSHOT", AboutController.versionText(Optional.of("1.0.3-SNAPSHOT")));
    }

    @Test
    void versionTextFallsBackWithoutModuleVersion() {
        assertEquals("Development version", AboutController.versionText(Optional.empty()));
        assertEquals("Development version", AboutController.versionText(Optional.of(" ")));
    }

    @Test
    void operatingSystemTextContainsNameVersionAndArchitecture() {
        assertEquals("Windows 11 10.0 (amd64)", AboutController.operatingSystemText("Windows 11", "10.0", "amd64"));
    }
}
