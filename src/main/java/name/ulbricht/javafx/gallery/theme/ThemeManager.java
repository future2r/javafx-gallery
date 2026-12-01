package name.ulbricht.javafx.gallery.theme;

import javafx.application.Application;
import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Dialog;

import java.util.List;
import java.util.Objects;

/// Applies the Modena theme plus the gallery stylesheet, and – in dark mode – the Modena based dark overrides.
///
/// A single instance is shared application-wide ([#get()]), so that pages can style their dialogs.
public final class ThemeManager {

    private static final String GALLERY_CSS = stylesheet("gallery.css");
    private static final String DARK_CSS = stylesheet("dark.css");

    private static final ThemeManager INSTANCE = new ThemeManager();

    private final ObjectProperty<Theme> theme = new SimpleObjectProperty<>(this, "theme", Theme.SYSTEM);
    private final BooleanBinding dark;

    private ThemeManager() {
        Application.setUserAgentStylesheet(Application.STYLESHEET_MODENA);
        this.dark = Bindings.createBooleanBinding(
                () -> switch (Objects.requireNonNullElse(this.theme.get(), Theme.SYSTEM)) {
                    case LIGHT -> false;
                    case DARK -> true;
                    case SYSTEM -> Platform.getPreferences().getColorScheme() == ColorScheme.DARK;
                },
                this.theme, Platform.getPreferences().colorSchemeProperty());
    }

    /// Returns the theme manager of the application.
    ///
    /// @return the single instance
    public static ThemeManager get() {
        return INSTANCE;
    }

    /// The selected theme; [Theme#SYSTEM] follows the color scheme of the operating system.
    ///
    /// @return the theme property
    public ObjectProperty<Theme> themeProperty() {
        return this.theme;
    }

    public Theme getTheme() {
        return this.theme.get();
    }

    /// Selects a theme; all managed scenes are restyled.
    ///
    /// @param value the theme to select
    public void setTheme(final Theme value) {
        this.theme.set(value);
    }

    /// Whether the effective theme is dark.
    ///
    /// @return a binding that is `true` if the effective theme is dark
    public BooleanBinding darkProperty() {
        return this.dark;
    }

    /// Returns whether the effective theme is dark.
    ///
    /// @return `true` if the effective theme is dark
    public boolean isDark() {
        return this.dark.get();
    }

    /// Styles a scene now and keeps it in sync with future theme changes.
    ///
    /// @param scene the scene to style
    public void manage(final Scene scene) {
        apply(scene.getStylesheets());
        scene.getPreferences().setColorScheme(isDark() ? ColorScheme.DARK : ColorScheme.LIGHT);
        this.dark.subscribe((_, newValue) -> {
            apply(scene.getStylesheets());
            scene.getPreferences().setColorScheme(newValue ? ColorScheme.DARK : ColorScheme.LIGHT);
        });
    }

    /// Styles a parent (e.g. a dialog pane) with the current theme.
    ///
    /// @param parent the parent to style
    public void style(final Parent parent) {
        apply(parent.getStylesheets());
    }

    /// Styles a dialog with the current theme.
    ///
    /// @param dialog the dialog to style
    public void style(final Dialog<?> dialog) {
        style(dialog.getDialogPane());
    }

    private void apply(final ObservableList<String> stylesheets) {
        stylesheets.removeAll(GALLERY_CSS, DARK_CSS);
        stylesheets.addAll(0, isDark() ? List.of(GALLERY_CSS, DARK_CSS) : List.of(GALLERY_CSS));
    }

    private static String stylesheet(final String name) {
        final var url = ThemeManager.class.getResource("/name/ulbricht/javafx/gallery/css/" + name);
        return Objects.requireNonNull(url, "Missing stylesheet " + name).toExternalForm();
    }
}
