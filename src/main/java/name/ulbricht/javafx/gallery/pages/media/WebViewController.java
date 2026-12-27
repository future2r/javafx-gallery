package name.ulbricht.javafx.gallery.pages.media;

import name.ulbricht.javafx.gallery.pages.PageSupport;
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

import java.util.Objects;
import java.util.regex.Pattern;

/// Controller of the WebView demo page: a small browser with history, zoom and loading state, and the interaction
/// between Java and JavaScript via [WebEngine#executeScript(String)] and [WebEngine#setOnAlert].
///
/// A JavaScript-to-Java bridge object (`JSObject.setMember`) is deliberately not used: it would require the
/// bridge's package to be exported to `javafx.web`.
public class WebViewController implements Disposable {

    private static final String SAMPLE = "/name/ulbricht/javafx/gallery/web/sample.html";
    /// Addresses without `//` after the scheme, such as that of the sample page in a jar file or a runtime image.
    private static final Pattern LOCAL_ADDRESS = Pattern.compile("(about|data|file|jar|jrt):.*");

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
        initBrowser();
        initScriptView();
    }

    // --- Example 1 ---------------------------------------------------------------------------------------------

    private void initBrowser() {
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
    }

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
        if (!address.contains("://") && !LOCAL_ADDRESS.matcher(address).matches()) {
            address = "https://" + address;
        }
        this.browser.getEngine().load(address);
    }

    @FXML
    private void onHome() {
        loadSample(this.browser.getEngine());
    }

    // --- Example 2 ---------------------------------------------------------------------------------------------

    private void initScriptView() {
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
        execute("setAccent('" + PageSupport.toWeb(color) + "')");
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
                case '\u2028' -> js.append("\\u2028");
                case '\u2029' -> js.append("\\u2029");
                case '<' -> js.append("\\x3c");
                default -> js.append(c);
            }
        }
        return js.append('\'').toString();
    }

    private static void loadSample(final WebEngine engine) {
        engine.load(Objects.requireNonNull(WebViewController.class.getResource(SAMPLE)).toExternalForm());
    }

    @Override
    public void dispose() {
        // stop scripts and animations of the loaded pages
        this.browser.getEngine().loadContent("");
        this.scriptView.getEngine().loadContent("");
    }
}
