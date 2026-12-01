package name.ulbricht.javafx.gallery.theme;

/// The theme options offered on the settings page.
public enum Theme {
    /// Always use the light theme.
    LIGHT("Light"),
    /// Always use the dark theme.
    DARK("Dark"),
    /// Follow the light or dark setting of the operating system.
    SYSTEM("Use system setting");

    private final String displayName;

    Theme(final String displayName) {
        this.displayName = displayName;
    }

    /// Returns the name shown on the settings page.
    ///
    /// @return the display name
    public String getDisplayName() {
        return this.displayName;
    }
}
