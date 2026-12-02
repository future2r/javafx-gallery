package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.shell.Destination;
import name.ulbricht.javafx.gallery.shell.Navigator;
import name.ulbricht.javafx.gallery.theme.Theme;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.scene.Scene;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/// Renders the picture at the top of `README.md` without opening a window:
/// `mvnw test -Dtest=ReadmeScreenshotTest -Dscreenshot=docs/screenshot.png`.
///
/// The picture shows the whole window (navigation and the LineChart page) in the light theme, at the size the
/// application starts with. Like the other TestFX tests it needs a display.
@EnabledIfSystemProperty(named = "screenshot", matches = ".+")
class ReadmeScreenshotTest {

    /// The page shown in the picture, as a [Destination#key()].
    private static final String DESTINATION = "page:line-chart";

    @Test
    void renderReadmeScreenshot() throws Exception {
        final var file = Path.of(System.getProperty("screenshot")).toAbsolutePath();
        FxToolkit.registerPrimaryStage();
        final var image = WaitForAsyncUtils.asyncFx(() -> {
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
        }).get(60, TimeUnit.SECONDS);

        final var width = (int) image.getWidth();
        final var height = (int) image.getHeight();
        final var buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final var reader = image.getPixelReader();
        for (var y = 0; y < height; y++) {
            for (var x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        Files.createDirectories(file.getParent());
        ImageIO.write(buffered, "png", file.toFile());
    }
}
