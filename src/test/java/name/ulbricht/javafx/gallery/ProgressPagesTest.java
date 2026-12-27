package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks the background tasks on the progress pages.
class ProgressPagesTest extends PageTest {

    @ParameterizedTest
    @ValueSource(strings = {"progress-bar", "progress-indicator"})
    void leavingTheProgressPagesCancelsTheTask(final String id) throws Exception {
        onPage(id, () -> {
            this.<Button>node("startButton").fire();
            assertEquals("Task running …", this.<Label>node("taskOutput").getText());
            ((Disposable) controller()).dispose();
            assertEquals("Task cancelled.", this.<Label>node("taskOutput").getText());
            assertFalse(node("startButton").isDisabled());
            assertTrue(node("cancelButton").isDisabled());
        });
    }
}
