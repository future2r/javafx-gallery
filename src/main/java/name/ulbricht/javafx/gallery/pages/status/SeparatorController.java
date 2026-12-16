package name.ulbricht.javafx.gallery.pages.status;

import javafx.fxml.FXML;
import javafx.geometry.VPos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Separator;

import java.util.List;

/// Controller of the Separator demo page: horizontal and vertical separators and line alignment.
public class SeparatorController {

    @FXML
    private Separator firstSeparator;
    @FXML
    private Separator secondSeparator;
    @FXML
    private CheckBox showSeparators;
    @FXML
    private ComboBox<VPos> valignment;

    /// Creates the controller; called by the FXML loader.
    public SeparatorController() {
    }

    @FXML
    private void initialize() {
        this.valignment.getItems().setAll(VPos.TOP, VPos.CENTER, VPos.BOTTOM);
        this.valignment.setValue(VPos.CENTER);
        for (final var separator : List.of(this.firstSeparator, this.secondSeparator)) {
            separator.visibleProperty().bind(this.showSeparators.selectedProperty());
            separator.managedProperty().bind(this.showSeparators.selectedProperty());
            separator.valignmentProperty().bind(this.valignment.valueProperty());
        }
    }
}
