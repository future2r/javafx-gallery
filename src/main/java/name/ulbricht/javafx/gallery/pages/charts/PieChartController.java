package name.ulbricht.javafx.gallery.pages.charts;

import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.PieChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;
import java.util.Random;

/// Demo page for [PieChart]: layout options, clicking slices and live changes of the slice values.
public class PieChartController {

    private static final List<String> EXTRA_SLICES =
            List.of("Code review", "Support", "Training", "Research", "Operations", "Planning");

    @FXML
    private PieChart browserChart;
    @FXML
    private Label browserOutput;
    @FXML
    private TextField browserTitle;
    @FXML
    private CheckBox browserAnimated;
    @FXML
    private CheckBox browserLegend;
    @FXML
    private ComboBox<Side> browserLegendSide;
    @FXML
    private CheckBox labelsVisible;
    @FXML
    private CheckBox clockwise;
    @FXML
    private Slider startAngle;
    @FXML
    private Slider labelLineLength;

    @FXML
    private PieChart budgetChart;
    @FXML
    private Label budgetOutput;
    @FXML
    private ComboBox<PieChart.Data> sliceSelector;
    @FXML
    private Slider sliceValue;

    private final Random random = new Random(5);
    private PieChart.Data boundSlice;
    private int extraSliceIndex;

    /// Creates the controller; called by the FXML loader.
    public PieChartController() {
    }

    @FXML
    private void initialize() {
        initBrowserChart();
        initBudgetChart();
    }

    private void initBrowserChart() {
        this.browserChart.getData().addAll(
                new PieChart.Data("Chrome", 65.4),
                new PieChart.Data("Safari", 18.4),
                new PieChart.Data("Edge", 5.2),
                new PieChart.Data("Firefox", 2.8),
                new PieChart.Data("Samsung Internet", 2.6),
                new PieChart.Data("Opera", 2.2),
                new PieChart.Data("Other", 3.4));

        ChartSupport.bindCommonOptions(this.browserChart, this.browserTitle, this.browserAnimated, this.browserLegend,
                this.browserLegendSide);
        this.browserChart.labelsVisibleProperty().bind(this.labelsVisible.selectedProperty());
        this.browserChart.clockwiseProperty().bind(this.clockwise.selectedProperty());
        this.startAngle.setValue(this.browserChart.getStartAngle());
        this.browserChart.startAngleProperty().bind(this.startAngle.valueProperty());
        this.labelLineLength.setValue(this.browserChart.getLabelLineLength());
        this.browserChart.labelLineLengthProperty().bind(this.labelLineLength.valueProperty());

        this.browserChart.setOnMouseClicked(this::onBrowserChartClicked);
    }

    private void onBrowserChartClicked(final MouseEvent event) {
        final var total = this.browserChart.getData().stream().mapToDouble(PieChart.Data::getPieValue).sum();
        for (final var slice : this.browserChart.getData()) {
            if (ChartSupport.isWithin(event.getTarget(), slice.getNode())) {
                this.browserOutput.setText(String.format(Locale.ROOT, "%s: %.1f %% (%.1f %% of the shown total)",
                        slice.getName(), slice.getPieValue(), slice.getPieValue() / total * 100));
                return;
            }
        }
    }

    private void initBudgetChart() {
        this.budgetChart.getData().addAll(
                new PieChart.Data("Development", 45),
                new PieChart.Data("Testing", 20),
                new PieChart.Data("Meetings", 15),
                new PieChart.Data("Documentation", 10));

        this.sliceSelector.setItems(this.budgetChart.getData());
        this.sliceSelector.setConverter(new StringConverter<>() {
            @Override
            public String toString(final PieChart.Data slice) {
                return slice == null ? "" : slice.getName();
            }

            @Override
            public PieChart.Data fromString(final String string) {
                return null;
            }
        });
        this.sliceSelector.valueProperty().subscribe((_, newSlice) -> bindSlice(newSlice));
        this.sliceSelector.setValue(this.budgetChart.getData().getFirst());
    }

    private void bindSlice(final PieChart.Data slice) {
        if (this.boundSlice != null) {
            this.sliceValue.valueProperty().unbindBidirectional(this.boundSlice.pieValueProperty());
        }
        this.boundSlice = slice;
        this.sliceValue.setDisable(slice == null);
        if (slice != null) {
            this.sliceValue.setValue(slice.getPieValue());
            this.sliceValue.valueProperty().bindBidirectional(slice.pieValueProperty());
        }
    }

    @FXML
    private void onAddSlice() {
        var name = EXTRA_SLICES.get(this.extraSliceIndex % EXTRA_SLICES.size());
        if (this.extraSliceIndex >= EXTRA_SLICES.size()) {
            name += " " + (this.extraSliceIndex / EXTRA_SLICES.size() + 1);
        }
        this.extraSliceIndex++;
        final var slice = new PieChart.Data(name, 5 + this.random.nextInt(20));
        this.budgetChart.getData().add(slice);
        this.sliceSelector.setValue(slice);
        this.budgetOutput.setText("Added slice \"" + name + "\".");
    }

    @FXML
    private void onRemoveSlice() {
        final var slice = this.sliceSelector.getValue();
        if (slice == null) {
            this.budgetOutput.setText("No slice selected.");
            return;
        }
        bindSlice(null);
        this.sliceSelector.setValue(null);
        this.budgetChart.getData().remove(slice);
        if (!this.budgetChart.getData().isEmpty()) {
            this.sliceSelector.setValue(this.budgetChart.getData().getFirst());
        }
        this.budgetOutput.setText("Removed slice \"" + slice.getName() + "\".");
    }
}
