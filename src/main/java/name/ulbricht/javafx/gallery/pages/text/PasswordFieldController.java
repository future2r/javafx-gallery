package name.ulbricht.javafx.gallery.pages.text;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;

/// Demo page for [PasswordField]: basic usage, a reveal option and live strength/confirmation checks.
public class PasswordFieldController {

    @FXML
    private PasswordField simpleField;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox disableField;
    @FXML
    private PasswordField revealPassword;
    @FXML
    private TextField revealPlain;
    @FXML
    private CheckBox showPassword;
    @FXML
    private PasswordField newPassword;
    @FXML
    private ProgressBar strengthBar;
    @FXML
    private Label strengthLabel;
    @FXML
    private PasswordField confirmPassword;
    @FXML
    private Label confirmOutput;

    /// Creates the controller; called by the FXML loader.
    public PasswordFieldController() {
    }

    @FXML
    private void initialize() {
        this.simpleField.disableProperty().bind(this.disableField.selectedProperty());

        this.revealPlain.textProperty().bindBidirectional(this.revealPassword.textProperty());
        this.revealPlain.visibleProperty().bind(this.showPassword.selectedProperty());
        this.revealPassword.visibleProperty().bind(this.showPassword.selectedProperty().not());

        final Runnable validation = () -> validate();
        this.newPassword.textProperty().subscribe(validation);
        this.confirmPassword.textProperty().subscribe(validation);
        validate();
    }

    @FXML
    private void onSimpleAction() {
        // A real application would never display the password; we only show its length.
        this.simpleOutput.setText("Submitted a password with " + this.simpleField.getLength() + " characters.");
    }

    private void validate() {
        final var password = this.newPassword.getText();
        final var score = strength(password);
        this.strengthBar.setProgress(score / 5.0);
        this.strengthLabel.setText(password.isEmpty() ? "" : describeStrength(score));

        final var confirmation = this.confirmPassword.getText();
        if (confirmation.isEmpty()) {
            this.confirmOutput.setText("Repeat the password.");
        } else {
            this.confirmOutput.setText(confirmation.equals(password) ? "Passwords match." : "Passwords do not match.");
        }
    }

    private static String describeStrength(final int score) {
        if (score <= 2) {
            return "Weak";
        }
        return score == 3 ? "Medium" : "Strong";
    }

    private static int strength(final String password) {
        var score = 0;
        if (password.length() >= 8) {
            score++;
        }
        if (password.length() >= 12) {
            score++;
        }
        if (password.chars().anyMatch(Character::isUpperCase) && password.chars().anyMatch(Character::isLowerCase)) {
            score++;
        }
        if (password.chars().anyMatch(Character::isDigit)) {
            score++;
        }
        if (password.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) {
            score++;
        }
        return score;
    }
}
