package name.ulbricht.javafx.gallery.pages.text;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/// Demo page for [TextArea]: wrapping and editability, font size and programmatic editing.
public class TextAreaController {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    @FXML
    private TextArea simpleArea;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox wrapText;
    @FXML
    private CheckBox editable;
    @FXML
    private CheckBox disableArea;
    @FXML
    private TextArea fontArea;
    @FXML
    private Label fontSizeTitle;
    @FXML
    private Slider fontSize;
    @FXML
    private TextArea editArea;
    @FXML
    private Label editOutput;

    private int lineCounter;

    /// Creates the controller; called by the FXML loader.
    public TextAreaController() {
    }

    @FXML
    private void initialize() {
        this.simpleArea.wrapTextProperty().bind(this.wrapText.selectedProperty());
        this.simpleArea.editableProperty().bind(this.editable.selectedProperty());
        this.simpleArea.disableProperty().bind(this.disableArea.selectedProperty());
        this.simpleArea.textProperty().subscribe(_ -> updateSimpleOutput());

        this.fontSize.valueProperty().subscribe(_ -> applyFontSize());

        final Runnable caretListener = () -> updateEditOutput();
        this.editArea.caretPositionProperty().subscribe(caretListener);
        this.editArea.selectionProperty().subscribe(caretListener);
        updateEditOutput();
    }

    private void updateSimpleOutput() {
        final var text = this.simpleArea.getText();
        final var lines = text.isEmpty() ? 0 : text.chars().filter(c -> c == '\n').count() + 1;
        this.simpleOutput.setText(text.length() + " characters, " + lines + " line(s)");
    }

    private void applyFontSize() {
        final var size = (int) Math.round(this.fontSize.getValue());
        this.fontArea.setStyle("-fx-font-size: " + size + "px;");
        this.fontSizeTitle.setText("Font size: " + size + " px");
    }

    private void updateEditOutput() {
        final var selection = this.editArea.getSelection();
        this.editOutput.setText("Caret position: " + this.editArea.getCaretPosition()
                + (selection.getLength() > 0 ? ", selected: " + selection.getLength() + " character(s)" : ""));
    }

    @FXML
    private void onInsert() {
        this.editArea.insertText(this.editArea.getCaretPosition(), "[" + LocalTime.now().format(TIME) + "]");
        this.editArea.requestFocus();
    }

    @FXML
    private void onAppend() {
        this.lineCounter++;
        this.editArea.appendText("\nAppended line " + this.lineCounter);
        this.editArea.requestFocus();
    }

    @FXML
    private void onSelectAll() {
        this.editArea.selectAll();
        this.editArea.requestFocus();
    }

    @FXML
    private void onUpperCase() {
        final var selection = this.editArea.getSelection();
        if (selection.getLength() > 0) {
            final var upperCase = this.editArea.getSelectedText().toUpperCase(Locale.ROOT);
            this.editArea.replaceSelection(upperCase);
            this.editArea.selectRange(selection.getStart(), selection.getStart() + upperCase.length());
        }
        this.editArea.requestFocus();
    }

    @FXML
    private void onUndo() {
        this.editArea.undo();
        this.editArea.requestFocus();
    }

    @FXML
    private void onClear() {
        this.editArea.clear();
        this.editArea.requestFocus();
    }
}
