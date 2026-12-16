package name.ulbricht.javafx.gallery.pages.media;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;

/// Controller of the WebView demo page: a small browser with history, zoom and loading state, and the interaction
/// between Java and JavaScript via [WebEngine#executeScript(String)] and [WebEngine#setOnAlert].
///
/// A JavaScript-to-Java bridge object (`JSObject.setMember`) is deliberately not used: it would require the
/// bridge's package to be exported to `javafx.web`.
public class WebViewController implements Disposable {

    private static final String SAMPLE = "/name/ulbricht/javafx/gallery/web/sample.html";

    @FXML
    private Button backButton;
    @FXML
    private Button forwardButton;
    @FXML
    private TextField addressField;
    @FXML
    private WebView browser;
    @FXML
    private Label browserOutput;
    @FXML
    private Label zoomLabel;
    @FXML
    private Slider zoomSlider;
    @FXML
    private CheckBox javaScriptEnabled;
    @FXML
    private CheckBox contextMenuEnabled;

    @FXML
    private WebView scriptView;
    @FXML
    private TextField messageField;
    @FXML
    private Label scriptOutput;
    @FXML
    private ColorPicker accentPicker;
    @FXML
    private TextField titleField;

    /// Creates the controller; called by the FXML loader.
    public WebViewController() {
    }

    @FXML
    private void initialize() {
        // Example 1
        final var engine = this.browser.getEngine();
        final var history = engine.getHistory();
        this.backButton.disableProperty().bind(history.currentIndexProperty().lessThanOrEqualTo(0));
        this.forwardButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> history.getCurrentIndex() >= history.getEntries().size() - 1,
                history.currentIndexProperty(), history.getEntries()));
        engine.locationProperty().subscribe((_, newLocation) -> this.addressField.setText(newLocation));
        engine.getLoadWorker().stateProperty().subscribe((_, newState) -> {
            var text = "Load state: " + newState;
            if (newState == Worker.State.SUCCEEDED && engine.getTitle() != null) {
                text += " – \"" + engine.getTitle() + "\"";
            } else if (newState == Worker.State.FAILED && engine.getLoadWorker().getException() != null) {
                text += " – " + engine.getLoadWorker().getException().getMessage();
            }
            this.browserOutput.setText(text);
        });
        engine.setOnAlert(event -> this.browserOutput.setText("JavaScript alert: " + event.getData()));
        this.browser.zoomProperty().bind(this.zoomSlider.valueProperty());
        this.zoomLabel.textProperty().bind(this.zoomSlider.valueProperty().multiply(100).asString("Zoom: %.0f %%"));
        engine.javaScriptEnabledProperty().bind(this.javaScriptEnabled.selectedProperty());
        this.browser.contextMenuEnabledProperty().bind(this.contextMenuEnabled.selectedProperty());
        loadSample(engine);

        // Example 2
        final var scriptEngine = this.scriptView.getEngine();
        scriptEngine.setOnAlert(event -> this.scriptOutput.setText("Java received alert(): " + event.getData()));
        scriptEngine.getLoadWorker().stateProperty().subscribe((_, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                applyAccent();
            }
        });
        this.accentPicker.setValue(Color.web("#3d8fd1"));
        this.accentPicker.valueProperty().subscribe((_, _) -> applyAccent());
        loadSample(scriptEngine);
    }

    // --- Example 1 ---------------------------------------------------------------------------------------------

    @FXML
    private void onBack() {
        final var history = this.browser.getEngine().getHistory();
        if (history.getCurrentIndex() > 0) {
            history.go(-1);
        }
    }

    @FXML
    private void onForward() {
        final var history = this.browser.getEngine().getHistory();
        if (history.getCurrentIndex() < history.getEntries().size() - 1) {
            history.go(1);
        }
    }

    @FXML
    private void onReload() {
        this.browser.getEngine().reload();
    }

    @FXML
    private void onGo() {
        var address = Objects.requireNonNullElse(this.addressField.getText(), "").strip();
        if (address.isEmpty()) {
            return;
        }
        if (!address.contains("://") && !address.startsWith("about:") && !address.startsWith("data:")) {
            address = "https://" + address;
        }
        this.browser.getEngine().load(address);
    }

    @FXML
    private void onHome() {
        loadSample(this.browser.getEngine());
    }

    // --- Example 2 ---------------------------------------------------------------------------------------------

    @FXML
    private void onSendMessage() {
        final var result = execute("showMessage(" + toJsString(this.messageField.getText()) + ")");
        if (result != null) {
            this.scriptOutput.setText("showMessage() returned: " + result);
        }
    }

    @FXML
    private void onReadClicks() {
        final var result = execute("getClicks()");
        if (result != null) {
            this.scriptOutput.setText("getClicks() returned " + result + " (" + result.getClass().getSimpleName()
                    + ")");
        }
    }

    @FXML
    private void onSetTitle() {
        final var result = execute("document.getElementById('title').textContent = "
                + toJsString(this.titleField.getText()));
        if (result != null) {
            this.scriptOutput.setText("Heading set to: " + result);
        }
    }

    private void applyAccent() {
        final var color = Objects.requireNonNullElse(this.accentPicker.getValue(), Color.web("#3d8fd1"));
        final var hex = String.format(Locale.ROOT, "#%02x%02x%02x",
                Math.round(color.getRed() * 255), Math.round(color.getGreen() * 255),
                Math.round(color.getBlue() * 255));
        execute("setAccent('" + hex + "')");
    }

    /// Runs a script in the second WebView; JavaScript errors are shown in the output label.
    private Object execute(final String script) {
        try {
            return this.scriptView.getEngine().executeScript(script);
        } catch (final RuntimeException e) {
            // netscape.javascript.JSException, e.g. when the page is not loaded yet
            this.scriptOutput.setText("JavaScript error: " + e.getMessage());
            return null;
        }
    }

    /// Converts a Java string into a safely quoted JavaScript string literal.
    private static String toJsString(final String text) {
        final var js = new StringBuilder("'");
        for (final var c : (text == null ? "" : text).toCharArray()) {
            switch (c) {
                case '\'' -> js.append("\\'");
                case '\\' -> js.append("\\\\");
                case '\n' -> js.append("\\n");
                case '\r' -> js.append("\\r");
                case ' ' -> js.append("\\u2028");
                case ' ' -> js.append("\\u2029");
                case '<' -> js.append("\\x3c");
                default -> js.append(c);
            }
        }
        return js.append('\'').toString();
    }

    /// Loads the bundled sample page. WebEngine handles file: and jar: URLs itself; for other protocols (e.g. jrt:
    /// inside a jlink image) the HTML is read and passed as content.
    private void loadSample(final WebEngine engine) {
        final var url = WebViewController.class.getResource(SAMPLE);
        if (url == null) {
            engine.loadContent("<p>Sample page not found.</p>");
            return;
        }
        final var protocol = url.getProtocol();
        if ("file".equals(protocol) || "jar".equals(protocol)) {
            engine.load(url.toExternalForm());
            return;
        }
        try (var in = url.openStream()) {
            engine.loadContent(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (final IOException e) {
            engine.loadContent("<p>Could not read the sample page: " + e.getMessage() + "</p>");
        }
    }

    @Override
    public void dispose() {
        // stop scripts and animations of the loaded pages
        this.browser.getEngine().loadContent("");
        this.scriptView.getEngine().loadContent("");
    }
}
