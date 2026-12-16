package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.shell.Destination;
import name.ulbricht.javafx.gallery.shell.Navigator;
import name.ulbricht.javafx.gallery.theme.Theme;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.scene.Scene;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Path;

/// Renders the picture at the top of `README.md` without opening a window:
/// `mvnw test -Dtest=ReadmeScreenshotTest -Dscreenshot=docs/screenshot.png`.
///
/// The picture shows the whole window (navigation and the LineChart page) in the light theme, at the size the
/// application starts with.
@EnabledIfSystemProperty(named = "screenshot", matches = ".+")
class ReadmeScreenshotTest {

    /// The page shown in the picture, as a [Destination#key()].
    private static final String DESTINATION = "page:line-chart";

    @Test
    void renderReadmeScreenshot() throws Exception {
        final var file = Path.of(System.getProperty("screenshot")).toAbsolutePath();
        final var image = FxThread.call(() -> {
            final var navigator = new Navigator(_ -> { });
            final var shell = navigator.loadFxml(GalleryApp.class.getResource("shell/Shell.fxml"));
            final var scene = new Scene(shell.root(), 1280, 820);
            final var themes = ThemeManager.get();
            themes.setTheme(Theme.LIGHT);
            themes.manage(scene);
            navigator.navigate(Destination.fromKey(DESTINATION).orElseThrow());
            shell.root().applyCss();
            shell.root().layout();
            final var snapshot = scene.snapshot(null);
            navigator.disposeCurrent();
            return snapshot;
        });
        PngFiles.write(image, file);
    }
}
