package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.util.StringConverter;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/// Demo page for [Spinner]: integer, double and list value factories and an editable spinner with the
/// different arrow style classes.
public class SpinnerController {

    private static final String DEFAULT_STYLE = "(default)";
    private static final List<String> ARROW_STYLES = List.of(
            Spinner.STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL,
            Spinner.STYLE_CLASS_ARROWS_ON_LEFT_VERTICAL,
            Spinner.STYLE_CLASS_ARROWS_ON_LEFT_HORIZONTAL,
            Spinner.STYLE_CLASS_SPLIT_ARROWS_VERTICAL,
            Spinner.STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL);

    @FXML
    private Spinner<Integer> intSpinner;
    @FXML
    private Label intOutput;
    @FXML
    private CheckBox disableInt;
    @FXML
    private CheckBox wrapInt;
    @FXML
    private Spinner<Double> doubleSpinner;
    @FXML
    private Label doubleOutput;
    @FXML
    private Spinner<String> listSpinner;
    @FXML
    private Label listOutput;
    @FXML
    private Spinner<Integer> editableSpinner;
    @FXML
    private Label editableOutput;
    @FXML
    private CheckBox editable;
    @FXML
    private ComboBox<String> arrowStyle;

    /// Creates the controller; called by the FXML loader.
    public SpinnerController() {
    }

    @FXML
    private void initialize() {
        initIntSpinner();
        initDoubleSpinner();
        initListSpinner();
        initEditableSpinner();
    }

    private void initIntSpinner() {
        final var intFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 50, 5);
        intFactory.wrapAroundProperty().bind(this.wrapInt.selectedProperty());
        this.intSpinner.setValueFactory(intFactory);
        this.intSpinner.disableProperty().bind(this.disableInt.selectedProperty());
        this.intOutput.textProperty().bind(this.intSpinner.valueProperty().asString("Value: %d"));
    }

    private void initDoubleSpinner() {
        this.doubleSpinner.setValueFactory(new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 10, 2.5, 0.25));
        this.doubleOutput.textProperty()
                .bind(this.doubleSpinner.valueProperty().asString(Locale.ROOT, "Value: %.2f"));
    }

    private void initListSpinner() {
        final var days = Arrays.stream(DayOfWeek.values())
                .map(day -> day.getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                .toList();
        final var listFactory =
                new SpinnerValueFactory.ListSpinnerValueFactory<String>(FXCollections.observableArrayList(days));
        listFactory.setWrapAround(true);
        this.listSpinner.setValueFactory(listFactory);
        this.listOutput.textProperty().bind(this.listSpinner.valueProperty().asString("Selected: %s"));
    }

    private void initEditableSpinner() {
        final var editableFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1000, 42);
        editableFactory.setConverter(new RevertingConverter());
        this.editableSpinner.setValueFactory(editableFactory);
        this.editableSpinner.editableProperty().bind(this.editable.selectedProperty());
        this.editableOutput.textProperty().bind(this.editableSpinner.valueProperty().asString("Committed value: %d"));

        this.arrowStyle.getItems().add(DEFAULT_STYLE);
        this.arrowStyle.getItems().addAll(ARROW_STYLES);
        this.arrowStyle.setValue(DEFAULT_STYLE);
        this.arrowStyle.valueProperty().subscribe((_, newStyle) -> {
            this.editableSpinner.getStyleClass().removeAll(ARROW_STYLES);
            if (newStyle != null && !DEFAULT_STYLE.equals(newStyle)) {
                this.editableSpinner.getStyleClass().add(newStyle);
            }
        });
    }

    /// Converts the typed text; text that is no number is replaced with the current value of the spinner.
    private final class RevertingConverter extends StringConverter<Integer> {

        @Override
        public String toString(final Integer value) {
            return value == null ? "" : value.toString();
        }

        @Override
        public Integer fromString(final String text) {
            try {
                return Integer.valueOf(text.strip());
            } catch (NumberFormatException _) {
                SpinnerController.this.editableSpinner.cancelEdit();
                return SpinnerController.this.editableSpinner.getValue();
            }
        }
    }
}
