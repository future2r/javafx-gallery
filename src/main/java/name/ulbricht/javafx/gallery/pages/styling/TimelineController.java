package name.ulbricht.javafx.gallery.pages.styling;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/// Demo page for [Timeline]: key frame animations with interpolators and rate, periodic Timelines for a clock and
/// a stopwatch, and an [AnimationTimer] game loop.
public class TimelineController implements Disposable {

    private static final Map<String, Interpolator> INTERPOLATORS = new LinkedHashMap<>();

    static {
        INTERPOLATORS.put("EASE_BOTH", Interpolator.EASE_BOTH);
        INTERPOLATORS.put("LINEAR", Interpolator.LINEAR);
        INTERPOLATORS.put("EASE_IN", Interpolator.EASE_IN);
        INTERPOLATORS.put("EASE_OUT", Interpolator.EASE_OUT);
        INTERPOLATORS.put("SPLINE(0.5, 0, 0.1, 1)", Interpolator.ofSpline(0.5, 0, 0.1, 1));
        INTERPOLATORS.put("SPLINE(0.9, 0.1, 0.9, 0.1)", Interpolator.ofSpline(0.9, 0.1, 0.9, 0.1));
        INTERPOLATORS.put("DISCRETE", Interpolator.DISCRETE);
    }

    private static final Color PAPER = Color.web("#fbfbfd");
    private static final Color[] BALL_COLORS = {
            Color.web("#3d8fd1"), Color.web("#e5734b"), Color.web("#56b16a"), Color.web("#b06ad1"),
            Color.web("#ffb300"), Color.web("#d9534f")};

    @FXML
    private Pane keyFrameStage;
    @FXML
    private Label keyFrameOutput;
    @FXML
    private ComboBox<String> interpolator;
    @FXML
    private Slider rate;
    @FXML
    private CheckBox autoReverse;
    @FXML
    private CheckBox indefinite;

    @FXML
    private Label clockLabel;
    @FXML
    private Label stopwatchLabel;
    @FXML
    private Button stopwatchButton;
    @FXML
    private CheckBox showSeconds;
    @FXML
    private CheckBox twentyFourHours;

    @FXML
    private Canvas ballCanvas;
    @FXML
    private Label fpsOutput;
    @FXML
    private CheckBox timerRunning;
    @FXML
    private Slider ballCount;
    @FXML
    private CheckBox gravity;

    private final Circle circle = new Circle(40, 100, 20);
    private Timeline keyFrameTimeline;

    private Timeline clockTimeline;
    private Timeline stopwatchTimeline;
    private long stopwatchStartNanos;
    private long stopwatchAccumulatedNanos;

    private final Random random = new Random(23);
    private final List<Ball> balls = new ArrayList<>();
    private final AnimationTimer ballTimer = new BallTimer();

    /// Mutable state of one bouncing ball; positions and sizes are in pixels, velocities in pixels per second.
    private static final class Ball {
        private double x;
        private double y;
        private double velocityX;
        private double velocityY;
        private final double radius;
        private final Color color;

        Ball(final double radius, final Color color) {
            this.radius = radius;
            this.color = color;
        }
    }

    /// Creates the controller; called by the FXML loader.
    public TimelineController() {
    }

    @FXML
    private void initialize() {
        initKeyFrames();
        initClock();
        initBalls();
    }

    // --- Example 1 -----------------------------------------------------------------------------------------

    private void initKeyFrames() {
        this.keyFrameStage.getChildren().add(this.circle);
        this.interpolator.getItems().setAll(INTERPOLATORS.keySet());
        this.interpolator.setValue("EASE_BOTH");
        this.interpolator.valueProperty().subscribe((_, _) -> rebuildKeyFrameTimeline());
        this.autoReverse.selectedProperty().subscribe((_, _) -> rebuildKeyFrameTimeline());
        this.indefinite.selectedProperty().subscribe((_, _) -> rebuildKeyFrameTimeline());
        rebuildKeyFrameTimeline();
    }

    private void rebuildKeyFrameTimeline() {
        if (this.keyFrameTimeline != null) {
            this.keyFrameTimeline.stop();
            this.keyFrameTimeline.rateProperty().unbind();
        }
        final var curve = INTERPOLATORS.getOrDefault(this.interpolator.getValue(), Interpolator.EASE_BOTH);
        this.keyFrameTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(this.circle.translateXProperty(), 0),
                        new KeyValue(this.circle.radiusProperty(), 20),
                        new KeyValue(this.circle.fillProperty(), Color.web("#3d8fd1")),
                        new KeyValue(this.circle.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(this.circle.translateXProperty(), 240, curve),
                        new KeyValue(this.circle.radiusProperty(), 50, curve),
                        new KeyValue(this.circle.fillProperty(), Color.web("#e5734b"), curve),
                        new KeyValue(this.circle.opacityProperty(), 0.6, curve)),
                new KeyFrame(Duration.seconds(2),
                        new KeyValue(this.circle.translateXProperty(), 480, curve),
                        new KeyValue(this.circle.radiusProperty(), 20, curve),
                        new KeyValue(this.circle.fillProperty(), Color.web("#56b16a"), curve),
                        new KeyValue(this.circle.opacityProperty(), 1, curve)));
        this.keyFrameTimeline.setAutoReverse(this.autoReverse.isSelected());
        this.keyFrameTimeline.setCycleCount(this.indefinite.isSelected() ? Animation.INDEFINITE : 1);
        this.keyFrameTimeline.rateProperty().bind(this.rate.valueProperty());
        final var timeline = this.keyFrameTimeline;
        timeline.currentTimeProperty().subscribe((_, time) -> showKeyFrameState(timeline, time));
        timeline.statusProperty().subscribe((_, _) ->
                showKeyFrameState(timeline, timeline.getCurrentTime()));
        timeline.rateProperty().subscribe((_, _) ->
                showKeyFrameState(timeline, timeline.getCurrentTime()));
        showKeyFrameState(timeline, Duration.ZERO);
        timeline.play();
    }

    private void showKeyFrameState(final Timeline timeline, final Duration time) {
        this.keyFrameOutput.setText(String.format(Locale.ROOT, "Status: %s, current time: %.2f s, rate: %.2f",
                timeline.getStatus(), time.toSeconds(), timeline.getRate()));
    }

    @FXML
    private void onPlay() {
        this.keyFrameTimeline.play();
    }

    @FXML
    private void onPause() {
        this.keyFrameTimeline.pause();
    }

    @FXML
    private void onStop() {
        this.keyFrameTimeline.stop();
    }

    // --- Example 2 -----------------------------------------------------------------------------------------

    private void initClock() {
        this.clockTimeline = new Timeline(new KeyFrame(Duration.millis(200), _ -> updateClock()));
        this.clockTimeline.setCycleCount(Animation.INDEFINITE);
        this.showSeconds.selectedProperty().subscribe((_, _) -> updateClock());
        this.twentyFourHours.selectedProperty().subscribe((_, _) -> updateClock());
        updateClock();
        this.clockTimeline.play();

        this.stopwatchTimeline = new Timeline(new KeyFrame(Duration.millis(50), _ -> updateStopwatch()));
        this.stopwatchTimeline.setCycleCount(Animation.INDEFINITE);
    }

    private void updateClock() {
        final var seconds = this.showSeconds.isSelected() ? ":ss" : "";
        final var pattern = this.twentyFourHours.isSelected()
                ? "HH:mm" + seconds
                : "hh:mm" + seconds + " a";
        this.clockLabel.setText(LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH)));
    }

    @FXML
    private void onStartStopwatch() {
        if (this.stopwatchTimeline.getStatus() == Animation.Status.RUNNING) {
            this.stopwatchAccumulatedNanos += System.nanoTime() - this.stopwatchStartNanos;
            this.stopwatchTimeline.stop();
            this.stopwatchButton.setText("Start");
        } else {
            this.stopwatchStartNanos = System.nanoTime();
            this.stopwatchTimeline.play();
            this.stopwatchButton.setText("Stop");
        }
        updateStopwatch();
    }

    @FXML
    private void onResetStopwatch() {
        this.stopwatchAccumulatedNanos = 0;
        this.stopwatchStartNanos = System.nanoTime();
        updateStopwatch();
    }

    private void updateStopwatch() {
        var nanos = this.stopwatchAccumulatedNanos;
        if (this.stopwatchTimeline.getStatus() == Animation.Status.RUNNING) {
            nanos += System.nanoTime() - this.stopwatchStartNanos;
        }
        final var tenths = nanos / 100_000_000L;
        this.stopwatchLabel.setText(String.format(Locale.ROOT, "%02d:%02d.%d",
                tenths / 600, (tenths / 10) % 60, tenths % 10));
    }

    // --- Example 3 -----------------------------------------------------------------------------------------

    private void initBalls() {
        this.ballCount.valueProperty().subscribe((_, _) -> adjustBallCount());
        adjustBallCount();

        this.timerRunning.selectedProperty().subscribe((_, running) -> {
            if (running) {
                this.ballTimer.start();
            } else {
                this.ballTimer.stop();
                this.fpsOutput.setText("Stopped.");
            }
        });
        drawBalls();
        this.ballTimer.start();
    }

    /// The game loop: moves and draws the balls in every frame, and shows the frame rate once a second.
    private final class BallTimer extends AnimationTimer {

        private long previousFrame;
        private long measurementStart;
        private int frames;

        @Override
        public void handle(final long now) {
            if (this.previousFrame == 0) {
                this.previousFrame = now;
                this.measurementStart = now;
                return;
            }
            // limited, so that the balls do not jump after a delay
            final var seconds = Math.min(0.05, (now - this.previousFrame) / 1e9);
            this.previousFrame = now;
            moveBalls(seconds);
            drawBalls();
            this.frames++;
            if (now - this.measurementStart >= 1_000_000_000L) {
                showFrameRate(this.frames * 1e9 / (now - this.measurementStart));
                this.frames = 0;
                this.measurementStart = now;
            }
        }

        @Override
        public void stop() {
            super.stop();
            this.previousFrame = 0;
            this.frames = 0;
        }
    }

    private void showFrameRate(final double framesPerSecond) {
        this.fpsOutput.setText(String.format(Locale.ROOT, "%d balls, %.0f frames per second", this.balls.size(),
                framesPerSecond));
    }

    private void adjustBallCount() {
        final var count = (int) Math.round(this.ballCount.getValue());
        while (this.balls.size() > count) {
            this.balls.removeLast();
        }
        while (this.balls.size() < count) {
            final var radius = 8 + this.random.nextDouble() * 14;
            final var ball = new Ball(radius, BALL_COLORS[this.balls.size() % BALL_COLORS.length]);
            ball.x = radius + this.random.nextDouble() * (this.ballCanvas.getWidth() - 2 * radius);
            ball.y = radius + this.random.nextDouble() * (this.ballCanvas.getHeight() / 2);
            ball.velocityX = (this.random.nextDouble() - 0.5) * 400;
            ball.velocityY = (this.random.nextDouble() - 0.5) * 200;
            this.balls.add(ball);
        }
        drawBalls();
    }

    private void moveBalls(final double seconds) {
        for (final var ball : this.balls) {
            if (this.gravity.isSelected()) {
                ball.velocityY += 900 * seconds;
            }
            ball.x += ball.velocityX * seconds;
            ball.y += ball.velocityY * seconds;
            bounceOffWalls(ball);
            bounceOffCeilingAndFloor(ball);
        }
    }

    private void bounceOffWalls(final Ball ball) {
        final var right = this.ballCanvas.getWidth() - ball.radius;
        if (ball.x < ball.radius) {
            ball.x = ball.radius;
            ball.velocityX = Math.abs(ball.velocityX);
        } else if (ball.x > right) {
            ball.x = right;
            ball.velocityX = -Math.abs(ball.velocityX);
        }
    }

    private void bounceOffCeilingAndFloor(final Ball ball) {
        final var floor = this.ballCanvas.getHeight() - ball.radius;
        if (ball.y < ball.radius) {
            ball.y = ball.radius;
            ball.velocityY = Math.abs(ball.velocityY);
        } else if (ball.y > floor) {
            ball.y = floor;
            // lose a little energy on the floor, but keep bouncing
            final var minimumSpeed = this.gravity.isSelected() ? 450 : 0;
            ball.velocityY = -Math.max(Math.abs(ball.velocityY) * 0.9, minimumSpeed);
        }
    }

    private void drawBalls() {
        final var gc = this.ballCanvas.getGraphicsContext2D();
        gc.setFill(PAPER);
        gc.fillRect(0, 0, this.ballCanvas.getWidth(), this.ballCanvas.getHeight());
        for (final var ball : this.balls) {
            gc.setFill(ball.color);
            gc.fillOval(ball.x - ball.radius, ball.y - ball.radius, ball.radius * 2, ball.radius * 2);
        }
    }

    @Override
    public void dispose() {
        this.keyFrameTimeline.stop();
        this.clockTimeline.stop();
        this.stopwatchTimeline.stop();
        this.ballTimer.stop();
    }
}
