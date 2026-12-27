package name.ulbricht.javafx.gallery.shell;

import name.ulbricht.javafx.gallery.catalog.Category;
import name.ulbricht.javafx.gallery.catalog.ControlPage;
import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;

import java.util.List;

/// Controller of the main window: navigation tree with search, back button, settings and content area.
public class ShellController {

    private final Navigator navigator;

    @FXML
    private Button backButton;
    @FXML
    private Label pageTitle;
    @FXML
    private TextField searchField;
    @FXML
    private TreeView<Destination> navTree;
    @FXML
    private Button settingsButton;
    @FXML
    private StackPane contentHost;

    private boolean syncingSelection;

    /// Creates the controller.
    ///
    /// @param navigator the navigator that provides the content and the history
    public ShellController(final Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {
        initButtons();
        initNavTree();
        initSearchField();
        followNavigator();
    }

    private void initButtons() {
        this.backButton.setGraphic(Icons.create(Icons.BACK, 14));
        this.backButton.disableProperty().bind(this.navigator.canGoBackProperty().not());
        this.settingsButton.setGraphic(Icons.create(Icons.SETTINGS, 16));
    }

    private void initNavTree() {
        this.navTree.setCellFactory(_ -> new NavCell());
        final var root = new TreeItem<Destination>();
        // Added before the tree adds its own handler, which selects a collapsed category if it contains the selected
        // page and so would leave the page.
        root.addEventHandler(TreeItem.<Destination>branchCollapsedEvent(), event -> {
            final var selected = this.navTree.getSelectionModel().getSelectedItem();
            if (selected != null && selected.getParent() == event.getTreeItem()) {
                this.navTree.getSelectionModel().clearSelection();
            }
        });
        this.navTree.setRoot(root);
        this.navTree.setShowRoot(false);
        rebuildTree("");

        this.navTree.getSelectionModel().selectedItemProperty().subscribe((_, newItem) -> {
            if (!this.syncingSelection && newItem != null && newItem.getValue() != null) {
                this.navigator.navigate(newItem.getValue());
            }
        });
    }

    private void initSearchField() {
        this.searchField.textProperty().subscribe((_, newText) -> rebuildTree(newText));
        this.searchField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                openFirstMatch();
                // keep it from the default button of the page
                event.consume();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                this.searchField.clear();
                event.consume();
            }
        });
    }

    private void followNavigator() {
        this.navigator.viewProperty().subscribe((_, newView) -> {
            if (newView == null) {
                this.contentHost.getChildren().clear();
            } else {
                this.contentHost.getChildren().setAll(newView);
            }
        });
        this.navigator.currentProperty().subscribe((_, destination) -> {
            this.pageTitle.setText(destination == null ? "" : destination.title());
            selectInTree(destination);
        });
    }

    @FXML
    private void goBack() {
        this.navigator.goBack();
    }

    @FXML
    private void openSettings() {
        this.navigator.navigate(new Destination.Settings());
    }

    /// Focuses the search field (bound to Ctrl+F / Ctrl+E by the application).
    public void focusSearch() {
        this.searchField.requestFocus();
        this.searchField.selectAll();
    }

    /// Opens the first page in the tree; does nothing without a search text or a match.
    private void openFirstMatch() {
        final var categories = this.navTree.getRoot().getChildren();
        if (!this.searchField.getText().isBlank() && !categories.isEmpty()) {
            this.navigator.navigate(categories.getFirst().getChildren().getFirst().getValue());
        }
    }

    private void rebuildTree(final String query) {
        final var root = this.navTree.getRoot();
        final var searching = query != null && !query.isBlank();
        this.syncingSelection = true;
        try {
            root.getChildren().clear();
            if (!searching) {
                root.getChildren().add(new TreeItem<>(new Destination.Home()));
            }
            for (final var category : Category.values()) {
                final var pages = GalleryCatalog.byCategory(category).stream()
                        .filter(page -> page.matches(query))
                        .toList();
                if (pages.isEmpty()) {
                    continue;
                }
                final var categoryItem = createCategoryItem(category, pages);
                categoryItem.setExpanded(searching);
                root.getChildren().add(categoryItem);
            }
        } finally {
            this.syncingSelection = false;
        }
        selectInTree(this.navigator.getCurrent());
    }

    private static TreeItem<Destination> createCategoryItem(final Category category, final List<ControlPage> pages) {
        final var item = new TreeItem<Destination>(new Destination.CategoryOverview(category));
        for (final var page : pages) {
            item.getChildren().add(new TreeItem<>(new Destination.Demo(page)));
        }
        return item;
    }

    private void selectInTree(final Destination destination) {
        final var selected = this.navTree.getSelectionModel().getSelectedItem();
        if (selected != null && destination != null && destination.equals(selected.getValue())) {
            // keep the item the user clicked, e.g. TabPane listed under Navigation and under Layout
            return;
        }
        this.syncingSelection = true;
        try {
            final var item = find(this.navTree.getRoot(), destination);
            if (item == null) {
                this.navTree.getSelectionModel().clearSelection();
                return;
            }
            for (var parent = item.getParent(); parent != null; parent = parent.getParent()) {
                parent.setExpanded(true);
            }
            this.navTree.getSelectionModel().select(item);
            final var row = this.navTree.getRow(item);
            Platform.runLater(() -> {
                if (row >= 0) {
                    this.navTree.scrollTo(Math.max(0, row - 3));
                }
            });
        } finally {
            this.syncingSelection = false;
        }
    }

    private static TreeItem<Destination> find(final TreeItem<Destination> item, final Destination destination) {
        if (destination == null) {
            return null;
        }
        if (destination.equals(item.getValue())) {
            return item;
        }
        for (final var child : item.getChildren()) {
            final var found = find(child, destination);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static final class NavCell extends TreeCell<Destination> {
        @Override
        protected void updateItem(final Destination item, final boolean empty) {
            super.updateItem(item, empty);
            getStyleClass().remove("nav-category");
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            setText(item.title());
            switch (item) {
                case Destination.Home _ -> setGraphic(Icons.create(Icons.HOME, 16));
                case Destination.Settings _ -> setGraphic(Icons.create(Icons.SETTINGS, 16));
                case Destination.CategoryOverview overview -> {
                    getStyleClass().add("nav-category");
                    setGraphic(Icons.forCategory(overview.category(), 16));
                }
                case Destination.Demo _ -> setGraphic(null);
            }
        }
    }
}
