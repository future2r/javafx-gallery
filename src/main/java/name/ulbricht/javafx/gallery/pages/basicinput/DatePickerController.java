package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.chrono.Chronology;
import java.time.chrono.HijrahChronology;
import java.time.chrono.IsoChronology;
import java.time.chrono.JapaneseChronology;
import java.time.chrono.MinguoChronology;
import java.time.chrono.ThaiBuddhistChronology;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.Locale;

/// Demo page for [DatePicker]: basic usage, a day cell factory that disables dates, and custom
/// format/chronology.
public class DatePickerController {

    private static final DateTimeFormatter LONG_FORMAT =
            DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.ENGLISH);

    /// The date format of the calendar systems other than ISO. The default converter of the DatePicker does not convert
    /// the date in every locale and cannot always parse its own output.
    private static final String ERA_PATTERN = "d MMMM y G";

    @FXML
    private DatePicker simplePicker;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox disablePicker;
    @FXML
    private CheckBox editablePicker;
    @FXML
    private CheckBox weekNumbers;
    @FXML
    private DatePicker restrictedPicker;
    @FXML
    private Label restrictedOutput;
    @FXML
    private CheckBox blockWeekends;
    @FXML
    private DatePicker formatPicker;
    @FXML
    private Label formatOutput;
    @FXML
    private ComboBox<String> pattern;
    @FXML
    private ComboBox<Chronology> chronology;

    /// Creates the controller; called by the FXML loader.
    public DatePickerController() {
    }

    @FXML
    private void initialize() {
        initSimplePicker();
        initRestrictedPicker();
        initFormatPicker();
    }

    private void initSimplePicker() {
        this.simplePicker.disableProperty().bind(this.disablePicker.selectedProperty());
        this.simplePicker.editableProperty().bind(this.editablePicker.selectedProperty());
        this.simplePicker.showWeekNumbersProperty().bind(this.weekNumbers.selectedProperty());
        this.simplePicker.valueProperty().subscribe((_, date) ->
                this.simpleOutput.setText(date == null
                        ? "No date selected."
                        : "You selected " + LONG_FORMAT.format(date)));
    }

    private void initRestrictedPicker() {
        this.restrictedPicker.setDayCellFactory(_ -> new DateCell() {
            @Override
            public void updateItem(final LocalDate item, final boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    return;
                }
                final var weekend = item.getDayOfWeek() == DayOfWeek.SATURDAY
                        || item.getDayOfWeek() == DayOfWeek.SUNDAY;
                setDisable(item.isBefore(LocalDate.now())
                        || (weekend && DatePickerController.this.blockWeekends.isSelected()));
            }
        });
        this.restrictedPicker.valueProperty().subscribe((_, date) ->
                this.restrictedOutput.setText(date == null ? "" : "Appointment on " + LONG_FORMAT.format(date)));
        this.restrictedOutput.setText("Past dates cannot be selected.");
    }

    private void initFormatPicker() {
        this.pattern.getItems().setAll("yyyy-MM-dd", "dd.MM.yyyy", "MM/dd/yyyy", "d MMMM yyyy", "EEE, d MMM yy");
        this.pattern.valueProperty().subscribe((_, newPattern) -> applyPattern(newPattern));
        this.pattern.setValue("yyyy-MM-dd");

        this.chronology.getItems().setAll(IsoChronology.INSTANCE, JapaneseChronology.INSTANCE,
                ThaiBuddhistChronology.INSTANCE, MinguoChronology.INSTANCE, HijrahChronology.INSTANCE);
        this.chronology.setValue(IsoChronology.INSTANCE);
        this.chronology.valueProperty().subscribe((_, newChronology) -> {
            if (newChronology != null) {
                this.formatPicker.setChronology(newChronology);
                final var iso = newChronology == IsoChronology.INSTANCE;
                this.pattern.setDisable(!iso);
                if (iso) {
                    applyPattern(this.pattern.getValue());
                } else {
                    applyFormat(ERA_PATTERN, newChronology);
                }
            }
        });

        this.formatPicker.setValue(LocalDate.now());
        this.formatPicker.valueProperty().subscribe(_ -> updateFormatOutput());
    }

    private void applyPattern(final String newPattern) {
        if (newPattern != null) {
            applyFormat(newPattern, IsoChronology.INSTANCE);
        }
    }

    private void applyFormat(final String newPattern, final Chronology newChronology) {
        final var formatter = DateTimeFormatter.ofPattern(newPattern, Locale.ENGLISH).withChronology(newChronology);
        this.formatPicker.setPromptText(newPattern);
        this.formatPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(final LocalDate date) {
                return date == null ? "" : formatter.format(date);
            }

            @Override
            public LocalDate fromString(final String text) {
                if (text == null || text.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(text.trim(), formatter);
                } catch (DateTimeParseException _) {
                    return DatePickerController.this.formatPicker.getValue();
                }
            }
        });
        updateFormatOutput();
    }

    private void updateFormatOutput() {
        final var date = this.formatPicker.getValue();
        this.formatOutput.setText(date == null ? "No date" : "ISO value: " + date);
    }
}
