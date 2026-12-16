package name.ulbricht.javafx.gallery.pages.basicinput;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.shape.Circle;

import java.util.Locale;

/// Demo page for [Slider]: basic usage, tick marks with snapping and a vertical slider.
public class SliderController {

    @FXML
    private Slider simpleSlider;
    @FXML
    private Label simpleOutput;
    @FXML
    private CheckBox disableSlider;
    @FXML
    private Slider tickSlider;
    @FXML
    private Label tickOutput;
    @FXML
    private CheckBox showTickMarks;
    @FXML
    private CheckBox showTickLabels;
    @FXML
    private CheckBox snapToTicks;
    @FXML
    private Slider verticalSlider;
    @FXML
    private Circle circle;
    @FXML
    private Label verticalOutput;
    @FXML
    private CheckBox verticalTicks;

    /// Creates the controller; called by the FXML loader.
    public SliderController() {
    }

    @FXML
    private void initialize() {
        this.simpleSlider.disableProperty().bind(this.disableSlider.selectedProperty());
        this.simpleOutput.textProperty().bind(this.simpleSlider.valueProperty().asString(Locale.ROOT, "Value: %.1f"));

        this.tickSlider.showTickMarksProperty().bind(this.showTickMarks.selectedProperty());
        this.tickSlider.showTickLabelsProperty().bind(this.showTickLabels.selectedProperty());
        this.tickSlider.snapToTicksProperty().bind(this.snapToTicks.selectedProperty());
        this.tickOutput.textProperty().bind(this.tickSlider.valueProperty().asString(Locale.ROOT, "Value: %.1f"));

        this.verticalSlider.showTickMarksProperty().bind(this.verticalTicks.selectedProperty());
        this.circle.radiusProperty().bind(this.verticalSlider.valueProperty());
        this.verticalOutput.textProperty().bind(this.verticalSlider.valueProperty().asString("Radius: %.0f px"));
    }
}
