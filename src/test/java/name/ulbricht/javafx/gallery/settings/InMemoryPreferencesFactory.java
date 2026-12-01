package name.ulbricht.javafx.gallery.settings;

import java.util.prefs.Preferences;
import java.util.prefs.PreferencesFactory;

/// A [PreferencesFactory] that returns in-memory preference trees, so that tests never touch the real user
/// preferences. Activated via the system property `java.util.prefs.PreferencesFactory` (`test.jvm.options`).
public final class InMemoryPreferencesFactory implements PreferencesFactory {

    private static final Preferences USER_ROOT = new InMemoryPreferences(null, "");
    private static final Preferences SYSTEM_ROOT = new InMemoryPreferences(null, "");

    /// Creates the factory; called by [Preferences].
    public InMemoryPreferencesFactory() {
        // the roots are shared
    }

    @Override
    public Preferences userRoot() {
        return USER_ROOT;
    }

    @Override
    public Preferences systemRoot() {
        return SYSTEM_ROOT;
    }
}
