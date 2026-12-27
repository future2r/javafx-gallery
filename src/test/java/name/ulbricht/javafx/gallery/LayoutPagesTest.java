package name.ulbricht.javafx.gallery;

import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SplitPane;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks the pages for layout containers.
class LayoutPagesTest extends PageTest {

    @Test
    void sidebarShowsAPageThatIsSelectedAgain() throws Exception {
        onPage("accordion", () -> {
            final var mail = this.<ListView<String>>field("mailList").getSelectionModel();
            final var calendar = this.<ListView<String>>field("calendarList").getSelectionModel();
            mail.select(0);
            calendar.select(0);
            assertEquals("Selected: Today", this.<Label>node("sidebarOutput").getText());
            mail.select(0);
            assertEquals("Selected: Inbox (3)", this.<Label>node("sidebarOutput").getText());
        });
    }

    @Test
    void splitPaneResizesWithThePage() throws Exception {
        onPage("split-pane", () -> {
            final var split = this.<SplitPane>node("split");
            final var width = split.getWidth();
            resize(1400, 800);
            assertTrue(split.getWidth() > width, split.getWidth() + " > " + width);
        });
    }

    @Test
    void splitPaneWatchesExactlyTheCurrentDividers() throws Exception {
        onPage("split-pane", () -> {
            final var outer = this.<SplitPane>node("outerSplit");
            final var inner = this.<SplitPane>node("innerSplit");
            final var output = this.<Label>node("nestedOutput");
            assertEquals(outer.getDividers().size() + inner.getDividers().size(), subscriptionCount());

            fire("Add pane");
            assertEquals(outer.getDividers().size() + inner.getDividers().size(), subscriptionCount());
            final var changes = countChanges(output);
            outer.getDividers().getLast().setPosition(0.9);
            assertEquals(1, changes.get());

            fire("Remove pane");
            assertEquals(outer.getDividers().size() + inner.getDividers().size(), subscriptionCount());
        });
    }

    private int subscriptionCount() throws ReflectiveOperationException {
        return this.<Map<?, ?>>field("dividerSubscriptions").size();
    }
}
