package name.ulbricht.javafx.gallery.pages.shapes;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcTo;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.CubicCurve;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.HLineTo;
import javafx.scene.shape.Line;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.QuadCurve;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.shape.StrokeType;
import javafx.scene.shape.VLineTo;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Demo page for the 2D shapes of `javafx.scene.shape`: all shape types with common stroke and fill options,
/// rounded rectangles and arcs, and shape operations.
public class ShapesController {

    private static final Map<String, List<Double>> DASH_STYLES = new LinkedHashMap<>();

    static {
        DASH_STYLES.put("Solid", List.of());
        DASH_STYLES.put("Dashed", List.of(12.0, 6.0));
        DASH_STYLES.put("Dotted", List.of(0.5, 8.0));
        DASH_STYLES.put("Dash-dot", List.of(14.0, 6.0, 0.5, 6.0));
    }

    private static final String UNION = "Union";
    private static final String INTERSECT = "Intersect";
    private static final String SUBTRACT_AB = "Subtract (circle − rectangle)";
    private static final String SUBTRACT_BA = "Subtract (rectangle − circle)";

    @FXML
    private FlowPane shapeGallery;
    @FXML
    private ColorPicker fillColor;
    @FXML
    private ColorPicker strokeColor;
    @FXML
    private Slider strokeWidth;
    @FXML
    private ComboBox<String> dashStyle;
    @FXML
    private ComboBox<StrokeLineCap> lineCap;
    @FXML
    private ComboBox<StrokeLineJoin> lineJoin;
    @FXML
    private ComboBox<StrokeType> strokeType;

    @FXML
    private Rectangle roundRect;
    @FXML
    private Arc arc;
    @FXML
    private Slider arcWidth;
    @FXML
    private Slider arcHeight;
    @FXML
    private Slider arcStart;
    @FXML
    private Slider arcLength;
    @FXML
    private ComboBox<ArcType> arcType;

    @FXML
    private Pane combinePane;
    @FXML
    private Label combineOutput;
    @FXML
    private ComboBox<String> combineOperation;

    private final List<Shape> closedShapes = new ArrayList<>();
    private final List<Shape> openShapes = new ArrayList<>();

    private Shape combineResult;

    /// Creates the controller; called by the FXML loader.
    public ShapesController() {
    }

    @FXML
    private void initialize() {
        initGallery();
        initArcs();
        initCombine();
    }

    // --- Example 1 -----------------------------------------------------------------------------------------

    private void initGallery() {
        addShapes();
        initStyleOptions();
        applyStyle();
    }

    private void addShapes() {
        final var rectangle = new Rectangle(90, 60);
        rectangle.setArcWidth(16);
        rectangle.setArcHeight(16);
        addClosed("Rectangle", rectangle);
        addClosed("Circle", new Circle(35));
        addClosed("Ellipse", new Ellipse(45, 30));
        addOpen("Line", new Line(0, 0, 90, 60));
        addOpen("Polyline", new Polyline(0, 60, 20, 10, 45, 50, 70, 0, 90, 40));
        addClosed("Polygon", star(35, 15, 5));
        final var pie = new Arc(0, 0, 40, 40, 30, 300);
        pie.setType(ArcType.ROUND);
        addClosed("Arc", pie);
        addOpen("QuadCurve", new QuadCurve(0, 60, 45, -30, 90, 60));
        addOpen("CubicCurve", new CubicCurve(0, 30, 30, -30, 60, 90, 90, 30));
        final var house = new Path(new MoveTo(0, 70), new VLineTo(30), new LineTo(45, 0), new LineTo(90, 30),
                new VLineTo(70), new HLineTo(60), new ArcTo(15, 15, 0, 30, 70, false, false), new ClosePath());
        addClosed("Path", house);
        final var heart = new SVGPath();
        heart.setContent("M45 75 C15 55 0 40 0 22 A22 22 0 0 1 45 12 A22 22 0 0 1 90 22 C90 40 75 55 45 75 Z");
        addClosed("SVGPath", heart);
        final var text = new Text("Text");
        text.setFont(Font.font("System", FontWeight.BOLD, 44));
        addClosed("Text", text);
    }

    private void initStyleOptions() {
        this.fillColor.setValue(Color.web("#3d8fd1"));
        this.strokeColor.setValue(Color.web("#1b4f7a"));
        this.dashStyle.getItems().setAll(DASH_STYLES.keySet());
        this.dashStyle.setValue("Solid");
        this.lineCap.getItems().setAll(StrokeLineCap.values());
        this.lineCap.setValue(StrokeLineCap.SQUARE);
        this.lineJoin.getItems().setAll(StrokeLineJoin.values());
        this.lineJoin.setValue(StrokeLineJoin.MITER);
        this.strokeType.getItems().setAll(StrokeType.values());
        this.strokeType.setValue(StrokeType.CENTERED);

        this.fillColor.valueProperty().subscribe((_, _) -> applyStyle());
        this.strokeColor.valueProperty().subscribe((_, _) -> applyStyle());
        this.strokeWidth.valueProperty().subscribe((_, _) -> applyStyle());
        this.dashStyle.valueProperty().subscribe((_, _) -> applyStyle());
        this.lineCap.valueProperty().subscribe((_, _) -> applyStyle());
        this.lineJoin.valueProperty().subscribe((_, _) -> applyStyle());
        this.strokeType.valueProperty().subscribe((_, _) -> applyStyle());
    }

    private void addClosed(final String name, final Shape shape) {
        this.closedShapes.add(shape);
        addToGallery(name, shape);
    }

    private void addOpen(final String name, final Shape shape) {
        this.openShapes.add(shape);
        addToGallery(name, shape);
    }

    private void addToGallery(final String name, final Node shape) {
        final var holder = new StackPane(shape);
        holder.setPrefSize(110, 90);
        holder.setMinSize(110, 90);
        final var cell = new VBox(6, holder, new Label(name));
        cell.setAlignment(Pos.CENTER);
        this.shapeGallery.getChildren().add(cell);
    }

    private static Polygon star(final double outerRadius, final double innerRadius, final int points) {
        final var polygon = new Polygon();
        for (var i = 0; i < points * 2; i++) {
            final var radius = i % 2 == 0 ? outerRadius : innerRadius;
            final var angle = Math.PI * i / points - Math.PI / 2;
            polygon.getPoints().addAll(Math.cos(angle) * radius, Math.sin(angle) * radius);
        }
        return polygon;
    }

    private void applyStyle() {
        final var dashes = DASH_STYLES.getOrDefault(this.dashStyle.getValue(), List.of());
        final var all = new ArrayList<Shape>(this.closedShapes);
        all.addAll(this.openShapes);
        for (final var shape : all) {
            shape.setStroke(this.strokeColor.getValue());
            shape.setStrokeWidth(this.strokeWidth.getValue());
            shape.getStrokeDashArray().setAll(dashes);
            shape.setStrokeLineCap(this.lineCap.getValue());
            shape.setStrokeLineJoin(this.lineJoin.getValue());
            shape.setStrokeType(this.strokeType.getValue());
        }
        for (final var shape : this.closedShapes) {
            shape.setFill(this.fillColor.getValue());
        }
        for (final var shape : this.openShapes) {
            shape.setFill(null);
        }
    }

    // --- Example 2 -----------------------------------------------------------------------------------------

    private void initArcs() {
        this.roundRect.arcWidthProperty().bind(this.arcWidth.valueProperty());
        this.roundRect.arcHeightProperty().bind(this.arcHeight.valueProperty());
        this.arc.startAngleProperty().bind(this.arcStart.valueProperty());
        this.arc.lengthProperty().bind(this.arcLength.valueProperty());
        this.arcType.getItems().setAll(ArcType.values());
        this.arcType.setValue(ArcType.ROUND);
        this.arc.typeProperty().bind(this.arcType.valueProperty());
    }

    // --- Example 3 -----------------------------------------------------------------------------------------

    private void initCombine() {
        this.combinePane.getChildren().addAll(operandOutline(circleOperand()), operandOutline(rectangleOperand()));
        this.combineOperation.getItems().setAll(UNION, INTERSECT, SUBTRACT_AB, SUBTRACT_BA);
        this.combineOperation.valueProperty().subscribe((_, _) -> updateCombine());
        this.combineOperation.setValue(UNION);
    }

    private static Circle circleOperand() {
        return new Circle(140, 100, 80);
    }

    private static Rectangle rectangleOperand() {
        return new Rectangle(160, 40, 200, 120);
    }

    private static Shape operandOutline(final Shape shape) {
        shape.setFill(null);
        shape.setStroke(Color.GRAY);
        shape.getStrokeDashArray().setAll(6.0, 4.0);
        return shape;
    }

    private void updateCombine() {
        final var operation = this.combineOperation.getValue();
        final Shape a = circleOperand();
        final Shape b = rectangleOperand();
        final var result = switch (operation) {
            case INTERSECT -> Shape.intersect(a, b);
            case SUBTRACT_AB -> Shape.subtract(a, b);
            case SUBTRACT_BA -> Shape.subtract(b, a);
            default -> Shape.union(a, b);
        };
        result.setFill(Color.web("#b06ad1", 0.75));
        result.setStroke(Color.web("#5d2a78"));
        result.setStrokeWidth(2);
        if (this.combineResult != null) {
            this.combinePane.getChildren().remove(this.combineResult);
        }
        this.combineResult = result;
        this.combinePane.getChildren().add(0, result);
        this.combineOutput.setText(operation + " → " + result.getClass().getSimpleName() + " with "
                + (result instanceof final Path path ? path.getElements().size() : 0) + " path elements");
    }
}
