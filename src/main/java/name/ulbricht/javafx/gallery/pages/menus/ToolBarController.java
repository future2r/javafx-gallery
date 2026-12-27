package name.ulbricht.javafx.gallery.pages.menus;

import name.ulbricht.javafx.gallery.pages.PageSupport;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;

import java.util.Objects;

/// Controller of the ToolBar demo page: a horizontal editor toolbar, overflow handling and vertical orientation.
public class ToolBarController {

    private static final String ICON_NEW = "M4 1h6l3 3v11H4z M10 1v3h3";
    private static final String ICON_OPEN = "M1 4h5l1 2h8v8H1z";
    private static final String ICON_SAVE = "M2 2h10l2 2v10H2z M5 2v4h6V2 M5 14v-5h6v5";
    private static final String ICON_CURSOR = "M3 1l10 7-5 1 3 5-2 1-3-5-3 3z";
    private static final String ICON_PEN = "M2 14l1-4 8-8 3 3-8 8z M10 3l3 3";
    private static final String ICON_SHAPE = "M2 2h7v7H2z M11 9a3 3 0 1 0 0.01 0z";
    private static final String ICON_ERASER = "M2 11l7-7 5 5-5 5H5z M6 14h8";

    @FXML
    private Button newButton;
    @FXML
    private Button openButton;
    @FXML
    private Button saveButton;
    @FXML
    private ToggleButton boldToggle;
    @FXML
    private ToggleButton italicToggle;
    @FXML
    private ToggleButton underlineToggle;
    @FXML
    private ComboBox<Integer> fontSize;
    @FXML
    private Label preview;
    @FXML
    private Label editorOutput;

    @FXML
    private ToolBar overflowToolBar;
    @FXML
    private Label overflowOutput;
    @FXML
    private Slider widthSlider;

    @FXML
    private ToolBar orientedToolBar;
    @FXML
    private Button cursorButton;
    @FXML
    private Button penButton;
    @FXML
    private Button shapeButton;
    @FXML
    private Button eraseButton;
    @FXML
    private Label drawOutput;
    @FXML
    private ComboBox<Orientation> orientationChoice;

    /// Creates the controller; called by the FXML loader.
    public ToolBarController() {
    }

    @FXML
    private void initialize() {
        initEditorToolBar();
        initOverflowToolBar();
        initOrientedToolBar();
    }

    private void initEditorToolBar() {
        decorate(this.newButton, ICON_NEW, "New document");
        decorate(this.openButton, ICON_OPEN, "Open document");
        decorate(this.saveButton, ICON_SAVE, "Save document");
        this.fontSize.getItems().setAll(10, 12, 14, 16, 20, 24);
        this.fontSize.setValue(14);
        this.preview.styleProperty().bind(Bindings.createStringBinding(
                () -> "-fx-font-size: %dpx; -fx-font-weight: %s; -fx-font-style: %s; -fx-underline: %s;".formatted(
                        Objects.requireNonNullElse(this.fontSize.getValue(), 14),
                        this.boldToggle.isSelected() ? "bold" : "normal",
                        this.italicToggle.isSelected() ? "italic" : "normal",
                        this.underlineToggle.isSelected()),
                this.fontSize.valueProperty(), this.boldToggle.selectedProperty(), this.italicToggle.selectedProperty(),
                this.underlineToggle.selectedProperty()));
    }

    private void initOverflowToolBar() {
        this.overflowToolBar.getItems().addAll(
                commandButton("New", ICON_NEW),
                commandButton("Open", ICON_OPEN),
                commandButton("Save", ICON_SAVE),
                new Separator(),
                commandButton("Select", ICON_CURSOR),
                commandButton("Draw", ICON_PEN),
                commandButton("Shapes", ICON_SHAPE),
                commandButton("Erase", ICON_ERASER));
        this.overflowToolBar.prefWidthProperty().bind(this.widthSlider.valueProperty());
    }

    private Button commandButton(final String text, final String iconPath) {
        final var button = new Button(text, PageSupport.lineIcon(iconPath));
        button.setOnAction(_ -> this.overflowOutput.setText("Clicked: " + text));
        return button;
    }

    private void initOrientedToolBar() {
        decorate(this.cursorButton, ICON_CURSOR, "Select");
        decorate(this.penButton, ICON_PEN, "Pen");
        decorate(this.shapeButton, ICON_SHAPE, "Shape");
        decorate(this.eraseButton, ICON_ERASER, "Eraser");
        this.orientationChoice.getItems().setAll(Orientation.values());
        this.orientationChoice.setValue(Orientation.HORIZONTAL);
        this.orientedToolBar.orientationProperty().bind(this.orientationChoice.valueProperty());
    }

    @FXML
    private void onToolButton(final ActionEvent event) {
        this.editorOutput.setText("Clicked: " + ((Node) event.getSource()).getUserData());
    }

    @FXML
    private void onDrawTool(final ActionEvent event) {
        this.drawOutput.setText("Tool: " + ((Node) event.getSource()).getUserData());
    }

    private static void decorate(final Button button, final String iconPath, final String tooltip) {
        button.setGraphic(PageSupport.lineIcon(iconPath));
        button.setTooltip(new Tooltip(tooltip));
    }
}
