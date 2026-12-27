package name.ulbricht.javafx.gallery;

import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.chrono.Chronology;
import java.time.chrono.IsoChronology;
import java.time.chrono.ThaiBuddhistChronology;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Checks that the pages show the same numbers and dates on a system with another default locale.
class PageLocaleTest extends PageTest {

    private Locale defaultLocale;

    @BeforeEach
    void useGermanLocale() {
        this.defaultLocale = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(this.defaultLocale);
    }

    @ParameterizedTest
    @CsvSource({
        "slider, simpleOutput, Value: 40.0",
        "spinner, doubleOutput, Value: 2.50",
        "split-pane, positionLabel, Divider position: 0.50"})
    void numbersDoNotDependOnTheDefaultLocale(final String page, final String label, final String expected)
            throws Exception {
        onPage(page, () -> assertEquals(expected, this.<Label>node(label).getText()));
    }

    @Test
    void datePickerShowsAndParsesTheDatesOfEveryChronology() throws Exception {
        onPage("date-picker", () -> {
            final var picker = this.<DatePicker>node("formatPicker");
            final var chronology = this.<ComboBox<Chronology>>node("chronology");
            final var date = LocalDate.of(2026, 12, 16);
            picker.setValue(date);
            assertEquals("yyyy-MM-dd", picker.getPromptText());
            for (final var item : chronology.getItems()) {
                chronology.setValue(item);
                final var text = picker.getEditor().getText();
                assertEquals(date, picker.getConverter().fromString(text), text);
            }
            chronology.setValue(ThaiBuddhistChronology.INSTANCE);
            assertEquals("16 December 2569 BE", picker.getEditor().getText());
            assertEquals("d MMMM y G", picker.getPromptText());
            picker.getEditor().setText("21 December 2569 BE");
            picker.commitValue();
            assertEquals(LocalDate.of(2026, 12, 21), picker.getValue());

            chronology.setValue(IsoChronology.INSTANCE);
            assertEquals("2026-12-21", picker.getEditor().getText());
            assertEquals("yyyy-MM-dd", picker.getPromptText());
        });
    }
}
