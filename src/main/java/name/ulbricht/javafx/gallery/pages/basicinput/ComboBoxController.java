package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

import java.math.BigDecimal;

/// Demo page for [ComboBox]: basic, editable, a custom cell factory and a font picker.
public class ComboBoxController {

    /// A color with a display name, used as item type of the color ComboBox.
    private record NamedColor(String name, Color color) {
    }

    @FXML
    private ComboBox<String> simpleCombo;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox disableCombo;
    @FXML
    private ComboBox<String> sizeCombo;
    @FXML
    private Label sizeSample;
    @FXML
    private Label sizeOutput;
    @FXML
    private CheckBox editableSize;
    @FXML
    private ComboBox<NamedColor> colorCombo;
    @FXML
    private Rectangle colorPreview;
    @FXML
    private ComboBox<Integer> visibleRows;
    @FXML
    private ComboBox<String> fontCombo;
    @FXML
    private Label fontSample;

    /// Creates the controller; called by the FXML loader.
    public ComboBoxController() {
    }

    @FXML
    private void initialize() {
        initSimpleCombo();
        initSizeCombo();
        initColorCombo();
        initFontCombo();
    }

    private void initSimpleCombo() {
        this.simpleCombo.getItems().setAll("Apple", "Banana", "Cherry", "Grape", "Kiwi", "Mango", "Orange", "Pear");
        this.simpleCombo.disableProperty().bind(this.disableCombo.selectedProperty());
        this.simpleCombo.valueProperty().subscribe((_, value) ->
                this.simpleOutput.setText(value == null ? "Nothing selected." : "You selected: " + value));
    }

    private void initSizeCombo() {
        this.sizeCombo.getItems().setAll("8", "9", "10", "11", "12", "14", "16", "18", "20", "24", "28", "36", "48",
                "72");
        this.sizeCombo.editableProperty().bind(this.editableSize.selectedProperty());
        this.sizeCombo.valueProperty().subscribe((_, value) -> applyFontSize(value));
        this.sizeCombo.setValue("14");
    }

    private void initColorCombo() {
        this.colorCombo.getItems().setAll(
                new NamedColor("Blue", Color.web("#3d8fd1")),
                new NamedColor("Orange", Color.web("#e5734b")),
                new NamedColor("Green", Color.web("#56b16a")),
                new NamedColor("Purple", Color.web("#b06ad1")),
                new NamedColor("Gold", Color.web("#e0b000")),
                new NamedColor("Red", Color.web("#d9534f")),
                new NamedColor("Teal", Color.web("#00a2a2")),
                new NamedColor("Gray", Color.web("#8a8a8a")));
        this.colorCombo.setCellFactory(_ -> new ColorCell());
        this.colorCombo.setButtonCell(new ColorCell());
        this.colorCombo.valueProperty().subscribe((_, value) ->
                this.colorPreview.setFill(value == null ? Color.TRANSPARENT : value.color()));
        this.colorCombo.getSelectionModel().selectFirst();

        this.visibleRows.getItems().setAll(3, 5, 10);
        this.visibleRows.setValue(this.colorCombo.getVisibleRowCount());
        this.visibleRows.valueProperty().subscribe((_, value) -> {
            if (value != null) {
                this.colorCombo.setVisibleRowCount(value);
            }
        });
    }

    private void initFontCombo() {
        this.fontCombo.getItems().setAll(Font.getFamilies());
        this.fontCombo.setCellFactory(_ -> new FontCell());
        this.fontCombo.setButtonCell(new FontCell());
        this.fontCombo.valueProperty().subscribe((_, family) -> {
            if (family != null) {
                this.fontSample.setFont(Font.font(family, 18));
            }
        });
        this.fontCombo.setValue(Font.getDefault().getFamily());
    }

    private void applyFontSize(final String value) {
        if (value == null || value.isBlank()) {
            this.sizeOutput.setText("Please enter a size between 4 and 120.");
            return;
        }
        try {
            // unlike Double, BigDecimal rejects Java literals such as "14d"
            final var size = new BigDecimal(value.trim()).doubleValue();
            if (size < 4 || size > 120) {
                this.sizeOutput.setText("Please enter a size between 4 and 120.");
                return;
            }
            this.sizeSample.setFont(Font.font(Font.getDefault().getFamily(), size));
            this.sizeOutput.setText("Font size: " + value.trim());
        } catch (NumberFormatException _) {
            this.sizeOutput.setText("\"" + value + "\" is not a number.");
        }
    }

    /// List cell showing a color swatch and the color name.
    private static final class ColorCell extends ListCell<NamedColor> {

        private final Rectangle swatch = new Rectangle(14, 14);

        ColorCell() {
            this.swatch.setArcWidth(4);
            this.swatch.setArcHeight(4);
        }

        @Override
        protected void updateItem(final NamedColor item, final boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                this.swatch.setFill(item.color());
                setText(item.name());
                setGraphic(this.swatch);
            }
        }
    }

    /// List cell rendering a font family name in its own font.
    private static final class FontCell extends ListCell<String> {

        @Override
        protected void updateItem(final String family, final boolean empty) {
            super.updateItem(family, empty);
            if (empty || family == null) {
                setText(null);
                setFont(Font.getDefault());
            } else {
                setText(family);
                setFont(Font.font(family, 13));
            }
        }
    }
}
