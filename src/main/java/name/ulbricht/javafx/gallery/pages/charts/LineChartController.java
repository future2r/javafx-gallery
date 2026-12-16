package name.ulbricht.javafx.gallery.pages.charts;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.util.Random;

/// Demo page for [LineChart]: a static multi-series chart, live editing of series and data points and a
/// chart updated by a [Timeline].
public class LineChartController implements Disposable {

    private static final String[] MONTHS = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    private static final int LIVE_WINDOW = 60;

    @FXML
    private LineChart<String, Number> temperatureChart;
    @FXML
    private CategoryAxis temperatureXAxis;
    @FXML
    private NumberAxis temperatureYAxis;
    @FXML
    private Label temperatureOutput;
    @FXML
    private TextField temperatureTitle;
    @FXML
    private TextField temperatureXLabel;
    @FXML
    private TextField temperatureYLabel;
    @FXML
    private CheckBox temperatureAnimated;
    @FXML
    private CheckBox temperatureSymbols;
    @FXML
    private CheckBox temperatureLegend;
    @FXML
    private ComboBox<Side> temperatureLegendSide;

    @FXML
    private LineChart<Number, Number> salesChart;
    @FXML
    private NumberAxis salesXAxis;
    @FXML
    private Label salesOutput;

    @FXML
    private LineChart<Number, Number> liveChart;
    @FXML
    private NumberAxis liveXAxis;
    @FXML
    private CheckBox liveRunning;
    @FXML
    private Slider liveSpeed;

    private final Random random = new Random(42);
    private int nextWeek = 9;
    private int seriesCounter;

    private final XYChart.Series<Number, Number> cpuSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> memorySeries = new XYChart.Series<>();
    private Timeline liveTimeline;
    private int liveX;
    private double cpu = 35;
    private double memory = 55;

    /// Creates the controller; called by the FXML loader.
    public LineChartController() {
    }

    @FXML
    private void initialize() {
        initTemperatureChart();
        initSalesChart();
        initLiveChart();
    }

    private void initTemperatureChart() {
        this.temperatureChart.getData().add(temperatureSeries("Berlin",
                0.6, 1.8, 5.2, 10.0, 14.6, 17.9, 19.9, 19.4, 15.2, 10.2, 5.3, 1.9));
        this.temperatureChart.getData().add(temperatureSeries("Madrid",
                6.3, 7.9, 11.2, 12.9, 16.7, 22.4, 25.6, 25.1, 20.9, 15.1, 9.9, 6.9));
        this.temperatureChart.getData().add(temperatureSeries("Oslo",
                -4.3, -4.0, -0.2, 4.5, 10.8, 15.2, 16.4, 15.2, 10.8, 6.3, 0.7, -3.1));

        ChartSupport.bindCommonOptions(this.temperatureChart, this.temperatureTitle, this.temperatureAnimated,
                this.temperatureLegend, this.temperatureLegendSide);
        ChartSupport.bindAxisLabel(this.temperatureXAxis, this.temperatureXLabel);
        ChartSupport.bindAxisLabel(this.temperatureYAxis, this.temperatureYLabel);
        this.temperatureSymbols.setSelected(this.temperatureChart.getCreateSymbols());
        this.temperatureChart.createSymbolsProperty().bind(this.temperatureSymbols.selectedProperty());

        this.temperatureChart.setOnMouseClicked(e -> ChartSupport.findData(this.temperatureChart, e.getTarget())
                .ifPresent(hit -> this.temperatureOutput.setText(hit.series().getName() + ", " + hit.data().getXValue()
                        + ": " + ChartSupport.format(hit.data().getYValue()) + " °C")));
    }

    private static XYChart.Series<String, Number> temperatureSeries(final String city, final double... values) {
        final var series = new XYChart.Series<String, Number>();
        series.setName(city);
        for (var i = 0; i < values.length; i++) {
            series.getData().add(new XYChart.Data<>(MONTHS[i], values[i]));
        }
        return series;
    }

    private void initSalesChart() {
        // auto ranging may choose half weeks as tick unit; only whole weeks get a label
        this.salesXAxis.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(final Number week) {
                final var value = week.doubleValue();
                return value == Math.rint(value) ? String.valueOf((long) value) : "";
            }

            @Override
            public Number fromString(final String string) {
                return Long.valueOf(string);
            }
        });
        onAddSeries();
        onAddSeries();
    }

    @FXML
    private void onAddSeries() {
        this.seriesCounter++;
        final var series = new XYChart.Series<Number, Number>();
        series.setName("Product " + (char) ('A' + (this.seriesCounter - 1) % 26));
        final var firstWeek = this.salesChart.getData().isEmpty() ? 1 : firstWeek();
        double value = 40 + this.random.nextInt(60);
        for (var week = firstWeek; week < this.nextWeek; week++) {
            value = nextValue(value);
            series.getData().add(new XYChart.Data<>(week, value));
        }
        this.salesChart.getData().add(series);
        this.salesOutput.setText("Added series \"" + series.getName() + "\".");
    }

    @FXML
    private void onRemoveSeries() {
        if (this.salesChart.getData().isEmpty()) {
            this.salesOutput.setText("There is no series left to remove.");
            return;
        }
        final var removed = this.salesChart.getData().removeLast();
        this.salesOutput.setText("Removed series \"" + removed.getName() + "\".");
    }

    @FXML
    private void onAddPoint() {
        if (this.salesChart.getData().isEmpty()) {
            this.salesOutput.setText("There is no series to add a data point to.");
            return;
        }
        for (final var series : this.salesChart.getData()) {
            final var last = series.getData().isEmpty() ? 60 : series.getData().getLast().getYValue().doubleValue();
            series.getData().add(new XYChart.Data<>(this.nextWeek, nextValue(last)));
        }
        this.salesOutput.setText("Added week " + this.nextWeek + ".");
        this.nextWeek++;
    }

    @FXML
    private void onRemovePoint() {
        var removed = false;
        for (final var series : this.salesChart.getData()) {
            if (!series.getData().isEmpty()) {
                series.getData().removeFirst();
                removed = true;
            }
        }
        this.salesOutput.setText(removed ? "Removed the first data point of every series." : "No data points left.");
    }

    private int firstWeek() {
        var first = this.nextWeek;
        for (final var series : this.salesChart.getData()) {
            if (!series.getData().isEmpty()) {
                first = Math.min(first, series.getData().getFirst().getXValue().intValue());
            }
        }
        return first;
    }

    private double nextValue(final double previous) {
        return Math.max(5, Math.round(previous + this.random.nextGaussian() * 12));
    }

    private void initLiveChart() {
        this.cpuSeries.setName("CPU");
        this.memorySeries.setName("Memory");
        for (var i = 0; i < LIVE_WINDOW; i++) {
            addLiveSample();
        }
        this.liveChart.getData().add(this.cpuSeries);
        this.liveChart.getData().add(this.memorySeries);

        this.liveTimeline = new Timeline(new KeyFrame(Duration.millis(250), _ -> addLiveSample()));
        this.liveTimeline.setCycleCount(Animation.INDEFINITE);
        this.liveTimeline.rateProperty().bind(this.liveSpeed.valueProperty());
        this.liveRunning.selectedProperty().subscribe((_, running) -> {
            if (running) {
                this.liveTimeline.play();
            } else {
                this.liveTimeline.pause();
            }
        });
        this.liveTimeline.play();
    }

    private void addLiveSample() {
        this.liveX++;
        this.cpu = Math.clamp(this.cpu + this.random.nextGaussian() * 8, 2, 98);
        this.memory = Math.clamp(this.memory + this.random.nextGaussian() * 2, 20, 95);
        this.cpuSeries.getData().add(new XYChart.Data<>(this.liveX, this.cpu));
        this.memorySeries.getData().add(new XYChart.Data<>(this.liveX, this.memory));
        if (this.cpuSeries.getData().size() > LIVE_WINDOW) {
            this.cpuSeries.getData().removeFirst();
            this.memorySeries.getData().removeFirst();
        }
        this.liveXAxis.setLowerBound(Math.max(0, this.liveX - LIVE_WINDOW));
        this.liveXAxis.setUpperBound(Math.max(LIVE_WINDOW, this.liveX));
    }

    @Override
    public void dispose() {
        this.liveTimeline.stop();
    }
}
