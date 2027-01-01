package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;

import java.util.Locale;

/// Demo page for [MenuButton]: simple commands, the different menu item types and a menu built at runtime.
public class MenuButtonController {

    @FXML
    private MenuButton simpleMenuButton;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox disableMenuButton;
    @FXML
    private ComboBox<Side> popupSide;
    @FXML
    private CheckMenuItem showStatusBar;
    @FXML
    private CheckMenuItem showSidebar;
    @FXML
    private RadioMenuItem sortByName;
    @FXML
    private RadioMenuItem sortByDate;
    @FXML
    private RadioMenuItem sortBySize;
    @FXML
    private Label viewOutput;
    @FXML
    private MenuButton dynamicMenuButton;
    @FXML
    private Label dynamicOutput;

    private final ToggleGroup sortGroup = new ToggleGroup();
    private String zoom = "100 %";
    private int fileCounter;

    /// Creates the controller; called by the FXML loader.
    public MenuButtonController() {
    }

    @FXML
    private void initialize() {
        this.simpleMenuButton.disableProperty().bind(this.disableMenuButton.selectedProperty());
        this.popupSide.getItems().setAll(Side.values());
        this.popupSide.setValue(Side.BOTTOM);
        this.simpleMenuButton.popupSideProperty().bind(this.popupSide.valueProperty());

        this.sortByName.setToggleGroup(this.sortGroup);
        this.sortByDate.setToggleGroup(this.sortGroup);
        this.sortBySize.setToggleGroup(this.sortGroup);
        final Runnable update = () -> updateViewOutput();
        this.showStatusBar.selectedProperty().subscribe(update);
        this.showSidebar.selectedProperty().subscribe(update);
        this.sortGroup.selectedToggleProperty().subscribe(update);
        updateViewOutput();

        onAddItem();
        onAddItem();
    }

    @FXML
    private void onSimpleItem(final ActionEvent event) {
        this.simpleOutput.setText("You clicked: " + ((MenuItem) event.getSource()).getText());
    }

    @FXML
    private void onZoom(final ActionEvent event) {
        this.zoom = ((MenuItem) event.getSource()).getText();
        updateViewOutput();
    }

    @FXML
    private void onAddItem() {
        this.fileCounter++;
        final var item = new MenuItem("Document " + this.fileCounter + ".txt");
        item.setOnAction(_ -> this.dynamicOutput.setText("Open " + item.getText()));
        this.dynamicMenuButton.getItems().add(item);
        this.dynamicOutput.setText(this.dynamicMenuButton.getItems().size() + " item(s) in the menu");
    }

    @FXML
    private void onClearItems() {
        this.dynamicMenuButton.getItems().clear();
        this.dynamicOutput.setText("The menu is empty.");
    }

    private void updateViewOutput() {
        final var sort = this.sortGroup.getSelectedToggle() instanceof final RadioMenuItem item
                ? item.getText() : "unsorted";
        this.viewOutput.setText("Status bar: " + (this.showStatusBar.isSelected() ? "on" : "off")
                + ", sidebar: " + (this.showSidebar.isSelected() ? "on" : "off")
                + ", " + sort.toLowerCase(Locale.ROOT) + ", zoom " + this.zoom);
    }
}
