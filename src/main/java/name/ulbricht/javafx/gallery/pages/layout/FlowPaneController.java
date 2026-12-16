package name.ulbricht.javafx.gallery.pages.layout;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;

import java.util.Objects;

/// Controller of the FlowPane demo page: wrapping, orientation, gaps, alignment and a tag list.
public class FlowPaneController {

    private static final String[] ALT_CLASSES = {"", "alt-1", "alt-2", "alt-3"};
    private static final String[] WORDS = {
        "JavaFX", "Layout", "FlowPane", "wraps", "its", "children", "like", "words", "in", "a", "paragraph",
        "when", "space", "runs", "out"};

    @FXML
    private FlowPane flow;
    @FXML
    private ComboBox<Orientation> orientation;
    @FXML
    private Label widthLabel;
    @FXML
    private Slider width;
    @FXML
    private Label gapLabel;
    @FXML
    private Slider gap;
    @FXML
    private ComboBox<Pos> alignment;

    @FXML
    private TextField tagField;
    @FXML
    private FlowPane tags;
    @FXML
    private Label tagOutput;

    /// Creates the controller; called by the FXML loader.
    public FlowPaneController() {
    }

    @FXML
    private void initialize() {
        for (var i = 0; i < WORDS.length; i++) {
            this.flow.getChildren().add(box(WORDS[i], i));
        }
        this.orientation.getItems().setAll(Orientation.values());
        this.orientation.setValue(Orientation.HORIZONTAL);
        this.flow.orientationProperty().bind(this.orientation.valueProperty());
        this.flow.prefWidthProperty().bind(this.width.valueProperty());
        this.widthLabel.textProperty().bind(Bindings.format("Width: %.0f", this.width.valueProperty()));
        this.flow.hgapProperty().bind(this.gap.valueProperty());
        this.flow.vgapProperty().bind(this.gap.valueProperty());
        this.gapLabel.textProperty()
                .bind(Bindings.format("Horizontal and vertical gap: %.0f", this.gap.valueProperty()));
        this.alignment.getItems().setAll(Pos.values());
        this.alignment.setValue(Pos.TOP_LEFT);
        this.flow.alignmentProperty().bind(this.alignment.valueProperty());

        for (final var tag : new String[]{"java", "javafx", "ui", "desktop", "open source", "gallery", "controls"}) {
            addTag(tag);
        }
        updateTagOutput();
    }

    private static Label box(final String text, final int index) {
        final var label = new Label(text);
        label.getStyleClass().add("demo-box");
        final var alt = ALT_CLASSES[index % ALT_CLASSES.length];
        if (!alt.isEmpty()) {
            label.getStyleClass().add(alt);
        }
        return label;
    }

    @FXML
    private void onAddTag() {
        final var text = Objects.requireNonNullElse(this.tagField.getText(), "").trim();
        if (!text.isEmpty()) {
            addTag(text);
            this.tagField.clear();
            updateTagOutput();
        }
    }

    private void addTag(final String text) {
        final var tag = box(text + "  ×", this.tags.getChildren().size());
        tag.setCursor(Cursor.HAND);
        tag.setTooltip(new Tooltip("Click to remove"));
        tag.setOnMouseClicked(_ -> {
            this.tags.getChildren().remove(tag);
            this.tagOutput.setText("Removed \"" + text + "\" – " + this.tags.getChildren().size() + " tags left.");
        });
        this.tags.getChildren().add(tag);
    }

    private void updateTagOutput() {
        this.tagOutput.setText(this.tags.getChildren().size() + " tags.");
    }
}
