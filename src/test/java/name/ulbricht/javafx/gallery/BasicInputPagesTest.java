package name.ulbricht.javafx.gallery;

import javafx.event.ActionEvent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks how the examples on the pages for basic input react to their controls.
class BasicInputPagesTest extends PageTest {

    @Test
    void checkBoxOutputReactsOnce() throws Exception {
        onPage("check-box", () -> {
            final var output = this.<Label>node("twoStateOutput");
            assertEquals("Click the CheckBox.", output.getText());
            final var changes = countChanges(output);
            this.<CheckBox>node("twoState").setSelected(true);
            assertEquals("You checked the box.", output.getText());
            assertEquals(1, changes.get());
        });
    }

    @Test
    void selectAllFollowsItsOptions() throws Exception {
        onPage("check-box", () -> {
            final var selectAllOutput = this.<Label>node("selectAllOutput");
            assertEquals("1 of 3 options selected", selectAllOutput.getText());
            final var selectAllChanges = countChanges(selectAllOutput);
            this.<CheckBox>node("option2").setSelected(true);
            assertEquals("2 of 3 options selected", selectAllOutput.getText());
            assertEquals(1, selectAllChanges.get());
            assertTrue(this.<CheckBox>node("selectAll").isIndeterminate());
        });
    }

    @ParameterizedTest
    @CsvSource({
        "24, Font size: 24",
        "'', Please enter a size between 4 and 120.",
        "NaN, '\"NaN\" is not a number.'",
        "14d, '\"14d\" is not a number.'",
        "121, Please enter a size between 4 and 120.",
        "big, '\"big\" is not a number.'"})
    void comboBoxChecksTheFontSize(final String input, final String expected) throws Exception {
        onPage("combo-box", () -> {
            this.<ComboBox<String>>node("sizeCombo").setValue(input);
            assertEquals(expected, this.<Label>node("sizeOutput").getText());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "", "7.5"})
    void spinnerRevertsInvalidInput(final String input) throws Exception {
        onPage("spinner", () -> {
            final var spinner = this.<Spinner<Integer>>node("editableSpinner");
            final var editor = spinner.getEditor();
            editor.setText("77");
            editor.fireEvent(new ActionEvent());
            assertEquals(77, spinner.getValue());

            editor.setText(input);
            editor.fireEvent(new ActionEvent());
            assertEquals(77, spinner.getValue());
            assertEquals("77", editor.getText());
        });
    }

    @Test
    void requiredSelectionSelectsAToggleButton() throws Exception {
        onPage("toggle-button", () -> {
            final var required = this.<CheckBox>node("requireSelection");
            final var left = this.<ToggleButton>node("alignLeft");
            left.setSelected(false);
            assertTrue(left.isSelected());
            required.setSelected(false);
            left.setSelected(false);
            assertEquals("No button selected", this.<Label>node("groupOutput").getText());
            required.setSelected(true);
            assertTrue(left.isSelected());
        });
    }

    @Test
    void datePickerFormatOutputReactsOnce() throws Exception {
        onPage("date-picker", () -> {
            final var picker = this.<DatePicker>node("formatPicker");
            final var output = this.<Label>node("formatOutput");
            assertEquals("ISO value: " + picker.getValue(), output.getText());
            final var changes = countChanges(output);
            picker.setValue(LocalDate.of(2024, 2, 29));
            assertEquals("ISO value: 2024-02-29", output.getText());
            assertEquals(1, changes.get());
        });
    }

    @Test
    void restrictedDatesCannotBeTyped() throws Exception {
        onPage("date-picker", () -> {
            assertFalse(this.<DatePicker>node("restrictedPicker").isEditable());
        });
    }
}
