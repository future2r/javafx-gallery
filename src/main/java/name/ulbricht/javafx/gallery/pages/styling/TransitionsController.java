package name.ulbricht.javafx.gallery.pages.styling;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.FillTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PathTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.StrokeTransition;
import javafx.animation.Transition;
import javafx.animation.TranslateTransition;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// Demo page for the ready-made [Transition]s, and for combining them with [SequentialTransition] and
/// [ParallelTransition].
public class TransitionsController implements Disposable {

    private enum Kind {
        FADE("FadeTransition"),
        TRANSLATE("TranslateTransition"),
        ROTATE("RotateTransition"),
        SCALE("ScaleTransition"),
        FILL("FillTransition"),
        STROKE("StrokeTransition"),
        PATH("PathTransition");

        private final String label;

        Kind(final String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return this.label;
        }
    }

    private static final Map<String, Interpolator> INTERPOLATORS = new LinkedHashMap<>();

    static {
        INTERPOLATORS.put("EASE_BOTH", Interpolator.EASE_BOTH);
        INTERPOLATORS.put("EASE_IN", Interpolator.EASE_IN);
        INTERPOLATORS.put("EASE_OUT", Interpolator.EASE_OUT);
        INTERPOLATORS.put("LINEAR", Interpolator.LINEAR);
        INTERPOLATORS.put("DISCRETE", Interpolator.DISCRETE);
        INTERPOLATORS.put("SPLINE(0.8, 0, 0.2, 1)", Interpolator.ofSpline(0.8, 0, 0.2, 1));
    }

    private static final Color FILL = Color.web("#3d8fd1");
    private static final Color FILL_TO = Color.web("#e5734b");
    private static final Color STROKE = Color.web("#1b4f7a");
    private static final Color STROKE_TO = Color.web("#ffd54f");
    private static final double NODE_SIZE = 60;

    @FXML
    private Pane singleStage;
    @FXML
    private Label singleOutput;
    @FXML
    private ComboBox<Kind> transitionType;
    @FXML
    private Slider duration;
    @FXML
    private Spinner<Integer> cycleCount;
    @FXML
    private CheckBox indefinite;
    @FXML
    private CheckBox autoReverse;
    @FXML
    private ComboBox<String> interpolator;

    @FXML
    private Pane groupStage;
    @FXML
    private Label groupOutput;
    @FXML
    private ToggleGroup groupMode;
    @FXML
    private RadioButton sequentialMode;
    @FXML
    private RadioButton parallelMode;
    @FXML
    private CheckBox groupAutoReverse;

    private final Rectangle node = new Rectangle(NODE_SIZE, NODE_SIZE);
    private final Path motionPath = new Path(
            new MoveTo(50, 110),
            new CubicCurveTo(160, -40, 380, 260, 510, 110));
    private Transition singleTransition;

    private final List<Rectangle> boxes = List.of(
            box(Color.web("#3d8fd1"), 20), box(Color.web("#e5734b"), 85), box(Color.web("#56b16a"), 150));
    private Transition groupTransition;

    /// Creates the controller; called by the FXML loader.
    public TransitionsController() {
    }

    @FXML
    private void initialize() {
        initSingle();
        initGroup();
    }

    // --- Example 1 -----------------------------------------------------------------------------------------

    private void initSingle() {
        this.node.setArcWidth(14);
        this.node.setArcHeight(14);
        this.node.setStrokeWidth(4);
        this.motionPath.setStroke(Color.GRAY);
        this.motionPath.getStrokeDashArray().setAll(6.0, 6.0);
        this.singleStage.getChildren().addAll(this.motionPath, this.node);

        this.transitionType.getItems().setAll(Kind.values());
        this.transitionType.setValue(Kind.TRANSLATE);
        this.interpolator.getItems().setAll(INTERPOLATORS.keySet());
        this.interpolator.setValue("EASE_BOTH");
        this.cycleCount.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 2));
        this.cycleCount.disableProperty().bind(this.indefinite.selectedProperty());

        this.transitionType.valueProperty().subscribe((_, _) -> invalidateSingle());
        this.duration.valueProperty().subscribe((_, _) -> invalidateSingle());
        this.cycleCount.valueProperty().subscribe((_, _) -> invalidateSingle());
        this.indefinite.selectedProperty().subscribe((_, _) -> invalidateSingle());
        this.autoReverse.selectedProperty().subscribe((_, _) -> invalidateSingle());
        this.interpolator.valueProperty().subscribe((_, _) -> invalidateSingle());
        invalidateSingle();
    }

    private void invalidateSingle() {
        if (this.singleTransition != null) {
            this.singleTransition.stop();
            this.singleTransition = null;
        }
        final var kind = this.transitionType.getValue();
        resetNode(kind);
        this.singleOutput.textProperty().unbind();
        this.singleOutput.setText(kind + " – press Play.");
    }

    private void resetNode(final Kind kind) {
        final var moving = kind == Kind.TRANSLATE || kind == Kind.PATH;
        this.node.setTranslateX(moving ? 30 : (this.singleStage.getPrefWidth() - NODE_SIZE) / 2);
        this.node.setTranslateY(80);
        this.node.setOpacity(1);
        this.node.setRotate(0);
        this.node.setScaleX(1);
        this.node.setScaleY(1);
        this.node.setFill(FILL);
        this.node.setStroke(STROKE);
        this.motionPath.setVisible(kind == Kind.PATH);
    }

    private Transition createSingle(final Kind kind) {
        final var length = Duration.seconds(this.duration.getValue());
        final var transition = switch (kind) {
            case FADE -> {
                final var fade = new FadeTransition(length, this.node);
                fade.setFromValue(1);
                fade.setToValue(0.1);
                yield fade;
            }
            case TRANSLATE -> {
                final var translate = new TranslateTransition(length, this.node);
                translate.setFromX(30);
                translate.setToX(this.singleStage.getPrefWidth() - NODE_SIZE - 30);
                yield translate;
            }
            case ROTATE -> {
                final var rotate = new RotateTransition(length, this.node);
                rotate.setByAngle(360);
                yield rotate;
            }
            case SCALE -> {
                final var scale = new ScaleTransition(length, this.node);
                scale.setToX(2.2);
                scale.setToY(2.2);
                yield scale;
            }
            case FILL -> new FillTransition(length, this.node, FILL, FILL_TO);
            case STROKE -> new StrokeTransition(length, this.node, STROKE, STROKE_TO);
            case PATH -> {
                final var path = new PathTransition(length, this.motionPath, this.node);
                path.setOrientation(PathTransition.OrientationType.ORTHOGONAL_TO_TANGENT);
                yield path;
            }
        };
        transition.setCycleCount(this.indefinite.isSelected() ? Animation.INDEFINITE : this.cycleCount.getValue());
        transition.setAutoReverse(this.autoReverse.isSelected());
        transition.setInterpolator(INTERPOLATORS.getOrDefault(this.interpolator.getValue(), Interpolator.EASE_BOTH));
        return transition;
    }

    @FXML
    private void onPlaySingle() {
        final var kind = this.transitionType.getValue();
        if (this.singleTransition == null || this.singleTransition.getStatus() == Animation.Status.STOPPED) {
            if (this.singleTransition != null) {
                resetNode(kind);
            }
            this.singleTransition = createSingle(kind);
            this.singleOutput.textProperty().bind(Bindings.concat(kind.toString(), " – status: ",
                    this.singleTransition.statusProperty()));
        }
        this.singleTransition.play();
    }

    @FXML
    private void onPauseSingle() {
        if (this.singleTransition != null) {
            this.singleTransition.pause();
        }
    }

    @FXML
    private void onStopSingle() {
        if (this.singleTransition != null) {
            this.singleTransition.stop();
        }
    }

    // --- Example 2 -----------------------------------------------------------------------------------------

    private static Rectangle box(final Color color, final double y) {
        final var box = new Rectangle(50, 50, color);
        box.setArcWidth(10);
        box.setArcHeight(10);
        box.setTranslateY(y);
        return box;
    }

    private void initGroup() {
        this.groupStage.getChildren().addAll(this.boxes);
        this.groupMode.selectedToggleProperty().subscribe((_, _) -> invalidateGroup());
        this.groupAutoReverse.selectedProperty().subscribe((_, _) -> invalidateGroup());
        invalidateGroup();
    }

    private void invalidateGroup() {
        if (this.groupTransition != null) {
            this.groupTransition.stop();
            this.groupTransition = null;
        }
        resetBoxes();
        this.groupOutput.textProperty().unbind();
        this.groupOutput.setText(modeName() + " – press Play.");
    }

    private void resetBoxes() {
        for (final var box : this.boxes) {
            box.setTranslateX(30);
            box.setRotate(0);
        }
    }

    private String modeName() {
        return this.parallelMode.isSelected() ? "ParallelTransition" : "SequentialTransition";
    }

    private Transition createGroup() {
        final var children = new Transition[this.boxes.size()];
        for (var i = 0; i < this.boxes.size(); i++) {
            final var box = this.boxes.get(i);
            final var move = new TranslateTransition(Duration.seconds(1), box);
            move.setFromX(30);
            move.setToX(this.groupStage.getPrefWidth() - 50 - 30);
            final var turn = new RotateTransition(Duration.seconds(1), box);
            turn.setFromAngle(0);
            turn.setToAngle(180);
            children[i] = new ParallelTransition(move, turn);
        }
        final var transition = this.sequentialMode.isSelected()
                ? new SequentialTransition(children)
                : new ParallelTransition(children);
        if (this.groupAutoReverse.isSelected()) {
            transition.setCycleCount(2);
            transition.setAutoReverse(true);
        }
        return transition;
    }

    @FXML
    private void onPlayGroup() {
        if (this.groupTransition == null || this.groupTransition.getStatus() == Animation.Status.STOPPED) {
            resetBoxes();
            this.groupTransition = createGroup();
            this.groupOutput.textProperty().bind(Bindings.concat(modeName(), " – status: ",
                    this.groupTransition.statusProperty()));
        }
        this.groupTransition.play();
    }

    @FXML
    private void onPauseGroup() {
        if (this.groupTransition != null) {
            this.groupTransition.pause();
        }
    }

    @FXML
    private void onStopGroup() {
        if (this.groupTransition != null) {
            this.groupTransition.stop();
        }
    }

    @Override
    public void dispose() {
        if (this.singleTransition != null) {
            this.singleTransition.stop();
        }
        if (this.groupTransition != null) {
            this.groupTransition.stop();
        }
    }
}
