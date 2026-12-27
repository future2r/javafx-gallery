package name.ulbricht.javafx.gallery;

import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaPlayer.Status;
import javafx.scene.media.MediaView;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/// Checks the player on the MediaView page.
class MediaViewPageTest extends PageTest {

    @Test
    void mediaViewIsDisabledUntilThePlayerIsReady() throws Exception {
        onPage("media-view", () -> {
            assertTrue(node("playButton").isDisabled());
            assertTrue(node("stopButton").isDisabled());
            assertTrue(node("seekSlider").isDisabled());
            final var player = this.<MediaView>node("mediaView").getMediaPlayer();
            assertEquals(player == null ? "Status: (no player yet)" : "Status: UNKNOWN",
                    this.<Label>node("statusLabel").getText());
        });
    }

    /// Reports errors itself, since JavaFX rejects the video only now and then.
    @Test
    void mediaViewLoadsTheVideoAgainAfterAnError() throws Exception {
        loadMediaView();
        disposePage();
        onPage("media-view", () -> {
            final var view = this.<MediaView>node("mediaView");
            final var output = this.<Label>node("mediaOutput");
            final var first = view.getMediaPlayer();
            first.getOnError().run();
            final var second = view.getMediaPlayer();
            assertNotSame(first, second);
            assertEquals("", output.getText());
            assertTrue(node("seekSlider").isDisabled());
            first.getOnError().run();
            assertSame(second, view.getMediaPlayer(), "A replaced player must not count again");

            for (var attempt = 2; attempt < 10; attempt++) {
                view.getMediaPlayer().getOnError().run();
                assertEquals("", output.getText());
            }
            final var last = view.getMediaPlayer();
            last.getOnError().run();
            assertSame(last, view.getMediaPlayer());
            assertTrue(output.getText().startsWith("Media error: "), output.getText());
        });
    }

    @Test
    void mediaViewSeeksAndStops() throws Exception {
        loadMediaView();
        final var playing = FxThread.call(() -> {
            final var slider = this.<Slider>node("seekSlider");
            final var time = this.<Label>node("timeLabel");
            assertFalse(node("playButton").isDisabled());
            assertFalse(slider.isDisabled());
            slider.setValue(4);
            assertEquals("0:04 / 0:10", time.getText());
            fire("Stop");
            assertEquals(0, slider.getValue());
            assertEquals("0:00 / 0:10", time.getText());
            // the media library of JavaFX sometimes reports the end of the video at once, which must not stop it here
            this.<CheckBox>node("loopCheck").setSelected(true);
            fire("Play");
            return statusBecomes(Status.PLAYING);
        });
        playing.get(30, TimeUnit.SECONDS);
        final var stopped = FxThread.call(() -> {
            assertFalse(node("seekSlider").isDisabled());
            fire("Stop");
            return statusBecomes(Status.STOPPED);
        });
        stopped.get(30, TimeUnit.SECONDS);
        assertTrue(FxThread.call(() -> node("seekSlider").isDisabled()), "A stopped player cannot seek");
    }

    /// Calls the handler for the end of the video itself: repeating the video is up to JavaFX and takes too long here.
    @Test
    void mediaViewStopsAtTheEndOnlyWithoutLoop() throws Exception {
        loadMediaView();
        final var playing = FxThread.call(() -> {
            this.<CheckBox>node("loopCheck").setSelected(true);
            fire("Play");
            return statusBecomes(Status.PLAYING);
        });
        playing.get(30, TimeUnit.SECONDS);
        final var player = FxThread.call(() -> this.<MediaView>node("mediaView").getMediaPlayer());
        assertNull(player.getOnRepeat(), "JavaFX calls it in addition to onEndOfMedia, so cycles would count twice");
        final var stopped = FxThread.call(() -> {
            assertEndOfMediaCountsOneCycle(player);
            assertTrue(this.<Label>node("timeLabel").getText().endsWith(" / 0:10"));
            return statusBecomes(Status.STOPPED);
        });
        assertThrows(TimeoutException.class, () -> stopped.get(500, TimeUnit.MILLISECONDS));
        FxThread.run(() -> {
            this.<CheckBox>node("loopCheck").setSelected(false);
            assertEndOfMediaCountsOneCycle(player);
        });
        stopped.get(30, TimeUnit.SECONDS);
    }

    /// Loads the MediaView page, waits until its player is ready and mutes it, so that no test is heard. The media
    /// library of JavaFX sometimes rejects the valid video (`ERROR_MEDIA_INVALID`), with any player; the page is then
    /// loaded again.
    ///
    /// Skips the test if JavaFX cannot create any player, as on the Linux machines of GitHub; on Windows it must.
    /// Skips it also if the system has no decoder for the sound (AAC), as Windows Server on the machines of GitHub.
    private void loadMediaView() throws Exception {
        for (var attempt = 1; true; attempt++) {
            final var loading = FxThread.call(() -> {
                load("media-view");
                return becomes(this.<Label>node("mediaOutput").textProperty(), text -> !text.isEmpty());
            });
            final var output = loading.get(30, TimeUnit.SECONDS);
            if (output.startsWith("Loaded ")) {
                FxThread.run(() -> {
                    this.<ToggleButton>node("muteToggle").setSelected(true);
                    assertTrue(this.<MediaView>node("mediaView").getMediaPlayer().isMute());
                });
                return;
            }
            assumeTrue(System.getProperty("os.name").startsWith("Windows")
                    || !output.contains("Could not create player"), output);
            assumeFalse(output.contains("ERROR_MEDIA_AAC_FORMAT_UNSUPPORTED"), output);
            assertTrue(attempt < 60, output);
            disposePage();
            Thread.sleep(250);
        }
    }

    private CompletableFuture<String> statusBecomes(final Status status) {
        return becomes(this.<Label>node("statusLabel").textProperty(), ("Status: " + status)::equals);
    }

    private void assertEndOfMediaCountsOneCycle(final MediaPlayer player) {
        final var label = this.<Label>node("cycleLabel");
        final var prefix = "Finished cycles: ";
        final var before = Integer.parseInt(label.getText().substring(prefix.length()));
        player.getOnEndOfMedia().run();
        assertEquals(prefix + (before + 1), label.getText());
    }
}
