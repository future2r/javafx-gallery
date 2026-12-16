package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.theme.Theme;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.application.ColorScheme;
import javafx.collections.ListChangeListener;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks that scenes and open dialogs follow the selected theme.
class ThemeManagerTest {

    @BeforeEach
    void startWithTheLightTheme() throws Exception {
        select(Theme.LIGHT);
    }

    @AfterEach
    void resetTheme() throws Exception {
        select(Theme.SYSTEM);
    }

    @Test
    void managedSceneFollowsTheTheme() throws Exception {
        FxThread.call(() -> {
            final var scene = new Scene(new Group());
            scene.getStylesheets().add("data:text/css,");
            ThemeManager.get().manage(scene);
            // without gallery.css, JavaFX could not resolve the looked-up colors in between
            scene.getStylesheets().addListener((ListChangeListener<String>) change ->
                    assertTrue(change.getList().getFirst().endsWith("/gallery.css")));
            assertStylesheets(scene.getStylesheets(), "gallery.css", "data:text/css,");
            assertEquals(ColorScheme.LIGHT, scene.getPreferences().getColorScheme());

            ThemeManager.get().setTheme(Theme.DARK);
            assertStylesheets(scene.getStylesheets(), "gallery.css", "dark.css", "data:text/css,");
            assertEquals(ColorScheme.DARK, scene.getPreferences().getColorScheme());

            ThemeManager.get().setTheme(Theme.LIGHT);
            assertStylesheets(scene.getStylesheets(), "gallery.css", "data:text/css,");
            return null;
        });
    }

    @Test
    void dialogFollowsTheThemeUntilItIsClosed() throws Exception {
        FxThread.call(() -> {
            final var dialog = new Dialog<ButtonType>();
            final var pane = dialog.getDialogPane();
            pane.getButtonTypes().add(ButtonType.OK);
            ThemeManager.get().style(dialog);
            assertStylesheets(pane.getStylesheets(), "gallery.css");
            assertEquals(ColorScheme.LIGHT, pane.getScene().getPreferences().getColorScheme());

            dialog.show();
            ThemeManager.get().setTheme(Theme.DARK);
            assertStylesheets(pane.getStylesheets(), "gallery.css", "dark.css");
            assertEquals(ColorScheme.DARK, pane.getScene().getPreferences().getColorScheme());

            dialog.close();
            ThemeManager.get().setTheme(Theme.LIGHT);
            assertStylesheets(pane.getStylesheets(), "gallery.css", "dark.css");
            return null;
        });
    }

    private static void select(final Theme theme) throws Exception {
        FxThread.call(() -> {
            ThemeManager.get().setTheme(theme);
            return null;
        });
    }

    private static void assertStylesheets(final List<String> actual, final String... names) {
        assertEquals(List.of(names), actual.stream()
                .map(url -> url.startsWith("data:") ? url : url.substring(url.lastIndexOf('/') + 1))
                .toList());
    }
}
