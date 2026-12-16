package name.ulbricht.javafx.gallery.pages.charts;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/// Demo page for [BarChart]: grouped vertical bars, a horizontal bar chart and live updated values.
public class BarChartController implements Disposable {

    private static final String[] QUARTERS = {"Q1", "Q2", "Q3", "Q4"};
    private static final String ORDER_AS_LISTED = "As listed";
    private static final String ORDER_ASCENDING = "Ascending";
    private static final String ORDER_DESCENDING = "Descending";

    private record Language(String name, double share) {
    }

    private static final List<Language> LANGUAGES = List.of(
            new Language("JavaScript", 62.3), new Language("Python", 51.0), new Language("SQL", 51.5),
            new Language("TypeScript", 38.5), new Language("Java", 30.3), new Language("C#", 27.1),
            new Language("C++", 23.0), new Language("Go", 13.5), new Language("Rust", 13.1),
            new Language("Kotlin", 9.4));

    @FXML
    private BarChart<String, Number> revenueChart;
    @FXML
    private NumberAxis revenueYAxis;
    @FXML
    private Label revenueOutput;
    @FXML
    private TextField revenueTitle;
    @FXML
    private TextField revenueYLabel;
    @FXML
    private CheckBox revenueAnimated;
    @FXML
    private CheckBox revenueLegend;
    @FXML
    private ComboBox<Side> revenueLegendSide;
    @FXML
    private Slider barGap;
    @FXML
    private Slider categoryGap;

    @FXML
    private BarChart<Number, String> languageChart;
    @FXML
    private CategoryAxis languageAxis;
    @FXML
    private ComboBox<String> languageOrder;

    @FXML
    private BarChart<String, Number> loadChart;
    @FXML
    private CheckBox loadRunning;

    private final Random random = new Random(11);
    private Timeline loadTimeline;

    /// Creates the controller; called by the FXML loader.
    public BarChartController() {
    }

    @FXML
    private void initialize() {
        initRevenueChart();
        initLanguageChart();
        initLoadChart();
    }

    private void initRevenueChart() {
        this.revenueChart.getData().add(quarterSeries("Europe", 32.4, 35.1, 31.8, 40.2));
        this.revenueChart.getData().add(quarterSeries("North America", 41.0, 43.7, 45.2, 52.9));
        this.revenueChart.getData().add(quarterSeries("Asia", 25.3, 29.8, 34.6, 38.1));

        ChartSupport.bindCommonOptions(this.revenueChart, this.revenueTitle, this.revenueAnimated, this.revenueLegend,
                this.revenueLegendSide);
        ChartSupport.bindAxisLabel(this.revenueYAxis, this.revenueYLabel);
        this.barGap.setValue(this.revenueChart.getBarGap());
        this.revenueChart.barGapProperty().bind(this.barGap.valueProperty());
        this.categoryGap.setValue(this.revenueChart.getCategoryGap());
        this.revenueChart.categoryGapProperty().bind(this.categoryGap.valueProperty());

        this.revenueChart.setOnMouseClicked(e -> ChartSupport.findData(this.revenueChart, e.getTarget())
                .ifPresent(hit -> this.revenueOutput.setText(hit.series().getName() + ", " + hit.data().getXValue()
                        + ": " + ChartSupport.format(hit.data().getYValue()) + " million €")));
    }

    private static XYChart.Series<String, Number> quarterSeries(final String name, final double... values) {
        final var series = new XYChart.Series<String, Number>();
        series.setName(name);
        for (var i = 0; i < values.length; i++) {
            series.getData().add(new XYChart.Data<>(QUARTERS[i], values[i]));
        }
        return series;
    }

    @FXML
    private void onRandomizeRevenue() {
        for (final var series : this.revenueChart.getData()) {
            for (final var data : series.getData()) {
                data.setYValue(Math.round((20 + this.random.nextDouble() * 40) * 10) / 10.0);
            }
        }
        this.revenueOutput.setText("Values randomized.");
    }

    private void initLanguageChart() {
        this.languageOrder.getItems().setAll(ORDER_AS_LISTED, ORDER_ASCENDING, ORDER_DESCENDING);
        this.languageOrder.valueProperty().subscribe((_, _) -> updateLanguageChart());
        this.languageOrder.setValue(ORDER_ASCENDING);
    }

    private void updateLanguageChart() {
        final var languages = new ArrayList<Language>(LANGUAGES);
        if (ORDER_ASCENDING.equals(this.languageOrder.getValue())) {
            languages.sort(Comparator.comparingDouble(Language::share));
        } else if (ORDER_DESCENDING.equals(this.languageOrder.getValue())) {
            languages.sort(Comparator.comparingDouble(Language::share).reversed());
        }
        final var series = new XYChart.Series<Number, String>();
        series.setName("Share");
        for (final var language : languages) {
            series.getData().add(new XYChart.Data<>(language.share(), language.name()));
        }
        // set explicitly: the axis would otherwise keep its old order, because the category names stay the same
        this.languageAxis.setCategories(FXCollections.observableArrayList(
                languages.stream().map(Language::name).toList()));
        this.languageChart.getData().setAll(List.of(series));
    }

    private void initLoadChart() {
        final var cpuSeries = new XYChart.Series<String, Number>();
        cpuSeries.setName("CPU");
        final var ioSeries = new XYChart.Series<String, Number>();
        ioSeries.setName("I/O");
        for (final var server : List.of("web-01", "web-02", "db-01", "cache-01", "batch-01")) {
            cpuSeries.getData().add(new XYChart.Data<>(server, 20 + this.random.nextInt(60)));
            ioSeries.getData().add(new XYChart.Data<>(server, 10 + this.random.nextInt(50)));
        }
        this.loadChart.getData().add(cpuSeries);
        this.loadChart.getData().add(ioSeries);

        this.loadTimeline = new Timeline(new KeyFrame(Duration.seconds(1.5), _ -> updateLoad()));
        this.loadTimeline.setCycleCount(Animation.INDEFINITE);
        this.loadRunning.selectedProperty().subscribe((_, running) -> {
            if (running) {
                this.loadTimeline.play();
            } else {
                this.loadTimeline.pause();
            }
        });
        this.loadTimeline.play();
    }

    private void updateLoad() {
        for (final var series : this.loadChart.getData()) {
            for (final var data : series.getData()) {
                final var value = data.getYValue().doubleValue() + this.random.nextGaussian() * 15;
                data.setYValue(Math.clamp(value, 2, 98));
            }
        }
    }

    @Override
    public void dispose() {
        this.loadTimeline.stop();
    }
}
