package name.ulbricht.javafx.gallery.shell;

import name.ulbricht.javafx.gallery.catalog.Category;
import name.ulbricht.javafx.gallery.catalog.ControlPage;
import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

/// Tile overview of the pages of one category.
public class CategoryController {

    private final Navigator navigator;

    @FXML
    private StackPane iconHolder;
    @FXML
    private Label title;
    @FXML
    private Label description;
    @FXML
    private FlowPane tiles;

    /// Creates the controller.
    ///
    /// @param navigator the navigator used to open the pages of the category
    public CategoryController(final Navigator navigator) {
        this.navigator = navigator;
    }

    /// Shows the given category: its icon, title, description and a tile for each of its pages.
    ///
    /// @param category the category to show
    public void setCategory(final Category category) {
        this.iconHolder.getChildren().setAll(Icons.forCategory(category, 32));
        this.title.setText(category.getTitle());
        this.description.setText(category.getDescription());
        this.tiles.getChildren().clear();
        for (final var page : GalleryCatalog.byCategory(category)) {
            this.tiles.getChildren().add(pageTile(this.navigator, page));
        }
    }

    static Tile pageTile(final Navigator navigator, final ControlPage page) {
        return new Tile(Icons.forCategory(page.primaryCategory(), 24), page.title(), page.description(),
                () -> navigator.navigate(new Destination.Demo(page)));
    }
}
