package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.shape.SVGPath;

/// Demo page for [Button]: a simple button, a button with an icon and the default and cancel buttons.
public class ButtonController {

    @FXML
    private Button simpleButton;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox disableSimple;
    @FXML
    private Label defaultOutput;
    @FXML
    private Button graphicButton;
    @FXML
    private Label graphicOutput;
    @FXML
    private ComboBox<ContentDisplay> contentDisplay;

    private int clicks;
    private int likes;

    /// Creates the controller; called by the FXML loader.
    public ButtonController() {
    }

    @FXML
    private void initialize() {
        this.simpleButton.disableProperty().bind(this.disableSimple.selectedProperty());

        final var heart = new SVGPath();
        heart.setContent("M8 14s-6-3.8-6-8a3.5 3.5 0 0 1 6-2.4A3.5 3.5 0 0 1 14 6c0 4.2-6 8-6 8z");
        heart.setStyle("-fx-fill: #d9534f;");
        this.graphicButton.setGraphic(heart);

        this.contentDisplay.getItems().setAll(ContentDisplay.values());
        this.contentDisplay.setValue(ContentDisplay.LEFT);
        this.graphicButton.contentDisplayProperty().bind(this.contentDisplay.valueProperty());
    }

    @FXML
    private void onSimpleButton() {
        this.clicks++;
        this.simpleOutput.setText("You clicked: Button 1 (" + this.clicks + "×)");
    }

    @FXML
    private void onDefaultOrCancel(final ActionEvent event) {
        this.defaultOutput.setText("Fired: " + ((Button) event.getSource()).getText());
    }

    @FXML
    private void onGraphicButton() {
        this.likes++;
        this.graphicOutput.setText(this.likes + (this.likes == 1 ? " like" : " likes"));
    }
}
