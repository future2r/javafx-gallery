package name.ulbricht.javafx.gallery;

import javafx.concurrent.Worker;
import javafx.scene.control.TextField;
import javafx.scene.web.WebView;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks that both examples on the WebView page show the sample page and work with it.
class WebViewPageTest extends PageTest {

    private static final Set<Worker.State> LOAD_ENDED = EnumSet.of(Worker.State.SUCCEEDED, Worker.State.FAILED,
            Worker.State.CANCELLED);

    @Test
    void webViewsShowTheSamplePage() throws Exception {
        loadSamplePages();
        FxThread.run(() -> {
            assertEquals("Hello from WebView", titleOf("browser"));
            assertEquals("Hello from WebView", titleOf("scriptView"));
        });
    }

    @Test
    void addressWithOneSlashStaysAFileAddress() throws Exception {
        loadSamplePages();
        FxThread.run(() -> {
            final var address = this.<TextField>node("addressField");
            address.setText(address.getText().replaceFirst("^file:/+", "file:/"));
            final var locations = new ArrayList<String>();
            this.<WebView>node("browser").getEngine().locationProperty().subscribe(location -> {
                locations.add(location);
            });
            fire("Go");
            assertTrue(locations.stream().allMatch(location -> location.startsWith("file:")), locations.toString());
        });
    }

    @Test
    void titleWithSpecialCharactersIsSetViaDom() throws Exception {
        loadSamplePages();
        FxThread.run(() -> {
            final var title = "It's a \\ <b>\u2028\u2029</b>";
            this.<TextField>node("titleField").setText(title);
            fire("Set title via DOM");
            assertEquals(title, titleOf("scriptView"));
        });
    }

    private void loadSamplePages() throws Exception {
        FxThread.run(() -> load("web-view"));
        for (final var id : List.of("browser", "scriptView")) {
            final var ended = FxThread.call(() -> becomes(
                    this.<WebView>node(id).getEngine().getLoadWorker().stateProperty(), LOAD_ENDED::contains));
            assertEquals(Worker.State.SUCCEEDED, ended.get(30, TimeUnit.SECONDS), id);
        }
    }

    /// Reads the title from the document in a WebView.
    private Object titleOf(final String webViewId) {
        return this.<WebView>node(webViewId).getEngine()
                .executeScript("document.getElementById('title').textContent");
    }
}
