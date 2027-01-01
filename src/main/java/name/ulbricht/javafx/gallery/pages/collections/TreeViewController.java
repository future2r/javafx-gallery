package name.ulbricht.javafx.gallery.pages.collections;

import name.ulbricht.javafx.gallery.pages.PageSupport;
import name.ulbricht.javafx.gallery.pages.data.FileItem;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckBoxTreeItem;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.CheckBoxTreeCell;
import javafx.scene.shape.SVGPath;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/// Controller of the TreeView demo page: expand/collapse with custom cells, lazy loading and check box trees.
public class TreeViewController {

    private static final String FOLDER_ICON = "M1 3.5A1.5 1.5 0 0 1 2.5 2h3.6l1.5 1.5h5.9A1.5 1.5 0 0 1 15 5v7.5"
            + "a1.5 1.5 0 0 1-1.5 1.5h-11A1.5 1.5 0 0 1 1 12.5z";
    private static final String FILE_ICON =
            "M3 1.5A1.5 1.5 0 0 1 4.5 0H10l4 4v10.5a1.5 1.5 0 0 1-1.5 1.5h-8A1.5 1.5 0 0 1 3 14.5z";

    @FXML
    private TreeView<FileItem> fileTree;
    @FXML
    private Label fileOutput;
    @FXML
    private CheckBox showRoot;

    @FXML
    private TreeView<String> lazyTree;
    @FXML
    private Label lazyOutput;

    @FXML
    private TreeView<String> checkTree;
    @FXML
    private Label checkOutput;
    @FXML
    private CheckBox independent;

    private int loadedNodes;

    /// Creates the controller; called by the FXML loader.
    public TreeViewController() {
    }

    @FXML
    private void initialize() {
        initFileTree();
        initLazyTree();
        initCheckTree();
    }

    private void initFileTree() {
        this.fileTree.setRoot(FileItem.createSampleTree());
        this.fileTree.showRootProperty().bind(this.showRoot.selectedProperty());
        this.fileTree.setCellFactory(_ -> new FileCell());
        this.fileTree.getSelectionModel().selectedItemProperty().subscribe((_, item) -> {
            if (item == null) {
                this.fileOutput.setText("Select a node.");
                return;
            }
            final var path = new ArrayList<String>();
            for (var i = item; i != null; i = i.getParent()) {
                path.addFirst(i.getValue().name());
            }
            this.fileOutput.setText(String.join(" › ", path) + "  (" + item.getValue().formattedSize() + ")");
        });
    }

    @FXML
    private void onExpandAll() {
        PageSupport.setExpanded(this.fileTree.getRoot(), true);
    }

    @FXML
    private void onCollapseAll() {
        PageSupport.setExpanded(this.fileTree.getRoot(), false);
        this.fileTree.getRoot().setExpanded(true);
    }

    private void initLazyTree() {
        final var root = new LazyTreeItem("Root", 0, this::onChildrenLoaded);
        root.setExpanded(true);
        this.lazyTree.setRoot(root);
    }

    private void onChildrenLoaded(final LazyTreeItem item) {
        this.loadedNodes += item.getChildren().size();
        this.lazyOutput.setText("Loaded " + item.getChildren().size() + " children of \"" + item.getValue()
                + "\" – " + this.loadedNodes + " nodes created so far.");
    }

    private void initCheckTree() {
        final var root = new CheckBoxTreeItem<String>("Toppings");
        root.setExpanded(true);
        root.getChildren().add(category("Cheese", "Mozzarella", "Parmesan", "Gorgonzola", "Cheddar"));
        root.getChildren().add(category("Vegetables", "Tomatoes", "Mushrooms", "Onions", "Peppers", "Olives"));
        root.getChildren().add(category("Meat", "Ham", "Salami", "Bacon"));
        root.getChildren().add(category("Herbs", "Basil", "Oregano"));
        ((CheckBoxTreeItem<String>) root.getChildren().getFirst().getChildren().getFirst()).setSelected(true);

        this.checkTree.setRoot(root);
        this.checkTree.setCellFactory(CheckBoxTreeCell.forTreeView());
        root.addEventHandler(CheckBoxTreeItem.<String>checkBoxSelectionChangedEvent(), _ -> updateCheckOutput());
        this.independent.selectedProperty().subscribe((_, value) -> {
            if (!value) {
                // the parents did not follow their children so far
                updateFromChildren(root);
            }
            setIndependent(root, value);
        });
        updateCheckOutput();
    }

    private static CheckBoxTreeItem<String> category(final String name, final String... leaves) {
        final var item = new CheckBoxTreeItem<String>(name);
        item.setExpanded(true);
        for (final var leaf : leaves) {
            item.getChildren().add(new CheckBoxTreeItem<>(leaf));
        }
        return item;
    }

    /// Derives the states of the parents from the leaves; the items must still be independent.
    private static void updateFromChildren(final CheckBoxTreeItem<String> item) {
        if (item.isLeaf()) {
            return;
        }
        final var children = item.getChildren().stream()
                .map(child -> (CheckBoxTreeItem<String>) child)
                .toList();
        children.forEach(TreeViewController::updateFromChildren);
        final var all = children.stream().allMatch(CheckBoxTreeItem::isSelected);
        final var none = children.stream().noneMatch(child -> child.isSelected() || child.isIndeterminate());
        item.setSelected(all);
        item.setIndeterminate(!all && !none);
    }

    private static void setIndependent(final TreeItem<String> item, final boolean independent) {
        if (item instanceof final CheckBoxTreeItem<String> checkItem) {
            checkItem.setIndependent(independent);
        }
        for (final var child : item.getChildren()) {
            setIndependent(child, independent);
        }
    }

    private void updateCheckOutput() {
        final var selected = new ArrayList<String>();
        collectSelectedLeaves(this.checkTree.getRoot(), selected);
        this.checkOutput.setText(selected.isEmpty()
                ? "No toppings selected."
                : "Selected: " + String.join(", ", selected));
    }

    private static void collectSelectedLeaves(final TreeItem<String> item, final List<String> result) {
        if (item.isLeaf()) {
            if (item instanceof final CheckBoxTreeItem<String> checkItem && checkItem.isSelected()) {
                result.add(item.getValue());
            }
        } else {
            for (final var child : item.getChildren()) {
                collectSelectedLeaves(child, result);
            }
        }
    }

    /// Shows a folder or file icon in front of the name.
    private static final class FileCell extends TreeCell<FileItem> {

        @Override
        protected void updateItem(final FileItem item, final boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                setText(item.name());
                setGraphic(icon(item.directory()));
            }
        }

        private static Node icon(final boolean directory) {
            final var path = new SVGPath();
            path.setContent(directory ? FOLDER_ICON : FILE_ICON);
            path.setStyle(directory ? "-fx-fill: #e8b84a;" : "-fx-fill: #8aa4c8;");
            return path;
        }
    }

    /// A TreeItem that creates its children on first access.
    private static final class LazyTreeItem extends TreeItem<String> {

        private static final int MAX_DEPTH = 4;

        private final int depth;
        private final Consumer<LazyTreeItem> loadedCallback;
        private boolean loaded;

        LazyTreeItem(final String value, final int depth, final Consumer<LazyTreeItem> loadedCallback) {
            super(value);
            this.depth = depth;
            this.loadedCallback = loadedCallback;
        }

        @Override
        public boolean isLeaf() {
            return this.depth >= MAX_DEPTH;
        }

        @Override
        public ObservableList<TreeItem<String>> getChildren() {
            final var children = super.getChildren();
            if (!this.loaded && !isLeaf()) {
                this.loaded = true;
                final var count = 3 + (getValue().hashCode() & 3);
                final var created = new ArrayList<TreeItem<String>>(count);
                for (var i = 1; i <= count; i++) {
                    final var name = this.depth == 0 ? "Node " + i : getValue() + "." + i;
                    created.add(new LazyTreeItem(name, this.depth + 1, this.loadedCallback));
                }
                children.setAll(created);
                this.loadedCallback.accept(this);
            }
            return children;
        }
    }
}
