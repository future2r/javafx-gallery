package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;
import name.ulbricht.javafx.gallery.shell.Disposable;
import name.ulbricht.javafx.gallery.shell.Navigator;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertTrue;

/// Base class of the tests that load a page of the catalog, change its controls and check how its examples react, with
/// the state that the page shows right after loading as starting point.
abstract class PageTest {

    private static Navigator navigator;

    private Navigator.LoadedView loaded;
    private ScrollPane scroller;

    @BeforeAll
    static void createNavigator() throws Exception {
        // like the application, before the controls and pages keep texts in the language of the system
        Locale.setDefault(Locale.US);
        navigator = FxThread.call(() -> new Navigator(_ -> { }));
    }

    @AfterEach
    void disposePage() throws Exception {
        FxThread.run(() -> {
            if (this.loaded != null && this.loaded.controller() instanceof final Disposable disposable) {
                disposable.dispose();
            }
        });
    }

    /// Loads a page and runs an action with it on the JavaFX application thread.
    void onPage(final String id, final FxThread.Action action) throws Exception {
        FxThread.run(() -> {
            load(id);
            action.run();
        });
    }

    void load(final String id) {
        this.loaded = navigator.loadPage(GalleryCatalog.byId(id).orElseThrow());
        this.scroller = new ScrollPane(this.loaded.root());
        this.scroller.setFitToWidth(true);
        new Scene(this.scroller, 1100, 800);
        layout();
    }

    /// Lays out the page, e.g. after a change of the data of a chart.
    void layout() {
        this.scroller.applyCss();
        this.scroller.layout();
    }

    void resize(final double width, final double height) {
        this.scroller.resize(width, height);
        layout();
    }

    Scene scene() {
        return this.scroller.getScene();
    }

    Object controller() {
        return this.loaded.controller();
    }

    /// Returns a node of the page by its ID.
    @SuppressWarnings("unchecked")
    <T extends Node> T node(final String id) {
        final var node = this.loaded.root().lookup("#" + id);
        assertTrue(node != null, "No node #" + id);
        return (T) node;
    }

    /// Returns the value of a field of the controller, e.g. a node that is not in the scene graph yet.
    @SuppressWarnings("unchecked")
    <T> T field(final String name) throws ReflectiveOperationException {
        final var field = this.loaded.controller().getClass().getDeclaredField(name);
        field.setAccessible(true);
        return (T) field.get(this.loaded.controller());
    }

    /// Fires the first button with a text.
    void fire(final String buttonText) {
        buttons(buttonText).getFirst().fire();
        this.loaded.root().layout();
    }

    List<Button> buttons(final String text) {
        return this.loaded.root().lookupAll(".button").stream()
                .filter(n -> n instanceof final Button b && b.getText().equals(text))
                .map(Button.class::cast)
                .toList();
    }

    /// Returns a future that completes when a value, the current one included, is as expected.
    static <T> CompletableFuture<T> becomes(final ObservableValue<T> observable, final Predicate<T> expected) {
        final var result = new CompletableFuture<T>();
        observable.subscribe(value -> {
            if (expected.test(value)) {
                result.complete(value);
            }
        });
        return result;
    }

    /// Counts the changes of a text from now on.
    static AtomicInteger countChanges(final Labeled labeled) {
        final var count = new AtomicInteger();
        labeled.textProperty().subscribe((_, _) -> count.incrementAndGet());
        return count;
    }
}
