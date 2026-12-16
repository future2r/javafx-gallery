package name.ulbricht.javafx.gallery.pages.layout;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/// Controller of the ScrollPane demo page: scroll bar policies, panning, fitting and zoomed content.
public class ScrollPaneController {

    @FXML
    private ScrollPane scrollPane;
    @FXML
    private FlowPane scrollContent;
    @FXML
    private Label scrollOutput;
    @FXML
    private ComboBox<ScrollPane.ScrollBarPolicy> hbarPolicy;
    @FXML
    private ComboBox<ScrollPane.ScrollBarPolicy> vbarPolicy;
    @FXML
    private CheckBox pannable;
    @FXML
    private CheckBox fitToWidth;
    @FXML
    private CheckBox fitToHeight;

    @FXML
    private ScrollPane zoomPane;
    @FXML
    private Label zoomLabel;
    @FXML
    private Slider zoom;

    /// Creates the controller; called by the FXML loader.
    public ScrollPaneController() {
    }

    @FXML
    private void initialize() {
        for (var i = 0; i < 120; i++) {
            final var color = Color.hsb((i * 3) % 360, 0.55, 0.85);
            final var tile = new Label(String.valueOf(i + 1));
            tile.setPrefSize(64, 48);
            tile.setStyle("-fx-alignment: center; -fx-text-fill: white; -fx-font-weight: bold;"
                    + " -fx-background-radius: 4;"
                    + " -fx-background-color: " + toWeb(color) + ";");
            this.scrollContent.getChildren().add(tile);
        }
        this.hbarPolicy.getItems().setAll(ScrollPane.ScrollBarPolicy.values());
        this.hbarPolicy.setValue(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        this.scrollPane.hbarPolicyProperty().bind(this.hbarPolicy.valueProperty());
        this.vbarPolicy.getItems().setAll(ScrollPane.ScrollBarPolicy.values());
        this.vbarPolicy.setValue(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        this.scrollPane.vbarPolicyProperty().bind(this.vbarPolicy.valueProperty());
        this.scrollPane.pannableProperty().bind(this.pannable.selectedProperty());
        this.scrollPane.fitToWidthProperty().bind(this.fitToWidth.selectedProperty());
        this.scrollPane.fitToHeightProperty().bind(this.fitToHeight.selectedProperty());
        this.scrollOutput.textProperty().bind(Bindings.format("hvalue: %.2f   vvalue: %.2f",
                this.scrollPane.hvalueProperty(), this.scrollPane.vvalueProperty()));

        final var content = new Group(createDrawing());
        content.scaleXProperty().bind(this.zoom.valueProperty());
        content.scaleYProperty().bind(this.zoom.valueProperty());
        this.zoomPane.setContent(new Group(content));
        this.zoomLabel.textProperty().bind(Bindings.format("Zoom: %.0f %%", this.zoom.valueProperty().multiply(100)));
    }

    private static String toWeb(final Color color) {
        return String.format("#%02x%02x%02x", Math.round(color.getRed() * 255), Math.round(color.getGreen() * 255),
                Math.round(color.getBlue() * 255));
    }

    private static StackPane createDrawing() {
        final var background = new Rectangle(900, 700);
        background.setFill(Color.web("#1f3b5a"));
        final var shapes = new Group(background);
        for (var i = 0; i < 40; i++) {
            final var circle = new Circle(40 + (i * 37) % 840, 40 + (i * 53) % 620, 10 + (i * 7) % 40);
            circle.setFill(Color.hsb((i * 29) % 360, 0.6, 0.95, 0.75));
            shapes.getChildren().add(circle);
        }
        final var text = new Text("Drag to pan · use the slider to zoom");
        text.setFont(Font.font("System", FontWeight.BOLD, 28));
        text.setFill(Color.WHITE);
        text.setTextOrigin(VPos.TOP);
        text.setX(200);
        text.setY(330);
        shapes.getChildren().add(text);
        return new StackPane(shapes);
    }

    @FXML
    private void onScrollTopLeft() {
        this.zoomPane.setHvalue(this.zoomPane.getHmin());
        this.zoomPane.setVvalue(this.zoomPane.getVmin());
    }

    @FXML
    private void onScrollCenter() {
        this.zoomPane.setHvalue((this.zoomPane.getHmin() + this.zoomPane.getHmax()) / 2);
        this.zoomPane.setVvalue((this.zoomPane.getVmin() + this.zoomPane.getVmax()) / 2);
    }

    @FXML
    private void onScrollBottomRight() {
        this.zoomPane.setHvalue(this.zoomPane.getHmax());
        this.zoomPane.setVvalue(this.zoomPane.getVmax());
    }
}
