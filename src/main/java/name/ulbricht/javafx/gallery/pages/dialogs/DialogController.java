package name.ulbricht.javafx.gallery.pages.dialogs;

import name.ulbricht.javafx.gallery.shell.AppIcons;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

import java.util.Objects;
import java.util.regex.Pattern;

/// Controller of the Dialog demo page: a login dialog with result converter, modality/resizing options and
/// validation through an event filter on the OK button.
public class DialogController {

    /// Result of the login dialog.
    ///
    /// @param userName the entered user name
    /// @param password the entered password
    public record Credentials(String userName, String password) {
    }

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    @FXML
    private Label loginOutput;
    @FXML
    private ComboBox<Modality> modality;
    @FXML
    private CheckBox resizable;
    @FXML
    private CheckBox showHelpButton;
    @FXML
    private Label optionsOutput;
    @FXML
    private Label subscribeOutput;

    /// Creates the controller; called by the FXML loader.
    public DialogController() {
    }

    @FXML
    private void initialize() {
        this.modality.getItems().setAll(Modality.values());
        this.modality.setValue(Modality.WINDOW_MODAL);
    }

    // --- Example 1 ---------------------------------------------------------------------------------------------

    @FXML
    private void onLogin(final ActionEvent event) {
        final Dialog<Credentials> dialog = createDialog(event);
        dialog.setTitle("Sign in");
        dialog.setHeaderText("Sign in to your account");

        final var loginType = new ButtonType("Login", ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginType, ButtonType.CANCEL);

        final var userName = new TextField();
        userName.setPromptText("User name");
        final var password = new PasswordField();
        password.setPromptText("At least 4 characters");

        final var form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("User name:"), userName);
        form.addRow(1, new Label("Password:"), password);
        dialog.getDialogPane().setContent(form);

        final var loginButton = dialog.getDialogPane().lookupButton(loginType);
        loginButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> userName.getText().isBlank() || password.getText().length() < 4,
                userName.textProperty(), password.textProperty()));

        dialog.setResultConverter(button -> button == loginType
                ? new Credentials(userName.getText().strip(), password.getText())
                : null);
        Platform.runLater(userName::requestFocus);

        dialog.showAndWait().ifPresentOrElse(
                credentials -> this.loginOutput.setText("Signed in as " + credentials.userName()
                        + " (password with " + credentials.password().length() + " characters)."),
                () -> this.loginOutput.setText("Sign in cancelled."));
    }

    // --- Example 2 ---------------------------------------------------------------------------------------------

    @FXML
    private void onShowOptionsDialog(final ActionEvent event) {
        final var selectedModality = Objects.requireNonNullElse(this.modality.getValue(), Modality.WINDOW_MODAL);
        final Dialog<ButtonType> dialog = createDialog(event);
        dialog.initModality(selectedModality);
        dialog.setResizable(this.resizable.isSelected());
        dialog.setTitle("Sync settings");
        dialog.setHeaderText("Synchronize your settings across devices?");

        final var helpText = new Label();
        helpText.getStyleClass().add("example-output");
        final var content = new VBox(10,
                new Label("Modality: " + selectedModality + ", resizable: " + this.resizable.isSelected()),
                new CheckBox("Include passwords"),
                helpText);
        content.setPrefWidth(360);
        dialog.getDialogPane().setContent(content);

        final var sync = new ButtonType("Sync now", ButtonData.OK_DONE);
        final var later = new ButtonType("Later", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(sync, later);
        if (this.showHelpButton.isSelected()) {
            addHelpButton(dialog.getDialogPane(), helpText);
        }

        if (selectedModality == Modality.NONE) {
            dialog.setOnHidden(_ -> this.optionsOutput.setText("Non-modal dialog closed with: "
                    + (dialog.getResult() == null ? "(no button)" : dialog.getResult().getText())));
            dialog.show();
            this.optionsOutput.setText("show() returned immediately – you can still interact with the gallery.");
        } else {
            this.optionsOutput.setText("Closed with: "
                    + dialog.showAndWait().map(ButtonType::getText).orElse("(no button)"));
        }
    }

    private static void addHelpButton(final DialogPane pane, final Label helpText) {
        final var help = new ButtonType("Help", ButtonData.HELP);
        pane.getButtonTypes().add(help);
        // consume the action so that the Help button does not close the dialog
        pane.lookupButton(help).addEventFilter(ActionEvent.ACTION, e -> {
            e.consume();
            // a fixed line break: the size of the dialog does not take wrapped text into account
            helpText.setText("Sync keeps your settings identical\non all devices you are signed in to.");
            pane.getScene().getWindow().sizeToScene();
        });
    }

    // --- Example 3 ---------------------------------------------------------------------------------------------

    @FXML
    private void onSubscribe(final ActionEvent event) {
        final Dialog<String> dialog = createDialog(event);
        dialog.setTitle("Newsletter");
        dialog.setHeaderText("Enter your e-mail address");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        final var email = new TextField();
        email.setPromptText("name@example.com");
        final var error = new Label();
        error.setStyle("-fx-text-fill: #d9534f;");
        final var content = new VBox(8, email, error);
        content.setPrefWidth(320);
        dialog.getDialogPane().setContent(content);
        email.textProperty().subscribe((_, _) -> error.setText(""));

        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, e -> {
            if (!EMAIL.matcher(email.getText().strip()).matches()) {
                error.setText("Please enter a valid e-mail address.");
                email.requestFocus();
                e.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK ? email.getText().strip() : null);
        Platform.runLater(email::requestFocus);

        dialog.showAndWait().ifPresentOrElse(
                address -> this.subscribeOutput.setText("Subscribed: " + address),
                () -> this.subscribeOutput.setText("Cancelled."));
    }

    private static <R> Dialog<R> createDialog(final ActionEvent event) {
        final var dialog = new Dialog<R>();
        dialog.initOwner(((Node) event.getSource()).getScene().getWindow());
        ThemeManager.get().style(dialog);
        AppIcons.apply(dialog);
        return dialog;
    }
}
