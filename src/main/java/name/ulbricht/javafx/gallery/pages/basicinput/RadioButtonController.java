package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.fxml.FXML;
import javafx.geometry.Orientation;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;

/// Demo page for [RadioButton]: a single group and two independent groups.
public class RadioButtonController {

    @FXML
    private ToggleGroup optionGroup;
    @FXML
    private FlowPane optionPane;
    @FXML
    private RadioButton option1;
    @FXML
    private RadioButton option2;
    @FXML
    private RadioButton option3;
    @FXML
    private Label optionOutput;
    @FXML
    private CheckBox disableOptions;
    @FXML
    private ComboBox<Orientation> orientation;
    @FXML
    private ToggleGroup backgroundGroup;
    @FXML
    private ToggleGroup borderGroup;
    @FXML
    private Region colorBox;

    /// Creates the controller; called by the FXML loader.
    public RadioButtonController() {
    }

    @FXML
    private void initialize() {
        this.option1.disableProperty().bind(this.disableOptions.selectedProperty());
        this.option2.disableProperty().bind(this.disableOptions.selectedProperty());
        this.option3.disableProperty().bind(this.disableOptions.selectedProperty());
        this.optionGroup.selectedToggleProperty().subscribe((_, newToggle) -> {
            if (newToggle != null) {
                this.optionOutput.setText("You selected: " + ((RadioButton) newToggle).getText());
            }
        });

        this.orientation.getItems().setAll(Orientation.values());
        this.orientation.setValue(Orientation.HORIZONTAL);
        this.optionPane.orientationProperty().bind(this.orientation.valueProperty());

        this.backgroundGroup.selectedToggleProperty().subscribe(() -> updateColorBox());
        this.borderGroup.selectedToggleProperty().subscribe(() -> updateColorBox());
        updateColorBox();
    }

    private void updateColorBox() {
        this.colorBox.setStyle("-fx-background-color: "
                + colorOf(this.backgroundGroup.getSelectedToggle(), "#3d8fd1") + ";"
                + "-fx-background-radius: 4;"
                + "-fx-border-color: " + colorOf(this.borderGroup.getSelectedToggle(), "transparent") + ";"
                + "-fx-border-width: 6; -fx-border-radius: 4;");
    }

    private static String colorOf(final Toggle toggle, final String fallback) {
        return toggle != null && toggle.getUserData() instanceof final String color ? color : fallback;
    }
}
