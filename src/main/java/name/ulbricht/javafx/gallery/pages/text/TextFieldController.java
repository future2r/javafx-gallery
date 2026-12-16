package name.ulbricht.javafx.gallery.pages.text;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.util.converter.IntegerStringConverter;

import java.util.Locale;
import java.util.function.UnaryOperator;

/// Demo page for [TextField]: basic usage, prompt text and alignment, and [TextFormatter]s for
/// numeric and upper-case input.
public class TextFieldController {

    private static final int MAX_UPPER_LENGTH = 10;

    @FXML
    private TextField simpleField;
    @FXML
    private Label liveOutput;
    @FXML
    private Label actionOutput;
    @FXML
    private CheckBox disableField;
    @FXML
    private CheckBox editableField;
    @FXML
    private TextField promptField;
    @FXML
    private TextField promptText;
    @FXML
    private ComboBox<Pos> alignment;
    @FXML
    private TextField numericField;
    @FXML
    private Label numericOutput;
    @FXML
    private TextField upperField;
    @FXML
    private Label upperOutput;

    /// Creates the controller; called by the FXML loader.
    public TextFieldController() {
    }

    @FXML
    private void initialize() {
        this.simpleField.disableProperty().bind(this.disableField.selectedProperty());
        this.simpleField.editableProperty().bind(this.editableField.selectedProperty());
        this.liveOutput.textProperty().bind(this.simpleField.textProperty().map(text -> "Text: \"" + text + "\""));

        this.promptField.promptTextProperty().bind(this.promptText.textProperty());
        this.alignment.getItems().setAll(Pos.CENTER_LEFT, Pos.CENTER, Pos.CENTER_RIGHT);
        this.alignment.setValue(Pos.CENTER_LEFT);
        this.promptField.alignmentProperty().bind(this.alignment.valueProperty());

        final UnaryOperator<TextFormatter.Change> digitsOnly =
                change -> change.getControlNewText().matches("\\d{0,9}") ? change : null;
        final var numberFormatter = new TextFormatter<Integer>(new IntegerStringConverter(), 0, digitsOnly);
        this.numericField.setTextFormatter(numberFormatter);
        numberFormatter.valueProperty().subscribe(value -> updateNumericOutput(value));

        final UnaryOperator<TextFormatter.Change> upperCase = change -> {
            final var text = change.getText().toUpperCase(Locale.ROOT);
            // the upper case may be longer, e.g. "SS" for "ß"
            final var growth = text.length() - change.getText().length();
            change.setText(text);
            change.selectRange(change.getAnchor() + growth, change.getCaretPosition() + growth);
            return change.getControlNewText().length() <= MAX_UPPER_LENGTH ? change : null;
        };
        this.upperField.setTextFormatter(new TextFormatter<String>(upperCase));
        this.upperOutput.textProperty().bind(this.upperField.lengthProperty()
                .asString("%d of " + MAX_UPPER_LENGTH + " characters"));
    }

    @FXML
    private void onSimpleAction() {
        this.actionOutput.setText("onAction fired with: " + this.simpleField.getText());
    }

    private void updateNumericOutput(final Integer value) {
        this.numericOutput.setText(value == null
                ? "Committed value: none"
                : "Committed value: " + value + " (doubled: " + (2L * value) + ")");
    }
}
