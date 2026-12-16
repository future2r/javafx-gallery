package name.ulbricht.javafx.gallery.pages.layout;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;

/// Controller of the TilePane demo page: uniform tiles, tile alignment, fixed tile sizes and preferred columns.
public class TilePaneController {

    private static final String[] ALT_CLASSES = {"", "alt-1", "alt-2", "alt-3"};
    private static final String[] TEXTS = {"A", "Tile", "Larger tile", "B", "Tile 5", "Wide tile content", "C", "8"};

    @FXML
    private TilePane tiles;
    @FXML
    private ComboBox<Orientation> orientation;
    @FXML
    private ComboBox<Pos> tileAlignment;
    @FXML
    private Label gapLabel;
    @FXML
    private Slider gap;
    @FXML
    private CheckBox fixedTileSize;
    @FXML
    private Slider tileSize;

    @FXML
    private TilePane columnTiles;
    @FXML
    private Spinner<Integer> prefColumns;

    /// Creates the controller; called by the FXML loader.
    public TilePaneController() {
    }

    @FXML
    private void initialize() {
        for (var i = 0; i < 6; i++) {
            onAddTile();
        }
        this.orientation.getItems().setAll(Orientation.values());
        this.orientation.setValue(Orientation.HORIZONTAL);
        this.tiles.orientationProperty().bind(this.orientation.valueProperty());
        this.tileAlignment.getItems().setAll(Pos.values());
        this.tileAlignment.setValue(Pos.CENTER);
        this.tiles.tileAlignmentProperty().bind(this.tileAlignment.valueProperty());
        this.tiles.hgapProperty().bind(this.gap.valueProperty());
        this.tiles.vgapProperty().bind(this.gap.valueProperty());
        this.gapLabel.textProperty()
                .bind(Bindings.format("Horizontal and vertical gap: %.0f", this.gap.valueProperty()));

        this.tileSize.disableProperty().bind(this.fixedTileSize.selectedProperty().not());
        this.fixedTileSize.selectedProperty().subscribe((_, fixed) -> {
            if (fixed) {
                this.tiles.prefTileWidthProperty().bind(this.tileSize.valueProperty());
                this.tiles.prefTileHeightProperty().bind(this.tileSize.valueProperty().multiply(0.6));
            } else {
                this.tiles.prefTileWidthProperty().unbind();
                this.tiles.prefTileHeightProperty().unbind();
                this.tiles.setPrefTileWidth(Region.USE_COMPUTED_SIZE);
                this.tiles.setPrefTileHeight(Region.USE_COMPUTED_SIZE);
            }
        });

        for (var i = 1; i <= 12; i++) {
            final var label = new Label(String.valueOf(i));
            label.getStyleClass().add("demo-box");
            final var alt = ALT_CLASSES[i % ALT_CLASSES.length];
            if (!alt.isEmpty()) {
                label.getStyleClass().add(alt);
            }
            label.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            this.columnTiles.getChildren().add(label);
        }
        this.prefColumns.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 8, 4));
        this.columnTiles.prefColumnsProperty().bind(this.prefColumns.valueProperty());
    }

    @FXML
    private void onAddTile() {
        final var index = this.tiles.getChildren().size();
        if (index >= 16) {
            return;
        }
        final var label = new Label(TEXTS[index % TEXTS.length]);
        label.getStyleClass().add("demo-box");
        final var alt = ALT_CLASSES[index % ALT_CLASSES.length];
        if (!alt.isEmpty()) {
            label.getStyleClass().add(alt);
        }
        this.tiles.getChildren().add(label);
    }

    @FXML
    private void onRemoveTile() {
        if (!this.tiles.getChildren().isEmpty()) {
            this.tiles.getChildren().removeLast();
        }
    }
}
