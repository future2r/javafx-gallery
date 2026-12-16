package name.ulbricht.javafx.gallery.theme;

import javafx.application.Application;
import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogEvent;

import java.util.ArrayList;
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

    /// Returns whether the effective theme is dark.
    ///
    /// @return `true` if the effective theme is dark
    public boolean isDark() {
        return this.dark.get();
    }

    /// Whether the effective theme is dark.
    ///
    /// @return the observable value
    public ObservableValue<Boolean> darkProperty() {
        return this.dark;
    }

    /// Styles a scene now and keeps it in sync with future theme changes.
    ///
    /// @param scene the scene to style
    public void manage(final Scene scene) {
        this.dark.subscribe(_ -> {
            apply(scene.getStylesheets());
            applyColorScheme(scene);
        });
    }

    /// Styles a parent (e.g. a dialog pane) with the current theme.
    ///
    /// @param parent the parent to style
    public void style(final Parent parent) {
        apply(parent.getStylesheets());
    }

    /// Styles a dialog and keeps it in sync with theme changes until it is closed; a non-modal dialog may stay open
    /// while the user selects another theme.
    ///
    /// @param dialog the dialog to style
    public void style(final Dialog<?> dialog) {
        final var pane = dialog.getDialogPane();
        final var subscription = this.dark.subscribe(_ -> {
            style(pane);
            applyColorScheme(pane.getScene());
        });
        dialog.addEventHandler(DialogEvent.DIALOG_HIDDEN, _ -> subscription.unsubscribe());
    }

    private void apply(final ObservableList<String> stylesheets) {
        final var themed = new ArrayList<String>(isDark() ? List.of(GALLERY_CSS, DARK_CSS) : List.of(GALLERY_CSS));
        stylesheets.stream().filter(url -> !url.equals(GALLERY_CSS) && !url.equals(DARK_CSS)).forEach(themed::add);
        // in one step, so that the looked-up colors of the gallery are never missing
        stylesheets.setAll(themed);
    }

    private void applyColorScheme(final Scene scene) {
        scene.getPreferences().setColorScheme(isDark() ? ColorScheme.DARK : ColorScheme.LIGHT);
    }

    private static String stylesheet(final String name) {
        final var url = ThemeManager.class.getResource("/name/ulbricht/javafx/gallery/css/" + name);
        return Objects.requireNonNull(url, "Missing stylesheet " + name).toExternalForm();
    }
}
