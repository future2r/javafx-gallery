package name.ulbricht.javafx.gallery;

import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks the controls of the running animations on the pages for transitions and timelines.
class AnimationPagesTest extends PageTest {

    @Test
    void playingTheTransitionsAgainResetsTheBoxes() throws Exception {
        onPage("transitions", () -> {
            final var boxes = this.<Pane>node("groupStage").getChildren();
            // the last buttons with these texts belong to the group, the first ones to the single transition
            final var play = buttons("Play").getLast();
            play.fire();
            buttons("Stop").getLast().fire();
            boxes.forEach(box -> box.setTranslateX(400));
            play.fire();
            assertEquals(30, boxes.getLast().getTranslateX());
        });
    }

    @Test
    void stoppedAnimationTimerShowsNoFrameRate() throws Exception {
        onPage("timeline", () -> {
            this.<CheckBox>node("timerRunning").setSelected(false);
            assertEquals("Stopped.", this.<Label>node("fpsOutput").getText());
        });
    }

    @Test
    void timelineShowsTheRateWhilePaused() throws Exception {
        onPage("timeline", () -> {
            fire("Pause");
            this.<Slider>node("rate").setValue(2.5);
            final var output = this.<Label>node("keyFrameOutput").getText();
            assertTrue(output.endsWith("rate: 2.50"), output);
        });
    }
}
