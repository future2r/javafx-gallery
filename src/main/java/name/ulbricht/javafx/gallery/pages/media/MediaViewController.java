package name.ulbricht.javafx.gallery.pages.media;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaPlayer.Status;
import javafx.scene.media.MediaView;
import javafx.util.Duration;
import javafx.util.Subscription;

import java.util.Locale;
import java.util.Objects;

/// Controller of the MediaView demo page: plays the bundled example video with play/pause/stop, seeking, volume,
/// mute, loop and playback rate. The [MediaPlayer] is prepared when the page opens (without autoplay) and
/// disposed when the page is left.
public class MediaViewController implements Disposable {

    /// The audio track is needed: without one, JavaFX often rejects the video or ends it at once.
    private static final String VIDEO = "/name/ulbricht/javafx/gallery/media/example.mp4";
    /// How often the video is loaded before its error is shown: on Windows, JavaFX now and then rejects a valid video
    /// (`ERROR_MEDIA_INVALID`), but accepts it with another player.
    private static final int MAX_ATTEMPTS = 10;

    @FXML
    private MediaView mediaView;
    @FXML
    private Label placeholder;
    @FXML
    private Button playButton;
    @FXML
    private Button stopButton;
    @FXML
    private Slider seekSlider;
    @FXML
    private Label timeLabel;
    @FXML
    private Label mediaOutput;
    @FXML
    private Label volumeLabel;
    @FXML
    private Slider volumeSlider;
    @FXML
    private ToggleButton muteToggle;
    @FXML
    private Label rateLabel;
    @FXML
    private Slider rateSlider;
    @FXML
    private CheckBox loopCheck;
    @FXML
    private CheckBox preserveRatioCheck;

    @FXML
    private Label statusLabel;
    @FXML
    private Label durationLabel;
    @FXML
    private Label sizeLabel;
    @FXML
    private Label bufferLabel;
    @FXML
    private Label cycleLabel;

    private MediaPlayer player;
    private Subscription playerSubscription = Subscription.EMPTY;
    private int attempts;
    private boolean updatingSlider;
    private int finishedCycles;

    /// Creates the controller; called by the FXML loader.
    public MediaViewController() {
    }

    @FXML
    private void initialize() {
        this.mediaView.setFitHeight(270);
        this.mediaView.preserveRatioProperty().bind(this.preserveRatioCheck.selectedProperty());
        this.placeholder.managedProperty().bind(this.placeholder.visibleProperty());

        this.volumeLabel.textProperty()
                .bind(this.volumeSlider.valueProperty().multiply(100).asString("Volume: %.0f %%"));
        this.rateLabel.textProperty().bind(this.rateSlider.valueProperty().asString(Locale.ROOT, "Rate: %.2f×"));

        this.seekSlider.setMin(0);
        this.seekSlider.setMax(1);
        // enabled when the player is ready
        this.playButton.setDisable(true);
        this.seekSlider.setDisable(true);
        this.stopButton.setDisable(true);
        this.seekSlider.valueProperty().subscribe((_, newValue) -> {
            if (!this.updatingSlider && this.player != null) {
                final var time = Duration.seconds(newValue.doubleValue());
                this.player.seek(time);
                // before the first playback, the player does not report the new time
                updateTime(time);
            }
        });
        // Prepare the player right away (without autoplay): the first frame is shown and the first click on Play
        // starts playback immediately instead of racing against the still loading media.
        createPlayer();
    }

    @FXML
    private void onPlayPause() {
        switch (this.player.getStatus()) {
            case PLAYING -> this.player.pause();
            case HALTED, DISPOSED -> showError(this.player.getError());
            default -> this.player.play();
        }
    }

    @FXML
    private void onStop() {
        this.player.stop();
        updateTime(Duration.ZERO);
    }

    private void createPlayer() {
        this.attempts++;
        final Media media;
        try {
            media = new Media(Objects.requireNonNull(MediaViewController.class.getResource(VIDEO)).toExternalForm());
            this.player = new MediaPlayer(media);
        } catch (final RuntimeException e) {
            showError(e);
            return;
        }
        final var newPlayer = this.player;
        media.setOnError(() -> onError(newPlayer, media.getError()));
        newPlayer.setOnError(() -> onError(newPlayer, newPlayer.getError()));
        newPlayer.setOnReady(() -> onReady(newPlayer));
        newPlayer.setOnEndOfMedia(() -> onEndOfMedia(newPlayer));
        bindOptions();
        observePlayer();
        this.mediaView.setMediaPlayer(newPlayer);
    }

    private void bindOptions() {
        this.player.volumeProperty().bind(this.volumeSlider.valueProperty());
        this.player.muteProperty().bind(this.muteToggle.selectedProperty());
        this.player.rateProperty().bind(this.rateSlider.valueProperty());
        this.player.cycleCountProperty().bind(
                this.loopCheck.selectedProperty().map(loop -> loop ? MediaPlayer.INDEFINITE : 1));
    }

    private void observePlayer() {
        final var status = this.player.statusProperty().subscribe((_, newStatus) -> {
            this.playButton.setText(newStatus == Status.PLAYING ? "Pause" : "Play");
            // a stopped player ignores seek()
            this.seekSlider.setDisable(newStatus == Status.STOPPED || newStatus == Status.HALTED);
        });
        // the status is null until the player is ready
        this.statusLabel.textProperty().bind(this.player.statusProperty().orElse(Status.UNKNOWN)
                .map(value -> "Status: " + value));
        final var time = this.player.currentTimeProperty().subscribe((_, newTime) -> updateTime(newTime));
        final var buffer = this.player.bufferProgressTimeProperty().subscribe((_, newTime) ->
                this.bufferLabel.setText("Buffered: " + format(newTime)));
        this.playerSubscription = Subscription.combine(status, time, buffer);
    }

    private void onReady(final MediaPlayer readyPlayer) {
        final var media = readyPlayer.getMedia();
        final var total = media.getDuration();
        this.seekSlider.setMax(Math.max(total.toSeconds(), 0.1));
        this.playButton.setDisable(false);
        this.stopButton.setDisable(false);
        this.placeholder.setVisible(false);
        this.durationLabel.setText("Duration: " + format(total));
        this.sizeLabel.setText("Video size: " + media.getWidth() + " × " + media.getHeight() + " px");
        updateTime(readyPlayer.getCurrentTime());
        this.mediaOutput.setText("Loaded " + media.getSource());
    }

    /// Called at the end of the video, also after every cycle of a loop.
    private void onEndOfMedia(final MediaPlayer endedPlayer) {
        this.finishedCycles++;
        this.cycleLabel.setText("Finished cycles: " + this.finishedCycles);
        if (!this.loopCheck.isSelected()) {
            endedPlayer.stop();
        }
    }

    /// Loads the video again with a new player if it was never ready, and shows the error after the last attempt.
    private void onError(final MediaPlayer failed, final Throwable error) {
        if (failed != this.player) {
            // the medium and its player report the same error, and the player was replaced already
            return;
        }
        if (this.playButton.isDisabled() && this.attempts < MAX_ATTEMPTS) {
            dispose();
            createPlayer();
        } else {
            showError(error);
        }
    }

    private void updateTime(final Duration currentTime) {
        if (this.player == null || currentTime == null) {
            return;
        }
        if (!this.seekSlider.isValueChanging()) {
            this.updatingSlider = true;
            try {
                this.seekSlider.setValue(currentTime.toSeconds());
            } finally {
                this.updatingSlider = false;
            }
        }
        this.timeLabel.setText(format(currentTime) + " / " + format(this.player.getMedia().getDuration()));
    }

    private void showError(final Throwable error) {
        this.mediaOutput.setText("Media error: " + describe(error));
        this.placeholder.setText("The video could not be played.");
        this.placeholder.setVisible(true);
    }

    private static String describe(final Throwable error) {
        if (error == null) {
            return "unknown error";
        }
        return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
    }

    private static String format(final Duration duration) {
        if (duration == null || duration.isUnknown() || duration.isIndefinite()) {
            return "–:––";
        }
        final var seconds = (long) Math.floor(duration.toSeconds());
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }

    @Override
    public void dispose() {
        if (this.player != null) {
            this.playerSubscription.unsubscribe();
            this.statusLabel.textProperty().unbind();
            this.player.volumeProperty().unbind();
            this.player.muteProperty().unbind();
            this.player.rateProperty().unbind();
            this.player.cycleCountProperty().unbind();
            this.mediaView.setMediaPlayer(null);
            this.player.dispose();
            this.player = null;
        }
    }
}
