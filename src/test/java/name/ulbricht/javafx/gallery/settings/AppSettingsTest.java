package name.ulbricht.javafx.gallery.settings;

import name.ulbricht.javafx.gallery.theme.Theme;
import org.junit.jupiter.api.Test;

import java.util.prefs.Preferences;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/// Checks that the tests run with in-memory preferences and that the settings are stored in the application node.
class AppSettingsTest {

    @Test
    void testsUseInMemoryPreferences() {
        assertInstanceOf(InMemoryPreferences.class, Preferences.userRoot());
    }

    @Test
    void settingsAreStoredInApplicationNode() {
        final var settings = new AppSettings();
        settings.setTheme(Theme.DARK);
        settings.setLastDestination("page:button");

        final var node = Preferences.userRoot().node("name/ulbricht/javafx-gallery");
        assertEquals(Theme.DARK, new AppSettings(node).getTheme());
        assertEquals("page:button", new AppSettings(node).getLastDestination());
    }
}
