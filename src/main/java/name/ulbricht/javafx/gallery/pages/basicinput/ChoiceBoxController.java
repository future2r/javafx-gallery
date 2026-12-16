package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

/// Demo page for [ChoiceBox]: basic usage, a [StringConverter] and separators.
public class ChoiceBoxController {

    @FXML
    private ChoiceBox<String> simpleChoice;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox disableChoice;
    @FXML
    private ChoiceBox<Locale> localeChoice;
    @FXML
    private Label localeOutput;
    @FXML
    private ChoiceBox<Object> separatorChoice;
    @FXML
    private Label separatorOutput;

    /// Creates the controller; called by the FXML loader.
    public ChoiceBoxController() {
    }

    @FXML
    private void initialize() {
        this.simpleChoice.getItems().setAll("Small", "Medium", "Large", "Extra large");
        this.simpleChoice.disableProperty().bind(this.disableChoice.selectedProperty());
        this.simpleChoice.valueProperty().subscribe((_, value) ->
                this.simpleOutput.setText("You selected: " + value));
        this.simpleChoice.setValue("Medium");

        this.localeChoice.getItems().setAll(Locale.US, Locale.UK, Locale.GERMANY, Locale.FRANCE, Locale.ITALY,
                Locale.of("es", "ES"), Locale.JAPAN, Locale.KOREA);
        this.localeChoice.setConverter(new StringConverter<>() {
            @Override
            public String toString(final Locale locale) {
                return locale == null ? "" : locale.getDisplayName(Locale.ENGLISH);
            }

            @Override
            public Locale fromString(final String text) {
                return null; // not editable
            }
        });
        this.localeChoice.valueProperty().subscribe((_, locale) -> {
            if (locale != null) {
                this.localeOutput.setText("Today: " + DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
                        .withLocale(locale).format(LocalDate.now()));
            }
        });
        this.localeChoice.setValue(Locale.US);

        this.separatorChoice.getItems().setAll("New", "Open…", new Separator(), "Save", "Save as…",
                new Separator(), "Close");
        this.separatorChoice.valueProperty().subscribe((_, value) ->
                this.separatorOutput.setText(value == null ? "Nothing selected." : "You selected: " + value));
        this.separatorChoice.setValue("New");
    }
}
