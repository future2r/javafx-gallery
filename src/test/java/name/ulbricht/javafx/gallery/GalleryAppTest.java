package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.settings.AppSettings;
import name.ulbricht.javafx.gallery.settings.AppSettings.WindowBounds;
import name.ulbricht.javafx.gallery.shell.AboutDialog;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.prefs.Preferences;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Starts and stops the application and checks what it restores from the settings and stores in them.
class GalleryAppTest {

    private final AppSettings settings = new AppSettings();
    private GalleryApp app;
    private Stage stage;

    @BeforeEach
    @AfterEach
    void clearSettings() throws Exception {
        Preferences.userRoot().node("name/ulbricht/javafx-gallery").clear();
    }

    @Test
    void windowAndPageAreRestored() throws Exception {
        final var bounds = new WindowBounds(40, 30, 900, 600, false);
        this.settings.setWindowBounds(bounds);
        this.settings.setLastDestination("page:slider");
        start();
        assertEquals(bounds, stageBounds());
        assertEquals("Slider", FxThread.call(() ->
                ((Label) this.stage.getScene().getRoot().lookup("#pageTitle")).getText()));
        stop();
        assertEquals(bounds, this.settings.getWindowBounds());
        assertEquals("page:slider", this.settings.getLastDestination());
    }

    @Test
    void windowOutsideOfAllScreensIsCentered() throws Exception {
        this.settings.setWindowBounds(new WindowBounds(-30000, -30000, 900, 600, false));
        start();
        final var bounds = stageBounds();
        assertTrue(bounds.x() > -900 && bounds.y() > -600, bounds.toString());
        assertEquals(900, bounds.width());
        stop();
    }

    @Test
    void boundsOfTheNormalWindowSurviveAMaximizedSession() throws Exception {
        final var bounds = new WindowBounds(40, 30, 900, 600, true);
        this.settings.setWindowBounds(bounds);
        start();
        assertTrue(stageBounds().maximized());
        stop();
        assertEquals(bounds, this.settings.getWindowBounds());
    }

    @Test
    void fullScreenBoundsAreNotStored() throws Exception {
        final var bounds = new WindowBounds(40, 30, 900, 600, false);
        this.settings.setWindowBounds(bounds);
        start();
        FxThread.run(() -> this.stage.setFullScreen(true));
        assertFalse(stageBounds().equals(bounds), "The window did not change");
        stop();
        assertEquals(bounds, this.settings.getWindowBounds());
    }

    @Test
    void shortcutsFocusTheSearchField() throws Exception {
        start();
        FxThread.run(() -> {
            final var scene = this.stage.getScene();
            final var search = scene.getRoot().lookup("#searchField");
            for (final var code : List.of(KeyCode.F, KeyCode.E)) {
                scene.getRoot().lookup("#navTree").requestFocus();
                assertFalse(search.isFocused());
                press(scene, code, KeyCode.SHORTCUT);
                assertTrue(search.isFocused(), code.toString());
            }
        });
        stop();
    }

    @Test
    void altLeftAndTheBackButtonOfTheMouseGoBack() throws Exception {
        start();
        FxThread.run(() -> {
            final var scene = this.stage.getScene();
            final var title = (Label) scene.getRoot().lookup("#pageTitle");
            final var home = title.getText();
            final var settings = (Button) scene.getRoot().lookup("#settingsButton");
            settings.fire();
            assertEquals("Settings", title.getText());
            press(scene, KeyCode.LEFT, KeyCode.ALT);
            assertEquals(home, title.getText());

            settings.fire();
            Event.fireEvent(scene.getRoot(), new MouseEvent(MouseEvent.MOUSE_RELEASED, 0, 0, 0, 0, MouseButton.BACK, 1,
                    false, false, false, false, false, false, false, false, false, false, null));
            assertEquals(home, title.getText());
        });
        stop();
    }

    @Test
    void f1ShowsTheAboutDialogUntilItIsClosed() throws Exception {
        start();
        FxThread.run(() -> {
            final var dialogStage = showAboutDialog();
            assertEquals(this.stage, dialogStage.getOwner());
            assertEquals(Modality.APPLICATION_MODAL, dialogStage.getModality());

            final var pane = (DialogPane) dialogStage.getScene().getRoot();
            assertEquals(List.of(ButtonType.CLOSE), pane.getButtonTypes());
            ((Button) pane.lookupButton(ButtonType.CLOSE)).fire();
            assertFalse(dialogStage.isShowing());
        });
        stop();
    }

    @Test
    void aboutDialogShowsTheVersions() throws Exception {
        start();
        FxThread.run(() -> {
            final var dialogStage = showAboutDialog();
            final var pane = (DialogPane) dialogStage.getScene().getRoot();
            assertEquals("JavaFX Gallery", ((Label) pane.lookup(".about-name")).getText());
            final var version = ((Label) pane.lookup("#version")).getText();
            assertTrue(version.startsWith("Version ") || version.equals("Development version"), version);
            assertTrue(((Label) pane.lookup("#javaVersion")).getText().contains(Runtime.version().toString()));
            assertFalse(((Label) pane.lookup("#javafxVersion")).getText().isBlank());
            assertTrue(((Label) pane.lookup("#operatingSystem")).getText()
                    .startsWith(System.getProperty("os.name") + " "));
            final var icon = ((ImageView) pane.lookup(".image-view")).getImage();
            assertTrue(icon != null && !icon.isError() && icon.getWidth() > 0, "About icon not loaded");
            dialogStage.close();
        });
        stop();
    }

    /// Presses F1 and returns the only open About dialog.
    private Stage showAboutDialog() {
        final var scene = this.stage.getScene();
        scene.getRoot().lookup("#navTree").requestFocus();
        press(scene, KeyCode.F1);

        final var dialogs = Window.getWindows().stream()
                .filter(window -> window instanceof final Stage dialogStage
                        && AboutDialog.TITLE.equals(dialogStage.getTitle()))
                .map(Stage.class::cast)
                .toList();
        assertEquals(1, dialogs.size());
        return dialogs.getFirst();
    }

    /// Presses a key while [KeyCode#SHORTCUT] (Ctrl, or Command on macOS) or [KeyCode#ALT] are held down.
    private static void press(final Scene scene, final KeyCode code, final KeyCode... modifiers) {
        final var held = List.of(modifiers);
        final var mac = System.getProperty("os.name").startsWith("Mac");
        final var control = held.contains(KeyCode.SHORTCUT) && !mac;
        final var command = held.contains(KeyCode.SHORTCUT) && mac;
        final var alt = held.contains(KeyCode.ALT);
        Event.fireEvent(scene.getFocusOwner(), new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, control, alt,
                command));
    }

    private void start() throws Exception {
        FxThread.run(() -> {
            this.app = new GalleryApp();
            this.stage = new Stage();
            this.app.start(this.stage);
        });
    }

    private void stop() throws Exception {
        FxThread.run(() -> {
            this.stage.close();
            this.app.stop();
        });
    }

    private WindowBounds stageBounds() throws Exception {
        return FxThread.call(() -> new WindowBounds(this.stage.getX(), this.stage.getY(), this.stage.getWidth(),
                this.stage.getHeight(), this.stage.isMaximized()));
    }
}
