package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.catalog.Category;
import name.ulbricht.javafx.gallery.catalog.ControlPage;
import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;
import name.ulbricht.javafx.gallery.shell.DemoPage;
import name.ulbricht.javafx.gallery.shell.Destination;
import name.ulbricht.javafx.gallery.shell.Disposable;
import name.ulbricht.javafx.gallery.shell.Navigator;
import name.ulbricht.javafx.gallery.theme.Theme;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.paint.Color;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.WritableImage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;

import javax.imageio.ImageIO;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/// Loads every page of the catalog and checks that FXML, controller and CSS work together.
///
/// With `-Dgallery.snapshots=<dir>` every page is additionally rendered to a PNG file in the light and the dark
/// theme, which is handy for a visual review.
class PageSmokeTest {

    private static final String SNAPSHOT_DIR = System.getProperty("gallery.snapshots");

    private static Navigator navigator;

    @BeforeAll
    static void startToolkit() throws Exception {
        // CI runs without a display (and there is no headless JavaFX platform for this version): skip there
        assumeFalse(GraphicsEnvironment.isHeadless(), "No display available");
        FxToolkit.registerPrimaryStage();
        navigator = new Navigator(_ -> { });
    }

    static Stream<String> pageIds() {
        return GalleryCatalog.all().stream().map(ControlPage::id);
    }

    @Test
    void catalogIsConsistent() {
        final var ids = new HashSet<String>();
        final var fxmls = new HashSet<String>();
        for (final var page : GalleryCatalog.all()) {
            assertTrue(ids.add(page.id()), "Duplicate id " + page.id());
            assertTrue(fxmls.add(page.fxml()), "Duplicate FXML " + page.fxml());
            assertNotNull(getClass().getResource(page.fxmlResource()), "Missing " + page.fxmlResource());
        }
        for (final var category : Category.values()) {
            assertTrue(!GalleryCatalog.byCategory(category).isEmpty(), "Empty category " + category);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("pageIds")
    void pageLoads(final String id) throws Exception {
        final var page = GalleryCatalog.byId(id).orElseThrow();
        final var view = onFx(() -> {
            final var loaded = navigator.loadPage(page);
            final var scene = render(loaded.root());
            if (SNAPSHOT_DIR != null) {
                snapshot(scene, id);
            }
            if (loaded.controller() instanceof Disposable disposable) {
                disposable.dispose();
            }
            return loaded;
        });
        final var demoPage = assertInstanceOf(DemoPage.class, view.root());
        assertEquals(page, demoPage.getPage());
        assertNotNull(view.controller(), "No controller for " + page.fxml());
        assertTrue(demoPage.getChildren().size() > 1, "Page " + id + " has no examples");
    }

    @ParameterizedTest
    @EnumSource(Theme.class)
    void navigationWorksInEveryTheme(final Theme theme) throws Exception {
        onFx(() -> {
            ThemeManager.get().setTheme(theme);
            final var destinations = Stream.<Destination>concat(
                    Stream.of(new Destination.Home(), new Destination.Settings()),
                    Stream.of(Category.values()).map(Destination.CategoryOverview::new)).toList();
            for (final var destination : destinations) {
                navigator.navigate(destination);
                final var scene = render((Parent) navigator.viewProperty().get());
                if (SNAPSHOT_DIR != null && theme != Theme.SYSTEM) {
                    snapshot(scene, "_" + destination.key().replace(':', '-'));
                }
            }
            navigator.goBack();
            assertEquals(destinations.get(destinations.size() - 2), navigator.getCurrent());
            navigator.disposeCurrent();
            return null;
        });
    }

    @Test
    void shellRendersAfterThemeSwitch() throws Exception {
        onFx(() -> {
            final var shellNavigator = new Navigator(_ -> { });
            final var shell = shellNavigator.loadFxml(
                    GalleryApp.class.getResource("shell/Shell.fxml"));
            final var scene = new Scene(shell.root(), 1100, 700);
            final var themes = ThemeManager.get();
            themes.manage(scene);
            shellNavigator.navigate(new Destination.CategoryOverview(Category.LAYOUT));
            for (final var theme : List.of(Theme.DARK, Theme.LIGHT, Theme.DARK)) {
                themes.setTheme(theme);
                shell.root().applyCss();
                shell.root().layout();
                if (SNAPSHOT_DIR != null) {
                    write(scene.snapshot(null), Path.of(SNAPSHOT_DIR, "shell", "after-" + theme.name().toLowerCase()
                            + "-" + System.nanoTime() + ".png"));
                }
            }
            shellNavigator.disposeCurrent();
            final var icons = name.ulbricht.javafx.gallery.shell.AppIcons.images();
            assertEquals(name.ulbricht.javafx.gallery.shell.AppIcons.SIZES.size(), icons.size());
            icons.forEach(icon -> assertTrue(!icon.isError() && icon.getWidth() > 0,
                    "Icon not loaded: " + icon.getUrl()));
            return null;
        });
    }

    private static Scene render(final Parent root) {
        final var sceneRoot = root instanceof ScrollPane ? root : new ScrollPane(root);
        if (sceneRoot instanceof ScrollPane scrollPane) {
            scrollPane.setFitToWidth(true);
        }
        final var scene = new Scene(sceneRoot, 1100, 800);
        ThemeManager.get().manage(scene);
        sceneRoot.applyCss();
        sceneRoot.layout();
        return scene;
    }

    /// Renders the full height of the page (not only the viewport) in light and dark.
    private static void snapshot(final Scene scene, final String name) {
        final var scroller = (ScrollPane) scene.getRoot();
        final var content = (Parent) scroller.getContent();
        final var themes = ThemeManager.get();
        final var previous = themes.getTheme();
        for (final var theme : List.of(Theme.LIGHT, Theme.DARK)) {
            themes.setTheme(theme);
            content.applyCss();
            content.layout();
            final var parameters = new SnapshotParameters();
            parameters.setFill(theme == Theme.DARK ? Color.web("#202124") : Color.web("#f4f4f4"));
            final var image = content.snapshot(parameters, null);
            write(image, Path.of(SNAPSHOT_DIR, theme.name().toLowerCase(), name + ".png"));
        }
        themes.setTheme(previous);
    }

    private static void write(final WritableImage image, final Path file) {
        final var width = (int) image.getWidth();
        final var height = (int) image.getHeight();
        final var buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        final var reader = image.getPixelReader();
        for (var y = 0; y < height; y++) {
            for (var x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        try {
            Files.createDirectories(file.getParent());
            ImageIO.write(buffered, "png", file.toFile());
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static <T> T onFx(final java.util.concurrent.Callable<T> action) throws Exception {
        return WaitForAsyncUtils.asyncFx(action).get(60, TimeUnit.SECONDS);
    }
}
