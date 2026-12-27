package name.ulbricht.javafx.gallery.pages.shapes;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/// Demo page for [Canvas]: drawing primitives through a [GraphicsContext], a freehand
/// drawing surface and pixel level access with a [javafx.scene.image.PixelWriter].
public class CanvasController {

    private static final Color PAPER = Color.web("#fbfbfd");

    @FXML
    private Canvas drawingCanvas;
    @FXML
    private Slider lineWidth;
    @FXML
    private Slider globalAlpha;
    @FXML
    private Slider rotation;
    @FXML
    private CheckBox showGrid;
    @FXML
    private CheckBox dropShadow;

    @FXML
    private Canvas inkCanvas;
    @FXML
    private Label inkOutput;
    @FXML
    private ColorPicker penColor;
    @FXML
    private Slider penWidth;

    @FXML
    private Canvas fractalCanvas;
    @FXML
    private Slider iterations;
    @FXML
    private Slider hueShift;

    private int strokes;

    /// Creates the controller; called by the FXML loader.
    public CanvasController() {
    }

    @FXML
    private void initialize() {
        this.lineWidth.valueProperty().subscribe((_, _) -> drawScene());
        this.globalAlpha.valueProperty().subscribe((_, _) -> drawScene());
        this.rotation.valueProperty().subscribe((_, _) -> drawScene());
        this.showGrid.selectedProperty().subscribe((_, _) -> drawScene());
        this.dropShadow.selectedProperty().subscribe((_, _) -> drawScene());
        drawScene();

        this.penColor.setValue(Color.web("#1f4e9c"));
        clearInk();
        this.inkCanvas.setOnMousePressed(this::startStroke);
        this.inkCanvas.setOnMouseDragged(this::continueStroke);

        this.iterations.valueProperty().subscribe((_, _) -> drawFractal());
        this.hueShift.valueProperty().subscribe((_, _) -> drawFractal());
        drawFractal();
    }

    // --- Example 1 -----------------------------------------------------------------------------------------

    private void drawScene() {
        final var gc = this.drawingCanvas.getGraphicsContext2D();
        gc.save();
        drawPaper(gc);
        applyDrawingOptions(gc);
        drawRoundedRectangle(gc);
        drawOval(gc);
        drawPieSlice(gc);
        drawTriangle(gc);
        drawDashedPath(gc);
        drawText(gc);
        gc.restore();
    }

    private void drawPaper(final GraphicsContext gc) {
        final var width = this.drawingCanvas.getWidth();
        final var height = this.drawingCanvas.getHeight();
        gc.setFill(PAPER);
        gc.fillRect(0, 0, width, height);
        if (this.showGrid.isSelected()) {
            gc.setStroke(Color.web("#e1e5ec"));
            gc.setLineWidth(1);
            for (var x = 20.5; x < width; x += 20) {
                gc.strokeLine(x, 0, x, height);
            }
            for (var y = 20.5; y < height; y += 20) {
                gc.strokeLine(0, y, width, y);
            }
        }
    }

    private void applyDrawingOptions(final GraphicsContext gc) {
        final var centerX = this.drawingCanvas.getWidth() / 2;
        final var centerY = this.drawingCanvas.getHeight() / 2;
        gc.translate(centerX, centerY);
        gc.rotate(this.rotation.getValue());
        gc.translate(-centerX, -centerY);
        gc.setGlobalAlpha(this.globalAlpha.getValue());
        gc.setEffect(this.dropShadow.isSelected() ? new DropShadow(10, 4, 4, Color.color(0, 0, 0, 0.45)) : null);
        gc.setLineWidth(this.lineWidth.getValue());
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
    }

    private static void drawRoundedRectangle(final GraphicsContext gc) {
        gc.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#5fb0f0")), new Stop(1, Color.web("#1f5fa8"))));
        gc.fillRoundRect(30, 30, 140, 100, 24, 24);
        gc.setStroke(Color.web("#123d6b"));
        gc.strokeRoundRect(30, 30, 140, 100, 24, 24);
    }

    private static void drawOval(final GraphicsContext gc) {
        gc.setFill(new RadialGradient(0, 0, 0.35, 0.35, 0.7, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ffe08a")), new Stop(1, Color.web("#e5734b"))));
        gc.fillOval(210, 30, 110, 110);
        gc.setStroke(Color.web("#8a3a1d"));
        gc.strokeOval(210, 30, 110, 110);
    }

    private static void drawPieSlice(final GraphicsContext gc) {
        gc.setFill(Color.web("#56b16a"));
        gc.fillArc(360, 30, 110, 110, 30, 300, ArcType.ROUND);
        gc.setStroke(Color.web("#2e6b3b"));
        gc.strokeArc(360, 30, 110, 110, 30, 300, ArcType.ROUND);
    }

    private static void drawTriangle(final GraphicsContext gc) {
        gc.setFill(Color.web("#b06ad1"));
        gc.fillPolygon(new double[]{40, 110, 170}, new double[]{270, 160, 270}, 3);
        gc.setStroke(Color.web("#5d2a78"));
        gc.strokePolygon(new double[]{40, 110, 170}, new double[]{270, 160, 270}, 3);
    }

    private static void drawDashedPath(final GraphicsContext gc) {
        gc.setStroke(Color.web("#d9534f"));
        gc.setLineDashes(12, 8);
        gc.beginPath();
        gc.moveTo(200, 250);
        gc.bezierCurveTo(250, 140, 320, 300, 370, 190);
        gc.quadraticCurveTo(400, 140, 440, 200);
        gc.stroke();
        gc.setLineDashes();
    }

    private static void drawText(final GraphicsContext gc) {
        gc.setFill(Color.web("#24292f"));
        gc.setFont(Font.font("System", FontWeight.BOLD, 30));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("Canvas", 490, 250);
    }

    // --- Example 2 -----------------------------------------------------------------------------------------

    private void startStroke(final MouseEvent event) {
        final var gc = this.inkCanvas.getGraphicsContext2D();
        gc.setStroke(this.penColor.getValue());
        gc.setLineWidth(this.penWidth.getValue());
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.beginPath();
        gc.moveTo(event.getX(), event.getY());
        gc.lineTo(event.getX(), event.getY());
        gc.stroke();
        this.strokes++;
        this.inkOutput.setText(this.strokes + (this.strokes == 1 ? " stroke" : " strokes"));
    }

    private void continueStroke(final MouseEvent event) {
        final var gc = this.inkCanvas.getGraphicsContext2D();
        gc.lineTo(event.getX(), event.getY());
        gc.stroke();
        // restart the path at the current point, so that earlier segments are not stroked again
        gc.beginPath();
        gc.moveTo(event.getX(), event.getY());
    }

    @FXML
    private void onClearInk() {
        clearInk();
        this.strokes = 0;
        this.inkOutput.setText("Canvas cleared.");
    }

    private void clearInk() {
        final var gc = this.inkCanvas.getGraphicsContext2D();
        gc.setFill(PAPER);
        gc.fillRect(0, 0, this.inkCanvas.getWidth(), this.inkCanvas.getHeight());
    }

    // --- Example 3 -----------------------------------------------------------------------------------------

    /// Draws the Mandelbrot set pixel by pixel.
    private void drawFractal() {
        final var width = (int) this.fractalCanvas.getWidth();
        final var height = (int) this.fractalCanvas.getHeight();
        final var maxIterations = (int) this.iterations.getValue();
        final var palette = createPalette(maxIterations);

        final var writer = this.fractalCanvas.getGraphicsContext2D().getPixelWriter();
        final var scale = 3.0 / width;
        for (var y = 0; y < height; y++) {
            final var imaginary = (y - height / 2.0) * scale;
            for (var x = 0; x < width; x++) {
                final var real = (x - width * 0.65) * scale;
                final var count = countIterations(real, imaginary, maxIterations);
                writer.setColor(x, y, count == maxIterations ? Color.BLACK : palette[count]);
            }
        }
    }

    private Color[] createPalette(final int size) {
        final var palette = new Color[size];
        for (var i = 0; i < size; i++) {
            final var position = (double) i / size;
            palette[i] = Color.hsb((this.hueShift.getValue() + 360 * position) % 360, 0.85,
                    Math.min(1, 0.25 + position * 2.5));
        }
        return palette;
    }

    /// Counts how often z = z² + c can be repeated for a point c of the complex plane until z leaves the circle with
    /// radius 2.
    private static int countIterations(final double real, final double imaginary, final int maxIterations) {
        double zReal = 0;
        double zImaginary = 0;
        var count = 0;
        while (count < maxIterations && zReal * zReal + zImaginary * zImaginary <= 4) {
            final var nextReal = zReal * zReal - zImaginary * zImaginary + real;
            zImaginary = 2 * zReal * zImaginary + imaginary;
            zReal = nextReal;
            count++;
        }
        return count;
    }
}
