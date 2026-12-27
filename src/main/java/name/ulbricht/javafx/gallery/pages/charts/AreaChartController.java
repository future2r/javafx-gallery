package name.ulbricht.javafx.gallery.pages.charts;

import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.StackedAreaChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/// Demo page for [AreaChart] and [StackedAreaChart].
public class AreaChartController {

    @FXML
    private AreaChart<Number, Number> visitorsChart;
    @FXML
    private Label visitorsOutput;
    @FXML
    private TextField visitorsTitle;
    @FXML
    private CheckBox visitorsAnimated;
    @FXML
    private CheckBox visitorsSymbols;
    @FXML
    private CheckBox visitorsLegend;
    @FXML
    private ComboBox<Side> visitorsLegendSide;

    @FXML
    private StackedAreaChart<Number, Number> stackedChart;
    @FXML
    private CheckBox showIndustry;
    @FXML
    private CheckBox showHouseholds;
    @FXML
    private CheckBox showTransport;
    @FXML
    private CheckBox showServices;
    @FXML
    private CheckBox stackedSymbols;

    private final Random random = new Random(7);
    private final List<SeriesToggle> stackedSeries = new ArrayList<>();

    private record SeriesToggle(CheckBox toggle, XYChart.Series<Number, Number> series) {
    }

    /// Creates the controller; called by the FXML loader.
    public AreaChartController() {
    }

    @FXML
    private void initialize() {
        initVisitorsChart();
        initStackedChart();
    }

    private void initVisitorsChart() {
        this.visitorsChart.getData().add(monthlySeries("Desktop", 42, 45, 48, 44, 40, 36, 33, 35, 43, 47, 50, 53));
        this.visitorsChart.getData().add(monthlySeries("Mobile", 30, 34, 39, 45, 52, 58, 63, 61, 55, 49, 44, 41));
        this.visitorsChart.getData().add(monthlySeries("Tablet", 8, 9, 10, 12, 13, 15, 17, 16, 13, 11, 10, 12));

        ChartSupport.bindCommonOptions(this.visitorsChart, this.visitorsTitle, this.visitorsAnimated,
                this.visitorsLegend, this.visitorsLegendSide);
        this.visitorsSymbols.setSelected(this.visitorsChart.getCreateSymbols());
        this.visitorsChart.createSymbolsProperty().bind(this.visitorsSymbols.selectedProperty());
        this.visitorsChart.setOnMouseClicked(e -> ChartSupport.findData(this.visitorsChart, e.getTarget())
                .ifPresent(hit -> this.visitorsOutput.setText(hit.series().getName() + ", month "
                        + hit.data().getXValue() + ": " + hit.data().getYValue() + "k visitors")));
    }

    private void initStackedChart() {
        this.stackedSeries.add(new SeriesToggle(this.showIndustry,
                yearlySeries("Industry", 225, 228, 226, 221, 205, 214, 208, 190, 182, 180)));
        this.stackedSeries.add(new SeriesToggle(this.showHouseholds,
                yearlySeries("Households", 128, 130, 127, 126, 129, 135, 131, 121, 118, 119)));
        this.stackedSeries.add(new SeriesToggle(this.showTransport,
                yearlySeries("Transport", 12, 12, 13, 13, 14, 14, 16, 18, 21, 24)));
        this.stackedSeries.add(new SeriesToggle(this.showServices,
                yearlySeries("Services", 145, 146, 144, 143, 140, 133, 137, 134, 130, 128)));
        for (final var entry : this.stackedSeries) {
            entry.toggle().selectedProperty().subscribe((_, _) -> updateStackedSeries());
        }
        updateStackedSeries();
        this.stackedSymbols.setSelected(false);
        this.stackedChart.createSymbolsProperty().bind(this.stackedSymbols.selectedProperty());
    }

    /// Adds or removes series so that the chart shows exactly the selected ones, in their original order.
    private void updateStackedSeries() {
        var index = 0;
        for (final var entry : this.stackedSeries) {
            final var shown = this.stackedChart.getData().contains(entry.series());
            if (entry.toggle().isSelected()) {
                if (!shown) {
                    this.stackedChart.getData().add(index, entry.series());
                }
                index++;
            } else if (shown) {
                this.stackedChart.getData().remove(entry.series());
            }
        }
    }

    @FXML
    private void onRandomize() {
        for (final var series : this.visitorsChart.getData()) {
            for (final var data : series.getData()) {
                final var factor = 0.6 + this.random.nextDouble() * 0.8;
                data.setYValue(Math.round((double) data.getExtraValue() * factor));
            }
        }
        this.visitorsOutput.setText("Data randomized.");
    }

    private static XYChart.Series<Number, Number> monthlySeries(final String name, final double... values) {
        final var series = new XYChart.Series<Number, Number>();
        series.setName(name);
        for (var i = 0; i < values.length; i++) {
            // the extra value keeps the original value for onRandomize()
            series.getData().add(new XYChart.Data<>(i + 1, values[i], values[i]));
        }
        return series;
    }

    private static XYChart.Series<Number, Number> yearlySeries(final String name, final double... values) {
        final var series = new XYChart.Series<Number, Number>();
        series.setName(name);
        for (var i = 0; i < values.length; i++) {
            series.getData().add(new XYChart.Data<>(2015 + i, values[i]));
        }
        return series;
    }
}
