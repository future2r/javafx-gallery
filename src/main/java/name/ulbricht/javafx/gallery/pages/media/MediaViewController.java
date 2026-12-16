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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;

/// Controller of the MediaView demo page: plays the bundled example video with play/pause/stop, seeking, volume,
/// mute, loop and playback rate. The [MediaPlayer] is prepared when the page opens (without autoplay) and
/// disposed when the page is left.
public class MediaViewController implements Disposable {

    private static final String VIDEO = "/name/ulbricht/javafx/gallery/media/example.mp4";
    private static final Set<String> MEDIA_PROTOCOLS = Set.of("file", "jar", "http", "https");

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
    private Path tempCopy;
    private boolean updatingSlider;
    private int finishedCycles;

    /// Creates the controller; called by the FXML loader.
    public MediaViewController() {
    }

    @FXML
    private void initialize() {
        this.mediaView.setFitHeight(270);
        this.mediaView.preserveRatioProperty().bind(this.preserveRatioCheck.selectedProperty());
        this.mediaView.setOnError(event -> showError(event.getMediaError()));
        this.placeholder.managedProperty().bind(this.placeholder.visibleProperty());

        this.volumeLabel.textProperty()
                .bind(this.volumeSlider.valueProperty().multiply(100).asString("Volume: %.0f %%"));
        this.rateLabel.textProperty().bind(this.rateSlider.valueProperty().asString("Rate: %.2f×"));

        this.seekSlider.setMin(0);
        this.seekSlider.setMax(1);
        this.seekSlider.setDisable(true);
        this.stopButton.setDisable(true);
        this.seekSlider.valueProperty().subscribe((_, newValue) -> {
            if (!this.updatingSlider && this.player != null) {
                this.player.seek(Duration.seconds(newValue.doubleValue()));
            }
        });
        // Prepare the player right away (without autoplay): the first frame is shown and the first click on Play
        // starts playback immediately instead of racing against the still loading media.
        ensurePlayer();
    }

    @FXML
    private void onPlayPause() {
        if (!ensurePlayer()) {
            return;
        }
        switch (this.player.getStatus()) {
            case PLAYING -> this.player.pause();
            case HALTED, DISPOSED -> showError(this.player.getError());
            default -> this.player.play();
        }
    }

    @FXML
    private void onStop() {
        if (this.player != null) {
            this.player.stop();
        }
    }

    /// Creates the media player on first use. Returns `false` if the video could not be loaded.
    private boolean ensurePlayer() {
        if (this.player != null) {
            return true;
        }
        final Media media;
        try {
            media = new Media(resolveMediaUri());
            this.player = new MediaPlayer(media);
        } catch (final IOException | RuntimeException e) {
            showError(e);
            return false;
        }
        final var newPlayer = this.player;
        media.setOnError(() -> showError(media.getError()));
        newPlayer.setOnError(() -> showError(newPlayer.getError()));

        this.player.volumeProperty().bind(this.volumeSlider.valueProperty());
        this.player.muteProperty().bind(this.muteToggle.selectedProperty());
        this.player.rateProperty().bind(this.rateSlider.valueProperty());
        this.player.cycleCountProperty().bind(
                this.loopCheck.selectedProperty().map(loop -> loop ? MediaPlayer.INDEFINITE : 1));

        this.player.setOnReady(() -> {
            final var total = media.getDuration();
            this.seekSlider.setMax(Math.max(total.toSeconds(), 0.1));
            this.seekSlider.setDisable(false);
            this.stopButton.setDisable(false);
            this.placeholder.setVisible(false);
            this.durationLabel.setText("Duration: " + format(total));
            this.sizeLabel.setText("Video size: " + media.getWidth() + " × " + media.getHeight() + " px");
            updateTime(newPlayer.getCurrentTime());
            this.mediaOutput.setText("Loaded " + media.getSource());
        });
        this.player.statusProperty().subscribe((_, newStatus) ->
                this.playButton.setText(newStatus == Status.PLAYING ? "Pause" : "Play"));
        this.statusLabel.textProperty().bind(this.player.statusProperty().asString("Status: %s"));
        this.player.currentTimeProperty().subscribe((_, newTime) -> updateTime(newTime));
        this.player.bufferProgressTimeProperty().subscribe((_, newTime) ->
                this.bufferLabel.setText("Buffered: " + format(newTime)));
        this.player.setOnRepeat(() -> {
            this.finishedCycles++;
            this.cycleLabel.setText("Finished cycles: " + this.finishedCycles);
        });
        this.player.setOnEndOfMedia(() -> {
            this.finishedCycles++;
            this.cycleLabel.setText("Finished cycles: " + this.finishedCycles);
            newPlayer.stop();
        });

        this.mediaView.setMediaPlayer(this.player);
        this.placeholder.setText("Loading…");
        return true;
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
        this.timeLabel.setText(format(currentTime) + " / " + format(this.player.getTotalDuration()));
    }

    /// Media only understands file:, jar: and http(s): URLs. Inside a jlink image the resource has a jrt: URL, so it
    /// is copied to a temporary file first.
    private String resolveMediaUri() throws IOException {
        final var url = MediaViewController.class.getResource(VIDEO);
        if (url == null) {
            throw new IOException("Video resource not found: " + VIDEO);
        }
        if (MEDIA_PROTOCOLS.contains(url.getProtocol())) {
            return url.toExternalForm();
        }
        if (this.tempCopy == null) {
            final var copy = Files.createTempFile("javafx-gallery-", ".mp4");
            copy.toFile().deleteOnExit();
            try (var in = url.openStream()) {
                Files.copy(in, copy, StandardCopyOption.REPLACE_EXISTING);
            }
            this.tempCopy = copy;
        }
        return this.tempCopy.toUri().toString();
    }

    private void showError(final Throwable error) {
        final var message = error == null ? "unknown error"
                : error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
        this.mediaOutput.setText("Media error: " + message);
        this.placeholder.setText("The video could not be played.");
        this.placeholder.setVisible(true);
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
            this.statusLabel.textProperty().unbind();
            this.player.volumeProperty().unbind();
            this.player.muteProperty().unbind();
            this.player.rateProperty().unbind();
            this.player.cycleCountProperty().unbind();
            this.mediaView.setMediaPlayer(null);
            this.player.dispose();
            this.player = null;
        }
        if (this.tempCopy != null) {
            try {
                Files.deleteIfExists(this.tempCopy);
            } catch (IOException _) {
                // still in use – deleteOnExit() takes care of it
            }
            this.tempCopy = null;
        }
    }
}
