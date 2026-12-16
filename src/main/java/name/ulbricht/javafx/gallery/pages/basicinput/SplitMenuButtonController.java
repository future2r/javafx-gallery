package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.LinkedHashMap;
import java.util.Map;

/// Demo page for [SplitMenuButton]: a color button remembering the last choice and a save button with a
/// default command.
public class SplitMenuButtonController {

    private static final Map<String, Color> COLORS = new LinkedHashMap<>();

    static {
        COLORS.put("Blue", Color.web("#3d8fd1"));
        COLORS.put("Orange", Color.web("#e5734b"));
        COLORS.put("Green", Color.web("#56b16a"));
        COLORS.put("Purple", Color.web("#b06ad1"));
    }

    @FXML
    private SplitMenuButton colorButton;
    @FXML
    private Rectangle colorTarget;
    @FXML
    private Label colorOutput;
    @FXML
    private CheckBox disableButton;
    @FXML
    private ComboBox<Side> popupSide;
    @FXML
    private SplitMenuButton saveButton;
    @FXML
    private Label saveOutput;

    private final Rectangle currentSwatch = new Rectangle(14, 14);
    private String currentColor = "Blue";

    /// Creates the controller; called by the FXML loader.
    public SplitMenuButtonController() {
    }

    @FXML
    private void initialize() {
        this.colorButton.disableProperty().bind(this.disableButton.selectedProperty());
        this.popupSide.getItems().setAll(Side.values());
        this.popupSide.setValue(Side.BOTTOM);
        this.colorButton.popupSideProperty().bind(this.popupSide.valueProperty());

        COLORS.forEach((name, color) -> {
            final var swatch = new Rectangle(14, 14, color);
            final var item = new MenuItem(name, swatch);
            item.setOnAction(_ -> {
                this.currentColor = name;
                this.currentSwatch.setFill(color);
                applyColor();
            });
            this.colorButton.getItems().add(item);
        });
        this.currentSwatch.setFill(COLORS.get(this.currentColor));
        this.colorButton.setGraphic(this.currentSwatch);
        this.colorTarget.setFill(Color.TRANSPARENT);
        this.colorTarget.setStroke(Color.GRAY);
        this.colorTarget.getStrokeDashArray().setAll(4.0, 4.0);
        this.colorOutput.setText("Current color: " + this.currentColor);
    }

    @FXML
    private void onApplyColor() {
        applyColor();
    }

    private void applyColor() {
        this.colorTarget.setFill(COLORS.get(this.currentColor));
        this.colorOutput.setText("Applied: " + this.currentColor);
    }

    @FXML
    private void onSave() {
        this.saveOutput.setText("Main part clicked: Save");
    }

    @FXML
    private void onSaveItem(final ActionEvent event) {
        this.saveOutput.setText("Menu item clicked: " + ((MenuItem) event.getSource()).getText());
    }
}
