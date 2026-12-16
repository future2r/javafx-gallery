package name.ulbricht.javafx.gallery.pages.layout;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/// Controller of the HBox / VBox demo page: spacing, padding, alignment, fill and grow priorities.
public class BoxesController {

    private static final String[] ALT_CLASSES = {"", "alt-1", "alt-2", "alt-3"};

    @FXML
    private HBox hbox;
    @FXML
    private Label hSpacingLabel;
    @FXML
    private Slider hSpacing;
    @FXML
    private Label hPaddingLabel;
    @FXML
    private Slider hPadding;
    @FXML
    private ComboBox<Pos> hAlignment;
    @FXML
    private CheckBox hFillHeight;

    @FXML
    private VBox vbox;
    @FXML
    private Label vSpacingLabel;
    @FXML
    private Slider vSpacing;
    @FXML
    private Label vPaddingLabel;
    @FXML
    private Slider vPadding;
    @FXML
    private ComboBox<Pos> vAlignment;
    @FXML
    private CheckBox vFillWidth;

    @FXML
    private Label growFirst;
    @FXML
    private Label growSecond;
    @FXML
    private Label growThird;
    @FXML
    private ComboBox<Priority> growFirstPriority;
    @FXML
    private ComboBox<Priority> growSecondPriority;
    @FXML
    private ComboBox<Priority> growThirdPriority;

    /// Creates the controller; called by the FXML loader.
    public BoxesController() {
    }

    @FXML
    private void initialize() {
        this.hbox.spacingProperty().bind(this.hSpacing.valueProperty());
        this.hSpacingLabel.textProperty().bind(Bindings.format("Spacing: %.0f", this.hSpacing.valueProperty()));
        bindPadding(this.hbox, this.hPadding, this.hPaddingLabel);
        this.hAlignment.getItems().setAll(Pos.values());
        this.hAlignment.setValue(this.hbox.getAlignment());
        this.hbox.alignmentProperty().bind(this.hAlignment.valueProperty());
        this.hbox.fillHeightProperty().bind(this.hFillHeight.selectedProperty());

        this.vbox.spacingProperty().bind(this.vSpacing.valueProperty());
        this.vSpacingLabel.textProperty().bind(Bindings.format("Spacing: %.0f", this.vSpacing.valueProperty()));
        bindPadding(this.vbox, this.vPadding, this.vPaddingLabel);
        this.vAlignment.getItems().setAll(Pos.values());
        this.vAlignment.setValue(this.vbox.getAlignment());
        this.vbox.alignmentProperty().bind(this.vAlignment.valueProperty());
        this.vbox.fillWidthProperty().bind(this.vFillWidth.selectedProperty());

        bindGrow(this.growFirst, this.growFirstPriority, Priority.ALWAYS);
        bindGrow(this.growSecond, this.growSecondPriority, Priority.NEVER);
        bindGrow(this.growThird, this.growThirdPriority, Priority.NEVER);
    }

    private static void bindPadding(final Region region, final Slider slider, final Label label) {
        label.textProperty().bind(Bindings.format("Padding: %.0f", slider.valueProperty()));
        slider.valueProperty().subscribe((_, value) ->
                region.setPadding(new Insets(value.doubleValue())));
    }

    private static void bindGrow(final Label box, final ComboBox<Priority> combo, final Priority initial) {
        combo.getItems().setAll(Priority.values());
        combo.valueProperty().subscribe((_, priority) -> HBox.setHgrow(box, priority));
        combo.setValue(initial);
    }

    @FXML
    private void onAddToHBox() {
        addBox(this.hbox, false);
    }

    @FXML
    private void onRemoveFromHBox() {
        removeBox(this.hbox);
    }

    @FXML
    private void onAddToVBox() {
        addBox(this.vbox, true);
    }

    @FXML
    private void onRemoveFromVBox() {
        removeBox(this.vbox);
    }

    private static void addBox(final Pane box, final boolean vertical) {
        final var index = box.getChildren().size();
        if (index >= 8) {
            return;
        }
        final var label = new Label(String.valueOf(index + 1));
        label.getStyleClass().add("demo-box");
        final var alt = ALT_CLASSES[index % ALT_CLASSES.length];
        if (!alt.isEmpty()) {
            label.getStyleClass().add(alt);
        }
        if (vertical) {
            label.setMaxWidth(Double.MAX_VALUE);
        } else {
            label.setMaxHeight(Double.MAX_VALUE);
        }
        box.getChildren().add(label);
    }

    private static void removeBox(final Pane box) {
        if (!box.getChildren().isEmpty()) {
            box.getChildren().removeLast();
        }
    }
}
