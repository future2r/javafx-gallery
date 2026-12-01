package name.ulbricht.javafx.gallery.shell;

import javafx.beans.DefaultProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;

/// One example section of a demo page: a title, an optional description, the example content and an optional
/// options panel on the right side whose controls change the example live.
///
/// ```
/// <Example title="A simple Button with text content">
///     <Button fx:id="button" text="Standard JavaFX button"/>
///     <options>
///         <VBox><CheckBox fx:id="disable" text="Disable button"/></VBox>
///     </options>
/// </Example>
/// ```
@DefaultProperty("content")
public final class Example extends VBox {

    private final Label titleLabel = new Label();
    private final Label descriptionLabel = new Label();
    private final StackPane contentHolder = new StackPane();
    private final StackPane optionsHolder = new StackPane();

    private final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");
    private final ObjectProperty<Node> options = new SimpleObjectProperty<>(this, "options");

    /// Creates an empty example; title, description, content and options are usually set from FXML.
    public Example() {
        getStyleClass().add("example");
        this.titleLabel.getStyleClass().add("example-title");
        this.titleLabel.setWrapText(true);
        this.descriptionLabel.getStyleClass().add("example-description");
        this.descriptionLabel.setWrapText(true);
        this.descriptionLabel.managedProperty().bind(this.descriptionLabel.textProperty().isNotEmpty());
        this.descriptionLabel.visibleProperty().bind(this.descriptionLabel.managedProperty());

        this.contentHolder.getStyleClass().add("example-content");
        this.contentHolder.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(this.contentHolder, Priority.ALWAYS);
        this.contentHolder.setMinWidth(0);

        this.optionsHolder.getStyleClass().add("example-options");
        this.optionsHolder.setAlignment(Pos.TOP_LEFT);
        this.optionsHolder.managedProperty().bind(this.options.isNotNull());
        this.optionsHolder.visibleProperty().bind(this.options.isNotNull());

        final var card = new HBox(this.contentHolder, this.optionsHolder);
        card.getStyleClass().add("example-card");

        getChildren().addAll(this.titleLabel, this.descriptionLabel, card);

        this.content.subscribe((_, newNode) -> setHolderContent(this.contentHolder, newNode));
        this.options.subscribe((_, newNode) -> setHolderContent(this.optionsHolder, newNode));
    }

    private static void setHolderContent(final StackPane holder, final Node node) {
        if (node == null) {
            holder.getChildren().clear();
        } else {
            holder.getChildren().setAll(node);
        }
    }

    /// The title shown above the example.
    ///
    /// @return the title property
    public StringProperty titleProperty() {
        return this.titleLabel.textProperty();
    }

    public String getTitle() {
        return this.titleLabel.getText();
    }

    /// Sets the title.
    ///
    /// @param value the new title
    public void setTitle(final String value) {
        this.titleLabel.setText(value);
    }

    /// The optional description shown below the title; empty hides it.
    ///
    /// @return the description property
    public StringProperty descriptionProperty() {
        return this.descriptionLabel.textProperty();
    }

    public String getDescription() {
        return this.descriptionLabel.getText();
    }

    /// Sets the description.
    ///
    /// @param value the new description
    public void setDescription(final String value) {
        this.descriptionLabel.setText(value);
    }

    /// The example content, shown on the left side of the card.
    ///
    /// @return the content property
    public ObjectProperty<Node> contentProperty() {
        return this.content;
    }

    public Node getContent() {
        return this.content.get();
    }

    /// Sets the content.
    ///
    /// @param value the new content
    public void setContent(final Node value) {
        this.content.set(value);
    }

    /// The optional options panel, shown on the right side of the card.
    ///
    /// @return the options property
    public ObjectProperty<Node> optionsProperty() {
        return this.options;
    }

    public Node getOptions() {
        return this.options.get();
    }

    /// Sets the options.
    ///
    /// @param value the new options
    public void setOptions(final Node value) {
        this.options.set(value);
    }
}
