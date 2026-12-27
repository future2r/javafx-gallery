package name.ulbricht.javafx.gallery;

import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks how the examples on the pages for text input react to their controls.
class TextPagesTest extends PageTest {

    @Test
    void textAreaCountsCharactersAndLines() throws Exception {
        onPage("text-area", () -> {
            final var area = this.<TextArea>node("simpleArea");
            final var output = this.<Label>node("simpleOutput");
            final var text = area.getText();
            final var lines = text.isEmpty() ? 0 : text.split("\n", -1).length;
            assertEquals(text.length() + " characters, " + lines + " line(s)", output.getText());
            final var changes = countChanges(output);
            area.setText("ab\ncd");
            assertEquals("5 characters, 2 line(s)", output.getText());
            assertEquals(1, changes.get());
            area.setText("ab\n");
            assertEquals("3 characters, 2 line(s)", output.getText());
        });
    }

    @Test
    void textAreaFontSizeFollowsTheSlider() throws Exception {
        onPage("text-area", () -> {
            final var slider = this.<Slider>node("fontSize");
            final var title = this.<Label>node("fontSizeTitle");
            assertEquals("Font size: " + Math.round(slider.getValue()) + " px", title.getText());
            final var titleChanges = countChanges(title);
            slider.setValue(slider.getValue() == 21 ? 23 : 21);
            assertEquals("Font size: " + Math.round(slider.getValue()) + " px", title.getText());
            assertEquals(1, titleChanges.get());
            assertTrue(this.<TextArea>node("fontArea").getStyle().contains(Math.round(slider.getValue()) + "px"));
        });
    }

    @Test
    void upperCaseSelectionKeepsTheWholeTextSelected() throws Exception {
        onPage("text-area", () -> {
            final var area = this.<TextArea>node("editArea");
            area.setText("Straße links");
            area.selectRange(0, 6);
            fire("Upper-case selection");
            assertEquals("STRASSE links", area.getText());
            assertEquals("STRASSE", area.getSelectedText());
        });
    }

    @Test
    void textFieldNumericOutputReactsOnce() throws Exception {
        onPage("text-field", () -> {
            final var output = this.<Label>node("numericOutput");
            final var initial = output.getText();
            assertTrue(initial.contains("0"), initial);
            final var changes = countChanges(output);
            @SuppressWarnings("unchecked")
            final var formatter = (TextFormatter<Integer>) this.<TextField>node("numericField")
                    .getTextFormatter();
            formatter.setValue(4711);
            assertTrue(output.getText().contains("4711"), output.getText());
            assertEquals(1, changes.get());
        });
    }

    @Test
    void upperCaseFieldKeepsTheCaretBehindTheTypedText() throws Exception {
        onPage("text-field", () -> {
            final var field = this.<TextField>node("upperField");
            field.clear();
            for (final var typed : List.of("a", "ß", "b")) {
                field.insertText(field.getCaretPosition(), typed);
            }
            assertEquals("ASSB", field.getText());
            assertEquals(4, field.getCaretPosition());
        });
    }

    @Test
    void passwordFieldValidationReactsOnce() throws Exception {
        onPage("password-field", () -> {
            final var confirmOutput = this.<Label>node("confirmOutput");
            assertEquals("Repeat the password.", confirmOutput.getText());
            this.<PasswordField>node("newPassword").setText("Secret-123");
            final var changes = countChanges(confirmOutput);
            this.<PasswordField>node("confirmPassword").setText("Secret-123");
            assertEquals("Passwords match.", confirmOutput.getText());
            assertEquals(1, changes.get());
        });
    }
}
