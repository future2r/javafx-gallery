package name.ulbricht.javafx.gallery.pages.layout;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.List;

/// Controller of the GridPane demo page: spans, gaps, constraints, a form layout and runtime children.
public class GridPaneController {

    private static final String[] ALT_CLASSES = {"", "alt-1", "alt-2", "alt-3"};

    @FXML
    private GridPane spanGrid;
    @FXML
    private Label hgapLabel;
    @FXML
    private Slider hgap;
    @FXML
    private Label vgapLabel;
    @FXML
    private Slider vgap;
    @FXML
    private Label paddingLabel;
    @FXML
    private Slider padding;
    @FXML
    private CheckBox gridLines;

    @FXML
    private ColumnConstraints labelColumn;
    @FXML
    private ComboBox<HPos> labelAlignment;

    @FXML
    private GridPane dynamicGrid;
    @FXML
    private Label dynamicOutput;
    @FXML
    private Label columnsLabel;
    @FXML
    private Slider columns;

    private final List<Node> cells = new ArrayList<>();

    /// Creates the controller; called by the FXML loader.
    public GridPaneController() {
    }

    @FXML
    private void initialize() {
        this.spanGrid.hgapProperty().bind(this.hgap.valueProperty());
        this.hgapLabel.textProperty().bind(Bindings.format("Horizontal gap: %.0f", this.hgap.valueProperty()));
        this.spanGrid.vgapProperty().bind(this.vgap.valueProperty());
        this.vgapLabel.textProperty().bind(Bindings.format("Vertical gap: %.0f", this.vgap.valueProperty()));
        this.paddingLabel.textProperty().bind(Bindings.format("Padding: %.0f", this.padding.valueProperty()));
        this.padding.valueProperty().subscribe((_, value) ->
                this.spanGrid.setPadding(new Insets(value.doubleValue())));
        this.spanGrid.gridLinesVisibleProperty().bind(this.gridLines.selectedProperty());

        this.labelAlignment.getItems().setAll(HPos.values());
        this.labelAlignment.setValue(this.labelColumn.getHalignment());
        this.labelColumn.halignmentProperty().bind(this.labelAlignment.valueProperty());

        this.columnsLabel.textProperty().bind(Bindings.format("Columns: %.0f", this.columns.valueProperty()));
        this.columns.valueProperty().subscribe((_, _) -> relayoutCells());
        for (var i = 0; i < 6; i++) {
            onAddCell();
        }
    }

    @FXML
    private void onAddCell() {
        if (this.cells.size() >= 24) {
            return;
        }
        final var index = this.cells.size();
        final var label = new Label("Item " + (index + 1));
        label.getStyleClass().add("demo-box");
        final var alt = ALT_CLASSES[index % ALT_CLASSES.length];
        if (!alt.isEmpty()) {
            label.getStyleClass().add(alt);
        }
        label.setMaxWidth(Double.MAX_VALUE);
        this.cells.add(label);
        relayoutCells();
    }

    @FXML
    private void onRemoveCell() {
        if (!this.cells.isEmpty()) {
            this.cells.removeLast();
            relayoutCells();
        }
    }

    private void relayoutCells() {
        final var columnCount = Math.max(1, (int) Math.round(this.columns.getValue()));
        this.dynamicGrid.getChildren().clear();
        for (var i = 0; i < this.cells.size(); i++) {
            this.dynamicGrid.add(this.cells.get(i), i % columnCount, i / columnCount);
        }
        final var rows = (this.cells.size() + columnCount - 1) / columnCount;
        this.dynamicOutput.setText(this.cells.size() + " children in " + columnCount + " column(s) and " + rows
                + " row(s).");
    }
}
