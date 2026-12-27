package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.settings.AppSettings;
import name.ulbricht.javafx.gallery.shell.AboutDialog;
import name.ulbricht.javafx.gallery.shell.AppIcons;
import name.ulbricht.javafx.gallery.shell.Destination;
import name.ulbricht.javafx.gallery.shell.Navigator;
import name.ulbricht.javafx.gallery.shell.ShellController;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.Objects;

/// The JavaFX Gallery application.
public class GalleryApp extends Application {

    static {
        // The gallery's UI language is English; keep control texts (dialog buttons, color names,
        // number formats) consistent with it regardless of the operating system locale.
        Locale.setDefault(Locale.US);
    }

    private static final double DEFAULT_WIDTH = 1280;
    private static final double DEFAULT_HEIGHT = 820;

    private final AppSettings settings = new AppSettings();
    private Navigator navigator;
    private Stage stage;
    private AppSettings.WindowBounds normalBounds;

    /// Creates the application; called by the JavaFX launcher.
    public GalleryApp() {
        // the stage is set up in start()
    }

    @Override
    public void start(final Stage stage) {
        this.stage = stage;

        final var themes = ThemeManager.get();
        themes.setTheme(this.settings.getTheme());
        themes.themeProperty().subscribe((_, newTheme) -> this.settings.setTheme(newTheme));

        this.navigator = new Navigator(url -> getHostServices().showDocument(url));
        final var shell = this.navigator.loadFxml(
                Objects.requireNonNull(getClass().getResource("shell/Shell.fxml")));
        final var shellController = (ShellController) shell.controller();

        final var scene = new Scene(shell.root(), DEFAULT_WIDTH, DEFAULT_HEIGHT);
        themes.manage(scene);
        installShortcuts(scene, shellController);

        this.navigator.currentProperty().subscribe((_, destination) ->
                this.settings.setLastDestination(destination.key()));
        this.navigator.navigate(Destination.fromKey(this.settings.getLastDestination())
                .orElseGet(Destination.Home::new));

        stage.setTitle("JavaFX Gallery");
        AppIcons.apply(stage);
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.setScene(scene);
        restoreBounds();
        stage.show();
    }

    @Override
    public void stop() {
        if (this.navigator != null) {
            this.navigator.disposeCurrent();
        }
        if (this.stage != null) {
            storeBounds();
        }
        this.settings.flush();
    }

    private void installShortcuts(final Scene scene, final ShellController shellController) {
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.LEFT, KeyCombination.ALT_DOWN),
                this.navigator::goBack);
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.F, KeyCombination.SHORTCUT_DOWN),
                shellController::focusSearch);
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.E, KeyCombination.SHORTCUT_DOWN),
                shellController::focusSearch);
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.F1), () -> AboutDialog.create(this.stage).show());
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            if (event.getButton() == MouseButton.BACK) {
                this.navigator.goBack();
                event.consume();
            }
        });
    }

    private void restoreBounds() {
        final var bounds = this.settings.getWindowBounds();
        if (bounds == null) {
            this.stage.setWidth(DEFAULT_WIDTH);
            this.stage.setHeight(DEFAULT_HEIGHT);
            this.stage.centerOnScreen();
        } else {
            this.stage.setWidth(bounds.width());
            this.stage.setHeight(bounds.height());
            if (isOnAnyScreen(bounds)) {
                this.stage.setX(bounds.x());
                this.stage.setY(bounds.y());
            } else {
                this.stage.centerOnScreen();
            }
            this.stage.setMaximized(bounds.maximized());
        }
        trackNormalBounds();
    }

    private static boolean isOnAnyScreen(final AppSettings.WindowBounds bounds) {
        return !Double.isNaN(bounds.x()) && !Screen.getScreensForRectangle(
                new Rectangle2D(bounds.x(), bounds.y(), bounds.width(), bounds.height())).isEmpty();
    }

    /// Remembers the bounds of the non-maximized window, so that they survive a maximized or full screen session.
    private void trackNormalBounds() {
        this.normalBounds = currentBounds();
        final Runnable track = () -> {
            if (!this.stage.isMaximized() && !this.stage.isIconified() && !this.stage.isFullScreen()) {
                this.normalBounds = currentBounds();
            }
        };
        this.stage.xProperty().subscribe(track);
        this.stage.yProperty().subscribe(track);
        this.stage.widthProperty().subscribe(track);
        this.stage.heightProperty().subscribe(track);
    }

    private void storeBounds() {
        final var bounds = this.normalBounds;
        if (bounds != null) {
            this.settings.setWindowBounds(new AppSettings.WindowBounds(bounds.x(), bounds.y(), bounds.width(),
                    bounds.height(), this.stage.isMaximized()));
        }
    }

    private AppSettings.WindowBounds currentBounds() {
        return new AppSettings.WindowBounds(this.stage.getX(), this.stage.getY(), this.stage.getWidth(),
                this.stage.getHeight(), false);
    }
}
