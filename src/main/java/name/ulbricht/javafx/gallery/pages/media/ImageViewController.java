package name.ulbricht.javafx.gallery.pages.media;

import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/// Controller of the ImageView demo page. All images are generated at runtime with a
/// [javafx.scene.image.PixelWriter] or with [javafx.scene.Node#snapshot], so the page needs no image files.
public class ImageViewController {

    private static final int IMAGE_WIDTH = 480;
    private static final int IMAGE_HEIGHT = 300;

    private static final String[] PIXEL_ART = {
        "................",
        "..XXX......XXX..",
        ".XRRRX....XRRRX.",
        "XRRWRRX..XRRRRRX",
        "XRWRRRRXXRRRRRRX",
        "XRRRRRRRRRRRRRRX",
        "XRRRRRRRRRRRRRRX",
        ".XRRRRRRRRRRRRX.",
        "..XRRRRRRRRRRX..",
        "...XRRRRRRRRX...",
        "....XRRRRRRX....",
        ".....XRRRRX.....",
        "......XRRX......",
        ".......XX.......",
        "................",
        "................"
    };

    @FXML
    private ImageView scaledView;
    @FXML
    private Label scaledOutput;
    @FXML
    private Label fitWidthLabel;
    @FXML
    private Slider fitWidth;
    @FXML
    private Label fitHeightLabel;
    @FXML
    private Slider fitHeight;
    @FXML
    private CheckBox preserveRatio;
    @FXML
    private CheckBox smooth;

    @FXML
    private ImageView smoothPixelView;
    @FXML
    private ImageView sharpPixelView;

    @FXML
    private ImageView thumbnailView;
    @FXML
    private Rectangle viewportMarker;
    @FXML
    private ImageView viewportView;
    @FXML
    private Label viewportOutput;
    @FXML
    private Label viewportXLabel;
    @FXML
    private Slider viewportX;
    @FXML
    private Label viewportYLabel;
    @FXML
    private Slider viewportY;
    @FXML
    private Label viewportWidthLabel;
    @FXML
    private Slider viewportWidth;
    @FXML
    private Label viewportHeightLabel;
    @FXML
    private Slider viewportHeight;

    @FXML
    private ImageView rotatedView;
    @FXML
    private Label rotationOutput;
    @FXML
    private Label rotateLabel;
    @FXML
    private Slider rotate;
    @FXML
    private CheckBox mirror;

    private Image landscape;

    /// Creates the controller; called by the FXML loader.
    public ImageViewController() {
    }

    @FXML
    private void initialize() {
        this.landscape = createLandscape(IMAGE_WIDTH, IMAGE_HEIGHT);
        initScaledView();
        initPixelViews();
        initViewport();
        initRotatedView();
    }

    private void initScaledView() {
        this.scaledView.setImage(this.landscape);
        this.scaledView.fitWidthProperty().bind(this.fitWidth.valueProperty());
        this.scaledView.fitHeightProperty().bind(this.fitHeight.valueProperty());
        this.scaledView.preserveRatioProperty().bind(this.preserveRatio.selectedProperty());
        this.scaledView.smoothProperty().bind(this.smooth.selectedProperty());
        this.fitWidthLabel.textProperty().bind(this.fitWidth.valueProperty().asString("Fit width: %.0f"));
        this.fitHeightLabel.textProperty().bind(this.fitHeight.valueProperty().asString("Fit height: %.0f"));
        this.scaledView.layoutBoundsProperty().subscribe((_, newValue) -> this.scaledOutput.setText(
                "Image %d × %d px, displayed at %.0f × %.0f px".formatted(IMAGE_WIDTH, IMAGE_HEIGHT,
                        newValue.getWidth(), newValue.getHeight())));
        this.scaledOutput.setText("Image %d × %d px".formatted(IMAGE_WIDTH, IMAGE_HEIGHT));
    }

    private void initPixelViews() {
        final var pixelArt = createPixelArt();
        this.smoothPixelView.setImage(pixelArt);
        this.sharpPixelView.setImage(pixelArt);
    }

    private void initViewport() {
        this.thumbnailView.setImage(this.landscape);
        this.viewportView.setImage(this.landscape);
        this.viewportMarker.getStrokeDashArray().setAll(6.0, 4.0);
        this.viewportMarker.setMouseTransparent(true);
        final Runnable viewportUpdater = () -> updateViewport();
        for (final var slider : new Slider[] {this.viewportX, this.viewportY, this.viewportWidth,
                                              this.viewportHeight}) {
            slider.valueProperty().subscribe(viewportUpdater);
        }
        updateViewport();
    }

    private void initRotatedView() {
        this.rotatedView.setImage(this.landscape);
        this.rotatedView.rotateProperty().bind(this.rotate.valueProperty());
        this.rotatedView.scaleXProperty().bind(this.mirror.selectedProperty().map(selected -> selected ? -1.0 : 1.0));
        this.rotateLabel.textProperty().bind(this.rotate.valueProperty().asString("Rotate: %.0f°"));
        this.rotationOutput.setText("Showing the generated landscape.");
    }

    private void updateViewport() {
        final var x = Math.min(this.viewportX.getValue(), IMAGE_WIDTH - 1);
        final var y = Math.min(this.viewportY.getValue(), IMAGE_HEIGHT - 1);
        final var width = Math.min(this.viewportWidth.getValue(), IMAGE_WIDTH - x);
        final var height = Math.min(this.viewportHeight.getValue(), IMAGE_HEIGHT - y);
        this.viewportView.setViewport(new Rectangle2D(x, y, width, height));

        final var scale = this.thumbnailView.getFitWidth() / IMAGE_WIDTH;
        this.viewportMarker.setX(x * scale);
        this.viewportMarker.setY(y * scale);
        this.viewportMarker.setWidth(width * scale);
        this.viewportMarker.setHeight(height * scale);

        this.viewportXLabel.setText("X: %.0f".formatted(x));
        this.viewportYLabel.setText("Y: %.0f".formatted(y));
        this.viewportWidthLabel.setText("Width: %.0f".formatted(width));
        this.viewportHeightLabel.setText("Height: %.0f".formatted(height));
        this.viewportOutput.setText("Viewport %.0f, %.0f, %.0f × %.0f".formatted(x, y, width, height));
    }

    @FXML
    private void onSnapshot() {
        final var background = new Rectangle(240, 160);
        background.setArcWidth(24);
        background.setArcHeight(24);
        background.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#3d8fd1")), new Stop(1, Color.web("#b06ad1"))));
        final var circle = new Circle(60, 80, 40, Color.web("#e5734b"));
        final var triangle = new Polygon(130, 120, 175, 40, 220, 120);
        triangle.setFill(Color.web("#56b16a"));
        final var text = new Text(20, 148, "snapshot()");
        text.setFont(Font.font("System", FontWeight.BOLD, 16));
        text.setFill(Color.WHITE);
        final var shapes = new Group(background, circle, triangle, text);

        final var parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        final var snapshot = shapes.snapshot(parameters, null);
        this.rotatedView.setImage(snapshot);
        this.rotationOutput.setText("Showing a snapshot of %.0f × %.0f px.".formatted(
                snapshot.getWidth(), snapshot.getHeight()));
    }

    @FXML
    private void onResetImage() {
        this.rotatedView.setImage(this.landscape);
        this.rotationOutput.setText("Showing the generated landscape.");
    }

    /// Paints a simple sunset landscape pixel by pixel.
    private static Image createLandscape(final int width, final int height) {
        final var image = new WritableImage(width, height);
        final var writer = image.getPixelWriter();
        final var sunX = width * 0.7;
        final var sunY = height * 0.55;
        final var sunRadius = height * 0.14;
        final var skyTop = Color.rgb(28, 42, 102);
        final var skyHorizon = Color.rgb(246, 152, 96);
        final var sun = Color.rgb(255, 228, 150);
        final var farMountains = Color.rgb(92, 62, 112);
        final var nearMountains = Color.rgb(44, 32, 66);
        final var water = Color.rgb(54, 70, 128);

        for (var x = 0; x < width; x++) {
            final var far = height * 0.52 + 26 * Math.sin(x / 47.0) + 12 * Math.sin(x / 17.0 + 1);
            final var near = height * 0.68 + 18 * Math.sin(x / 33.0 + 2) + 7 * Math.sin(x / 9.0);
            for (var y = 0; y < height; y++) {
                final Color color;
                if (y > height * 0.86) {
                    final var t = (y - height * 0.86) / (height * 0.14);
                    final var glitter = Math.abs(x - sunX) < 40 * (1 - t) + 10 && (y % 6 < 2);
                    color = glitter ? sun.interpolate(water, t) : water.interpolate(Color.BLACK, t * 0.5);
                } else if (y > near) {
                    color = nearMountains;
                } else if (y > far) {
                    color = farMountains.interpolate(nearMountains, (y - far) / Math.max(1, near - far) * 0.6);
                } else if (Math.hypot(x - sunX, y - sunY) < sunRadius) {
                    color = sun;
                } else {
                    color = skyTop.interpolate(skyHorizon, Math.min(1, (double) y / (height * 0.6)));
                }
                writer.setColor(x, y, color);
            }
        }
        return image;
    }

    /// Creates a 16 × 16 heart from [#PIXEL_ART].
    private static Image createPixelArt() {
        final var image = new WritableImage(16, 16);
        final var writer = image.getPixelWriter();
        for (var y = 0; y < 16; y++) {
            for (var x = 0; x < 16; x++) {
                final var color = switch (PIXEL_ART[y].charAt(x)) {
                    case 'X' -> Color.rgb(60, 20, 30);
                    case 'R' -> Color.rgb(217, 83, 79);
                    case 'W' -> Color.WHITE;
                    default -> Color.TRANSPARENT;
                };
                writer.setColor(x, y, color);
            }
        }
        return image;
    }
}
