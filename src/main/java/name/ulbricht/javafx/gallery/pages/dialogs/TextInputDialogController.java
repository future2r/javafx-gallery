package name.ulbricht.javafx.gallery.pages.dialogs;

import name.ulbricht.javafx.gallery.shell.AppIcons;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

/// Controller of the TextInputDialog demo page: a simple text prompt and a prompt with input validation.
public class TextInputDialogController {

    @FXML
    private TextField defaultValue;
    @FXML
    private TextField headerText;
    @FXML
    private TextField promptText;
    @FXML
    private Label nameOutput;
    @FXML
    private Label ageOutput;

    private int age = -1;

    /// Creates the controller; called by the FXML loader.
    public TextInputDialogController() {
    }

    @FXML
    private void initialize() {
        // nothing to prepare – the dialogs are created on demand
    }

    @FXML
    private void onAskName(final ActionEvent event) {
        final var dialog = createDialog(this.defaultValue.getText(), event);
        dialog.setTitle("Your name");
        dialog.setHeaderText(this.headerText.getText().isBlank() ? null : this.headerText.getText());
        dialog.setContentText("Name:");
        dialog.getEditor().setPromptText(this.promptText.getText());

        final var result = dialog.showAndWait();
        this.nameOutput.setText(result
                .map(name -> name.isBlank() ? "You entered an empty name." : "Hello, " + name.strip() + "!")
                .orElse("Cancelled."));
    }

    @FXML
    private void onAskAge(final ActionEvent event) {
        final var dialog = createDialog(this.age < 0 ? "" : Integer.toString(this.age), event);
        dialog.setTitle("Age");
        dialog.setHeaderText("Enter an age between 0 and 150.");
        dialog.setContentText("Age:");
        dialog.getEditor().setPromptText("e.g. 42");

        final var okButton = dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !isValidAge(dialog.getEditor().getText()), dialog.getEditor().textProperty()));

        dialog.showAndWait().ifPresentOrElse(text -> {
            this.age = Integer.parseInt(text.strip());
            this.ageOutput.setText("Age set to " + this.age + ".");
        }, () -> this.ageOutput.setText("Cancelled – age unchanged."));
    }

    private static boolean isValidAge(final String text) {
        final var value = text == null ? "" : text.strip();
        if (!value.matches("\\d{1,3}")) {
            return false;
        }
        return Integer.parseInt(value) <= 150;
    }

    private static TextInputDialog createDialog(final String defaultValue, final ActionEvent event) {
        final var dialog = new TextInputDialog(defaultValue);
        dialog.initOwner(((Node) event.getSource()).getScene().getWindow());
        ThemeManager.get().style(dialog);
        AppIcons.apply(dialog);
        return dialog;
    }
}
