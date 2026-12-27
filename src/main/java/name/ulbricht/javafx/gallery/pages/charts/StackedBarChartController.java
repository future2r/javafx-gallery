package name.ulbricht.javafx.gallery.pages.charts;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Random;

/// Demo page for [StackedBarChart]: stacked energy mix data and live adding/removing of series.
public class StackedBarChartController {

    private static final List<String> YEARS = List.of("2019", "2020", "2021", "2022", "2023", "2024");
    private static final List<String> WEEKDAYS = List.of("Mon", "Tue", "Wed", "Thu", "Fri");
    private static final List<String> TEAMS =
            List.of("Team Alpha", "Team Beta", "Team Gamma", "Team Delta", "Team Epsilon", "Team Zeta");

    @FXML
    private StackedBarChart<String, Number> energyChart;
    @FXML
    private CategoryAxis energyXAxis;
    @FXML
    private Label energyOutput;
    @FXML
    private TextField energyTitle;
    @FXML
    private CheckBox energyAnimated;
    @FXML
    private CheckBox energyLegend;
    @FXML
    private ComboBox<Side> energyLegendSide;
    @FXML
    private Slider energyCategoryGap;

    @FXML
    private StackedBarChart<String, Number> tasksChart;
    @FXML
    private CategoryAxis tasksXAxis;
    @FXML
    private Label tasksOutput;

    private final Random random = new Random(3);

    /// Creates the controller; called by the FXML loader.
    public StackedBarChartController() {
    }

    @FXML
    private void initialize() {
        initEnergyChart();
        initTasksChart();
    }

    private void initEnergyChart() {
        this.energyXAxis.setCategories(FXCollections.observableArrayList(YEARS));
        this.energyChart.getData().add(yearSeries("Coal", 171, 134, 165, 179, 131, 105));
        this.energyChart.getData().add(yearSeries("Natural gas", 90, 95, 89, 79, 76, 72));
        this.energyChart.getData().add(yearSeries("Nuclear", 75, 64, 69, 35, 7, 0));
        this.energyChart.getData().add(yearSeries("Wind", 126, 132, 114, 125, 142, 136));
        this.energyChart.getData().add(yearSeries("Solar", 46, 50, 49, 61, 62, 72));

        ChartSupport.bindCommonOptions(this.energyChart, this.energyTitle, this.energyAnimated, this.energyLegend,
                this.energyLegendSide);
        this.energyCategoryGap.setValue(this.energyChart.getCategoryGap());
        this.energyChart.categoryGapProperty().bind(this.energyCategoryGap.valueProperty());
        this.energyChart.setOnMouseClicked(e -> ChartSupport.findData(this.energyChart, e.getTarget())
                .ifPresent(hit -> this.energyOutput.setText(hit.series().getName() + ", " + hit.data().getXValue()
                        + ": " + hit.data().getYValue() + " TWh")));
    }

    private void initTasksChart() {
        this.tasksXAxis.setCategories(FXCollections.observableArrayList(WEEKDAYS));
        onAddSeries();
        onAddSeries();
        onAddSeries();
        this.tasksChart.setOnMouseClicked(e -> ChartSupport.findData(this.tasksChart, e.getTarget())
                .ifPresent(hit -> this.tasksOutput.setText(hit.series().getName() + ", " + hit.data().getXValue()
                        + ": " + hit.data().getYValue() + " tasks")));
    }

    private static XYChart.Series<String, Number> yearSeries(final String name, final int... values) {
        final var series = new XYChart.Series<String, Number>();
        series.setName(name);
        for (var i = 0; i < values.length; i++) {
            series.getData().add(new XYChart.Data<>(YEARS.get(i), values[i]));
        }
        return series;
    }

    @FXML
    private void onAddSeries() {
        final var count = this.tasksChart.getData().size();
        if (count >= TEAMS.size()) {
            this.tasksOutput.setText("All " + TEAMS.size() + " teams are shown.");
            return;
        }
        final var series = new XYChart.Series<String, Number>();
        series.setName(TEAMS.get(count));
        for (final var day : WEEKDAYS) {
            series.getData().add(new XYChart.Data<>(day, 2 + this.random.nextInt(10)));
        }
        this.tasksChart.getData().add(series);
        this.tasksOutput.setText("Added \"" + series.getName() + "\".");
    }

    @FXML
    private void onRemoveSeries() {
        if (this.tasksChart.getData().isEmpty()) {
            this.tasksOutput.setText("There is no series left to remove.");
            return;
        }
        final var removed = this.tasksChart.getData().removeLast();
        this.tasksOutput.setText("Removed \"" + removed.getName() + "\".");
    }

    @FXML
    private void onRandomize() {
        for (final var series : this.tasksChart.getData()) {
            for (final var data : series.getData()) {
                data.setYValue(2 + this.random.nextInt(10));
            }
        }
        this.tasksOutput.setText("Values randomized.");
    }
}
