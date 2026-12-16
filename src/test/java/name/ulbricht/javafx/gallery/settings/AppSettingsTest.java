package name.ulbricht.javafx.gallery.settings;

import name.ulbricht.javafx.gallery.theme.Theme;
import org.junit.jupiter.api.Test;

import java.util.prefs.Preferences;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

/// Checks that the tests run with in-memory preferences, and what the settings store and return.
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

    @Test
    void emptyNodeHasDefaults() {
        final var settings = new AppSettings(new InMemoryPreferences(null, ""));
        assertEquals(Theme.SYSTEM, settings.getTheme());
        assertNull(settings.getLastDestination());
        assertNull(settings.getWindowBounds());
    }

    @Test
    void unknownThemeFallsBackToTheSystemTheme() {
        final var node = new InMemoryPreferences(null, "");
        node.put("theme", "PINK");
        assertEquals(Theme.SYSTEM, new AppSettings(node).getTheme());
    }

    @Test
    void windowBoundsAreRestored() {
        final var settings = new AppSettings(new InMemoryPreferences(null, ""));
        final var bounds = new AppSettings.WindowBounds(-1200, 40.5, 1280, 820, true);
        settings.setWindowBounds(bounds);
        assertEquals(bounds, settings.getWindowBounds());
    }

    @Test
    void windowBoundsWithoutASizeAreIgnored() {
        final var settings = new AppSettings(new InMemoryPreferences(null, ""));
        settings.setWindowBounds(new AppSettings.WindowBounds(10, 10, 0, 820, false));
        assertNull(settings.getWindowBounds());
    }
}
