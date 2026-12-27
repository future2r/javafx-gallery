package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

/// Demo page for [ToggleButton]: a standalone toggle, a segmented [ToggleGroup] and independent
/// formatting toggles.
public class ToggleButtonController {

    @FXML
    private ToggleButton simpleToggle;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox disableSimple;
    @FXML
    private ToggleButton alignLeft;
    @FXML
    private ToggleButton alignCenter;
    @FXML
    private ToggleButton alignRight;
    @FXML
    private Label alignedText;
    @FXML
    private Label groupOutput;
    @FXML
    private CheckBox requireSelection;
    @FXML
    private ToggleButton boldToggle;
    @FXML
    private ToggleButton italicToggle;
    @FXML
    private ToggleButton underlineToggle;
    @FXML
    private Label formattedText;

    /// Creates the controller; called by the FXML loader.
    public ToggleButtonController() {
    }

    @FXML
    private void initialize() {
        initSimpleToggle();
        initAlignmentGroup();
        initFormatting();
    }

    private void initSimpleToggle() {
        this.simpleToggle.disableProperty().bind(this.disableSimple.selectedProperty());
        this.simpleOutput.textProperty().bind(Bindings.when(this.simpleToggle.selectedProperty())
                .then("State: selected")
                .otherwise("State: not selected"));
    }

    private void initAlignmentGroup() {
        final var group = new ToggleGroup();
        this.alignLeft.setToggleGroup(group);
        this.alignCenter.setToggleGroup(group);
        this.alignRight.setToggleGroup(group);
        this.alignLeft.setUserData(Pos.CENTER_LEFT);
        this.alignCenter.setUserData(Pos.CENTER);
        this.alignRight.setUserData(Pos.CENTER_RIGHT);
        group.selectedToggleProperty().subscribe((oldToggle, newToggle) -> {
            if (newToggle == null) {
                if (this.requireSelection.isSelected() && oldToggle != null) {
                    oldToggle.setSelected(true);
                } else {
                    this.alignedText.setAlignment(Pos.CENTER_LEFT);
                    this.groupOutput.setText("No button selected");
                }
                return;
            }
            this.alignedText.setAlignment((Pos) newToggle.getUserData());
            this.groupOutput.setText("Selected: " + ((ToggleButton) newToggle).getText());
        });
        group.selectToggle(this.alignLeft);
        this.requireSelection.selectedProperty().subscribe((_, required) -> {
            if (required && group.getSelectedToggle() == null) {
                group.selectToggle(this.alignLeft);
            }
        });
    }

    private void initFormatting() {
        final Runnable formatting = () -> updateFormatting();
        this.boldToggle.selectedProperty().subscribe(formatting);
        this.italicToggle.selectedProperty().subscribe(formatting);
        this.underlineToggle.selectedProperty().subscribe(formatting);
        updateFormatting();
    }

    private void updateFormatting() {
        this.formattedText.setFont(Font.font(Font.getDefault().getFamily(),
                this.boldToggle.isSelected() ? FontWeight.BOLD : FontWeight.NORMAL,
                this.italicToggle.isSelected() ? FontPosture.ITALIC : FontPosture.REGULAR,
                16));
        this.formattedText.setUnderline(this.underlineToggle.isSelected());
    }
}
