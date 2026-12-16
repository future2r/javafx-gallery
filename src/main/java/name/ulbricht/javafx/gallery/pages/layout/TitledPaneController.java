package name.ulbricht.javafx.gallery.pages.layout;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;

/// Controller of the TitledPane demo page: expanding, collapsible, animated and header graphics.
public class TitledPaneController {

    @FXML
    private TitledPane basicPane;
    @FXML
    private Label basicOutput;
    @FXML
    private CheckBox expanded;
    @FXML
    private CheckBox collapsible;
    @FXML
    private CheckBox animated;

    @FXML
    private ComboBox<String> country;

    @FXML
    private TitledPane graphicPane;
    @FXML
    private CheckBox powerSaving;
    @FXML
    private VBox powerSavingContent;
    @FXML
    private Label graphicOutput;

    /// Creates the controller; called by the FXML loader.
    public TitledPaneController() {
    }

    @FXML
    private void initialize() {
        this.basicPane.expandedProperty().bindBidirectional(this.expanded.selectedProperty());
        this.basicPane.collapsibleProperty().bind(this.collapsible.selectedProperty());
        this.basicPane.animatedProperty().bind(this.animated.selectedProperty());
        this.expanded.disableProperty().bind(this.collapsible.selectedProperty().not());
        this.basicPane.expandedProperty().subscribe((_, isExpanded) ->
                this.basicOutput.setText(isExpanded ? "The pane was expanded." : "The pane was collapsed."));
        this.basicOutput.setText("The pane is expanded.");

        this.country.getItems().setAll("Austria", "Germany", "Switzerland", "United Kingdom", "United States");
        this.country.getSelectionModel().select("Germany");

        this.powerSavingContent.disableProperty().bind(this.powerSaving.selectedProperty().not());
        this.powerSaving.selectedProperty().subscribe((_, on) ->
                this.graphicOutput.setText("Power saving is " + (on ? "on." : "off.")));
        this.graphicOutput.setText("Power saving is on.");
    }
}
