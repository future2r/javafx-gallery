package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;

import java.util.List;

/// Demo page for [CheckBox]: two-state, three-state and a "select all" parent check box.
public class CheckBoxController {

    @FXML
    private CheckBox twoState;
    @FXML
    private Label twoStateOutput;
    @FXML
    private CheckBox disableTwoState;
    @FXML
    private CheckBox threeState;
    @FXML
    private Label threeStateOutput;
    @FXML
    private CheckBox allowIndeterminate;
    @FXML
    private CheckBox selectAll;
    @FXML
    private CheckBox option1;
    @FXML
    private CheckBox option2;
    @FXML
    private CheckBox option3;
    @FXML
    private Label selectAllOutput;

    private List<CheckBox> options;

    /// Creates the controller; called by the FXML loader.
    public CheckBoxController() {
    }

    @FXML
    private void initialize() {
        this.twoState.disableProperty().bind(this.disableTwoState.selectedProperty());
        this.twoState.selectedProperty().subscribe((_, selected) ->
                this.twoStateOutput.setText(selected ? "You checked the box." : "You unchecked the box."));
        this.twoStateOutput.setText("Click the CheckBox.");

        this.threeState.allowIndeterminateProperty().bind(this.allowIndeterminate.selectedProperty());
        final Runnable threeStateListener = () -> this.threeStateOutput.setText("State: " + stateOf(this.threeState));
        this.threeState.selectedProperty().subscribe(threeStateListener);
        this.threeState.indeterminateProperty().subscribe(threeStateListener);
        threeStateListener.run();

        this.options = List.of(this.option1, this.option2, this.option3);
        // selectAll does not allow the indeterminate state itself: a click cycles only checked/unchecked,
        // the indeterminate state is set programmatically.
        this.selectAll.setOnAction(_ -> {
            final var selected = this.selectAll.isSelected();
            this.options.forEach(option -> option.setSelected(selected));
        });
        this.options.forEach(option -> option.selectedProperty().subscribe(() -> updateSelectAll()));
        updateSelectAll();
    }

    private void updateSelectAll() {
        final var count = this.options.stream().filter(CheckBox::isSelected).count();
        this.selectAll.setIndeterminate(count > 0 && count < this.options.size());
        this.selectAll.setSelected(count == this.options.size());
        this.selectAllOutput.setText(count + " of " + this.options.size() + " options selected");
    }

    private static String stateOf(final CheckBox checkBox) {
        if (checkBox.isIndeterminate()) {
            return "indeterminate";
        }
        return checkBox.isSelected() ? "checked" : "unchecked";
    }
}
