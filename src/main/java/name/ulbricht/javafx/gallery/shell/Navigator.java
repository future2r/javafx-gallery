package name.ulbricht.javafx.gallery.shell;

import name.ulbricht.javafx.gallery.catalog.ControlPage;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.function.Consumer;

/// Loads the views of the gallery and keeps the navigation history for the back button.
public final class Navigator {

    private static final String SHELL_ROOT = "/name/ulbricht/javafx/gallery/shell/";

    private final Consumer<String> linkOpener;
    private final Deque<Destination> history = new ArrayDeque<>();
    private final ReadOnlyObjectWrapper<Destination> current = new ReadOnlyObjectWrapper<>(this, "current");
    private final ReadOnlyObjectWrapper<Node> view = new ReadOnlyObjectWrapper<>(this, "view");
    private final ReadOnlyBooleanWrapper canGoBack = new ReadOnlyBooleanWrapper(this, "canGoBack");
    private Object currentController;

    /// Creates a navigator without a current destination.
    ///
    /// @param linkOpener opens external links (e.g. the API documentation) in the browser
    public Navigator(final Consumer<String> linkOpener) {
        this.linkOpener = Objects.requireNonNull(linkOpener);
    }

    /// The destination currently shown.
    ///
    /// @return the current destination property
    public ReadOnlyObjectProperty<Destination> currentProperty() {
        return this.current.getReadOnlyProperty();
    }

    public Destination getCurrent() {
        return this.current.get();
    }

    /// The view of the current destination; the shell shows it in its content area.
    ///
    /// @return the view property
    public ReadOnlyObjectProperty<Node> viewProperty() {
        return this.view.getReadOnlyProperty();
    }

    /// Whether the history contains a destination to go back to.
    ///
    /// @return the can-go-back property
    public ReadOnlyBooleanProperty canGoBackProperty() {
        return this.canGoBack.getReadOnlyProperty();
    }

    /// Shows a destination and puts the current one on the history; does nothing if it is already shown.
    ///
    /// @param destination the destination to show
    public void navigate(final Destination destination) {
        Objects.requireNonNull(destination);
        if (destination.equals(this.current.get())) {
            return;
        }
        if (this.current.get() != null) {
            this.history.push(this.current.get());
        }
        show(destination);
    }

    /// Shows the previous destination of the history, if there is one.
    public void goBack() {
        if (!this.history.isEmpty()) {
            show(this.history.pop());
        }
    }

    /// Releases the resources of the current page, e.g. when the application stops.
    public void disposeCurrent() {
        if (this.currentController instanceof final Disposable disposable) {
            disposable.dispose();
        }
        this.currentController = null;
    }

    private void show(final Destination destination) {
        final var loaded = load(destination);
        disposeCurrent();
        this.currentController = loaded.controller();

        final var scroller = new ScrollPane(loaded.root());
        scroller.setFitToWidth(true);
        scroller.getStyleClass().add("page-scroller");

        this.view.set(scroller);
        this.current.set(destination);
        this.canGoBack.set(!this.history.isEmpty());
    }

    /// Loads the view of a destination without navigating to it.
    ///
    /// @param destination the destination to load
    /// @return the loaded view and its controller
    public LoadedView load(final Destination destination) {
        return switch (destination) {
            case Destination.Home _ -> loadFxml(resource(SHELL_ROOT + "Home.fxml"));
            case Destination.Settings _ -> loadFxml(resource(SHELL_ROOT + "Settings.fxml"));
            case Destination.CategoryOverview overview -> {
                final var loaded = loadFxml(resource(SHELL_ROOT + "Category.fxml"));
                ((CategoryController) loaded.controller()).setCategory(overview.category());
                yield loaded;
            }
            case Destination.Demo demo -> loadPage(demo.page());
        };
    }

    /// Loads a demo page and fills its header from the catalog entry.
    ///
    /// @param page the catalog entry of the page
    /// @return the loaded page and its controller
    public LoadedView loadPage(final ControlPage page) {
        final var loaded = loadFxml(resource(page.fxmlResource()));
        if (!(loaded.root() instanceof final DemoPage demoPage)) {
            throw new IllegalStateException(page.fxmlResource() + " must use DemoPage as root element");
        }
        demoPage.setPage(page, this.linkOpener);
        return loaded;
    }

    /// Loads an FXML file; controllers may declare a constructor taking this navigator.
    ///
    /// @param location the FXML file
    /// @return the loaded root node and its controller
    public LoadedView loadFxml(final URL location) {
        final var loader = new FXMLLoader(location);
        loader.setControllerFactory(this::createController);
        try {
            final Parent root = loader.load();
            return new LoadedView(root, loader.getController());
        } catch (final IOException e) {
            throw new UncheckedIOException("Could not load " + location, e);
        }
    }

    private Object createController(final Class<?> type) {
        try {
            for (final var constructor : type.getConstructors()) {
                final var params = constructor.getParameterTypes();
                if (params.length == 1 && params[0] == Navigator.class) {
                    return constructor.newInstance(this);
                }
            }
            return type.getConstructor().newInstance();
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create controller " + type.getName(), e);
        }
    }

    private static URL resource(final String path) {
        return Objects.requireNonNull(Navigator.class.getResource(path), "Missing resource " + path);
    }

    /// A loaded FXML view and its controller.
    ///
    /// @param root       the root node of the view
    /// @param controller the controller of the view, may be `null`
    public record LoadedView(Parent root, Object controller) {
    }
}
