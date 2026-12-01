package name.ulbricht.javafx.gallery.shell;

import name.ulbricht.javafx.gallery.catalog.ControlPage;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/// Root element of every demo page FXML. Shows a header (category, title, description and a link to the API
/// documentation) followed by the [Example]s declared as children in FXML.
///
/// The header is filled from the [ControlPage] catalog entry by the [Navigator], so the catalog is the
/// single source of truth for titles and descriptions.
public final class DemoPage extends VBox {

    private final Label category = new Label();
    private final Label title = new Label();
    private final Label description = new Label();
    private final Hyperlink docsLink = new Hyperlink();
    private ControlPage page;

    /// Creates an empty demo page; the header is filled later by [#setPage(ControlPage, Consumer)].
    public DemoPage() {
        getStyleClass().addAll("page", "demo-page");
        this.category.getStyleClass().add("page-category");
        this.title.getStyleClass().add("page-title");
        this.description.getStyleClass().add("page-description");
        this.description.setWrapText(true);
        this.docsLink.getStyleClass().add("docs-link");

        final var header = new VBox(4, this.category, this.title, this.description, this.docsLink);
        header.getStyleClass().add("page-header");
        getChildren().add(header);
    }

    /// Fills the header from the catalog entry.
    ///
    /// @param page       the catalog entry of this page
    /// @param linkOpener opens the documentation link, e.g. in the browser
    public void setPage(final ControlPage page, final Consumer<String> linkOpener) {
        this.page = page;
        this.category.setText(page.primaryCategory().getTitle());
        this.title.setText(page.title());
        this.description.setText(page.description());
        this.docsLink.setText(page.apiDisplayName());
        this.docsLink.setOnAction(_ -> linkOpener.accept(page.javadocUrl()));
    }

    /// Returns the catalog entry of this page.
    ///
    /// @return the catalog entry, or `null` if [#setPage(ControlPage, Consumer)] was not called yet
    public ControlPage getPage() {
        return this.page;
    }
}
