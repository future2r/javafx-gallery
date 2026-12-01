package name.ulbricht.javafx.gallery.settings;

import name.ulbricht.javafx.gallery.theme.Theme;

import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/// Persists user settings (theme, window bounds, last visited page) via [Preferences].
public final class AppSettings {

    private static final String KEY_THEME = "theme";
    private static final String KEY_X = "window.x";
    private static final String KEY_Y = "window.y";
    private static final String KEY_WIDTH = "window.width";
    private static final String KEY_HEIGHT = "window.height";
    private static final String KEY_MAXIMIZED = "window.maximized";
    private static final String KEY_LAST_DESTINATION = "lastDestination";

    private final Preferences prefs;

    /// Creates settings stored in the user preferences node of the gallery.
    public AppSettings() {
        this(Preferences.userRoot().node("name/ulbricht/javafx-gallery"));
    }

    /// Creates settings stored in the given preferences node, e.g. a separate node for tests.
    ///
    /// @param prefs the preferences node to read from and write to
    public AppSettings(final Preferences prefs) {
        this.prefs = prefs;
    }

    /// Returns the saved theme.
    ///
    /// @return the saved theme, or [Theme#SYSTEM] if none or an unknown one was saved
    public Theme getTheme() {
        try {
            return Theme.valueOf(this.prefs.get(KEY_THEME, Theme.SYSTEM.name()));
        } catch (IllegalArgumentException _) {
            return Theme.SYSTEM;
        }
    }

    /// Saves the theme.
    ///
    /// @param theme the theme to save
    public void setTheme(final Theme theme) {
        this.prefs.put(KEY_THEME, theme.name());
    }

    /// Returns the saved window bounds.
    ///
    /// @return the saved window bounds, or `null` if none were saved yet
    public WindowBounds getWindowBounds() {
        final var width = this.prefs.getDouble(KEY_WIDTH, -1);
        final var height = this.prefs.getDouble(KEY_HEIGHT, -1);
        if (width <= 0 || height <= 0) {
            return null;
        }
        return new WindowBounds(this.prefs.getDouble(KEY_X, Double.NaN), this.prefs.getDouble(KEY_Y, Double.NaN),
                width, height, this.prefs.getBoolean(KEY_MAXIMIZED, false));
    }

    /// Saves the window bounds.
    ///
    /// @param bounds the bounds of the non-maximized window and whether it is maximized
    public void setWindowBounds(final WindowBounds bounds) {
        this.prefs.putDouble(KEY_X, bounds.x());
        this.prefs.putDouble(KEY_Y, bounds.y());
        this.prefs.putDouble(KEY_WIDTH, bounds.width());
        this.prefs.putDouble(KEY_HEIGHT, bounds.height());
        this.prefs.putBoolean(KEY_MAXIMIZED, bounds.maximized());
    }

    /// Returns the key of the last visited page.
    ///
    /// @return the destination key, or `null` if none was saved
    public String getLastDestination() {
        return this.prefs.get(KEY_LAST_DESTINATION, null);
    }

    /// Saves the last visited page.
    ///
    /// @param key the key of the destination, see `Destination#key()`
    public void setLastDestination(final String key) {
        this.prefs.put(KEY_LAST_DESTINATION, key);
    }

    /// Writes the settings to the backing store; failures are logged and otherwise ignored.
    public void flush() {
        try {
            this.prefs.flush();
        } catch (final BackingStoreException e) {
            System.getLogger(AppSettings.class.getName())
                    .log(System.Logger.Level.WARNING, "Could not store settings", e);
        }
    }

    /// Position and size of the main window.
    ///
    /// @param x         the x coordinate, `NaN` if unknown
    /// @param y         the y coordinate, `NaN` if unknown
    /// @param width     the width
    /// @param height    the height
    /// @param maximized whether the window is maximized
    public record WindowBounds(double x, double y, double width, double height, boolean maximized) {
    }
}
