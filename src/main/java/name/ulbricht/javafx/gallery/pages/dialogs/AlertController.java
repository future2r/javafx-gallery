package name.ulbricht.javafx.gallery.pages.dialogs;

import name.ulbricht.javafx.gallery.shell.AppIcons;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.ConnectException;
import java.util.Objects;

/// Controller of the Alert demo page: all alert types, custom buttons and expandable content.
public class AlertController {

    @FXML
    private ComboBox<AlertType> alertType;
    @FXML
    private TextField headerText;
    @FXML
    private TextField contentText;
    @FXML
    private CheckBox modal;
    @FXML
    private Label typeOutput;
    @FXML
    private Label customOutput;
    @FXML
    private CheckBox expanded;
    @FXML
    private Label expandableOutput;

    /// Creates the controller; called by the FXML loader.
    public AlertController() {
    }

    @FXML
    private void initialize() {
        this.alertType.getItems().setAll(AlertType.values());
        this.alertType.setValue(AlertType.INFORMATION);
    }

    @FXML
    private void onShowAlert(final ActionEvent event) {
        final var type = Objects.requireNonNullElse(this.alertType.getValue(), AlertType.INFORMATION);
        final var alert = createAlert(type, event);
        alert.setTitle(type + " alert");
        alert.setHeaderText(this.headerText.getText().isBlank() ? null : this.headerText.getText());
        alert.setContentText(this.contentText.getText());
        if (type == AlertType.NONE) {
            // an alert of type NONE has no buttons and could not be closed otherwise
            alert.getButtonTypes().setAll(ButtonType.OK);
        }
        if (this.modal.isSelected()) {
            final var result = alert.showAndWait();
            this.typeOutput.setText("Result: " + result.map(ButtonType::getText).orElse("(no button)"));
        } else {
            alert.initModality(Modality.NONE);
            alert.setOnHidden(_ -> this.typeOutput.setText("Closed non-modal alert, result: "
                    + (alert.getResult() == null ? "(no button)" : alert.getResult().getText())));
            alert.show();
            this.typeOutput.setText("show() returned immediately – the alert is still open.");
        }
    }

    @FXML
    private void onCustomButtons(final ActionEvent event) {
        final var save = new ButtonType("Save", ButtonData.YES);
        final var dontSave = new ButtonType("Don't save", ButtonData.NO);
        final var cancel = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);

        final var alert = createAlert(AlertType.CONFIRMATION, event);
        alert.getButtonTypes().setAll(save, dontSave, cancel);
        alert.setTitle("Close document");
        alert.setHeaderText("Save changes to \"Untitled.txt\"?");
        alert.setContentText("Your changes will be lost if you don't save them.");

        final var result = alert.showAndWait();
        if (result.isEmpty() || result.get() == cancel) {
            this.customOutput.setText("Cancelled – the document stays open.");
        } else if (result.get() == save) {
            this.customOutput.setText("Saved and closed.");
        } else {
            this.customOutput.setText("Closed without saving.");
        }
    }

    @FXML
    private void onExpandable(final ActionEvent event) {
        final Exception exception = new IllegalStateException("Could not connect to the server",
                new ConnectException("Connection refused"));
        final var stackTrace = new StringWriter();
        exception.printStackTrace(new PrintWriter(stackTrace));

        final var details = new TextArea(stackTrace.toString());
        details.setEditable(false);
        details.setWrapText(false);
        details.setPrefRowCount(10);
        VBox.setVgrow(details, Priority.ALWAYS);
        final var expandable = new VBox(6, new Label("Stack trace:"), details);

        final var alert = createAlert(AlertType.ERROR, event);
        alert.setTitle("Error");
        alert.setHeaderText("The operation failed");
        alert.setContentText(exception.getMessage());
        alert.getDialogPane().setExpandableContent(expandable);
        alert.getDialogPane().setExpanded(this.expanded.isSelected());
        alert.setResizable(true);
        alert.showAndWait();
        this.expandableOutput.setText("Details were " + (alert.getDialogPane().isExpanded() ? "expanded" : "collapsed")
                + " when the dialog closed.");
    }

    private static Alert createAlert(final AlertType type, final ActionEvent event) {
        final var alert = new Alert(type);
        alert.initOwner(((Node) event.getSource()).getScene().getWindow());
        ThemeManager.get().style(alert);
        AppIcons.apply(alert);
        return alert;
    }
}
