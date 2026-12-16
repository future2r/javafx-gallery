package name.ulbricht.javafx.gallery.pages.charts;

import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/// Demo page for [ScatterChart]: two point clouds with layout options and a chart that adds points where the
/// user clicks.
public class ScatterChartController {

    @FXML
    private ScatterChart<Number, Number> bodyChart;
    @FXML
    private NumberAxis bodyXAxis;
    @FXML
    private NumberAxis bodyYAxis;
    @FXML
    private Label bodyOutput;
    @FXML
    private TextField bodyTitle;
    @FXML
    private TextField bodyXLabel;
    @FXML
    private TextField bodyYLabel;
    @FXML
    private CheckBox bodyAnimated;
    @FXML
    private CheckBox bodyLegend;
    @FXML
    private ComboBox<Side> bodyLegendSide;
    @FXML
    private CheckBox verticalGridLines;
    @FXML
    private CheckBox horizontalGridLines;
    @FXML
    private CheckBox alternativeRows;

    @FXML
    private ScatterChart<Number, Number> drawChart;
    @FXML
    private NumberAxis drawXAxis;
    @FXML
    private NumberAxis drawYAxis;
    @FXML
    private Label drawOutput;
    @FXML
    private ComboBox<String> drawSeries;

    private final Random random = new Random(13);
    private final XYChart.Series<Number, Number> women = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> men = new XYChart.Series<>();

    /// Creates the controller; called by the FXML loader.
    public ScatterChartController() {
    }

    @FXML
    private void initialize() {
        this.women.setName("Women");
        this.men.setName("Men");
        this.women.getData().setAll(generate(165, 7, 62, 9));
        this.men.getData().setAll(generate(179, 7, 80, 11));
        this.bodyChart.getData().add(this.women);
        this.bodyChart.getData().add(this.men);

        ChartSupport.bindCommonOptions(this.bodyChart, this.bodyTitle, this.bodyAnimated, this.bodyLegend,
                this.bodyLegendSide);
        ChartSupport.bindAxisLabel(this.bodyXAxis, this.bodyXLabel);
        ChartSupport.bindAxisLabel(this.bodyYAxis, this.bodyYLabel);
        this.bodyChart.verticalGridLinesVisibleProperty().bind(this.verticalGridLines.selectedProperty());
        this.bodyChart.horizontalGridLinesVisibleProperty().bind(this.horizontalGridLines.selectedProperty());
        this.bodyChart.alternativeRowFillVisibleProperty().bind(this.alternativeRows.selectedProperty());
        this.bodyChart.setOnMouseClicked(e -> ChartSupport.findData(this.bodyChart, e.getTarget())
                .ifPresent(hit -> this.bodyOutput.setText(hit.series().getName() + ": "
                        + ChartSupport.format(hit.data().getXValue()) + " cm, "
                        + ChartSupport.format(hit.data().getYValue()) + " kg")));

        for (final var name : List.of("Series A", "Series B", "Series C")) {
            final var series = new XYChart.Series<Number, Number>();
            series.setName(name);
            this.drawChart.getData().add(series);
            this.drawSeries.getItems().add(name);
        }
        this.drawSeries.getSelectionModel().selectFirst();
        this.drawChart.setOnMouseClicked(this::onDrawChartClicked);
    }

    private List<XYChart.Data<Number, Number>> generate(final double meanHeight, final double sdHeight,
                                                         final double meanWeight, final double sdWeight) {
        final var points = new ArrayList<XYChart.Data<Number, Number>>();
        for (var i = 0; i < 40; i++) {
            final var z = this.random.nextGaussian();
            final var height = meanHeight + z * sdHeight;
            // weight correlates with height
            final var weight = meanWeight + (0.7 * z + 0.7 * this.random.nextGaussian()) * sdWeight;
            points.add(new XYChart.Data<>(Math.round(height * 10) / 10.0, Math.round(weight * 10) / 10.0));
        }
        return points;
    }

    @FXML
    private void onRegenerate() {
        this.women.getData().setAll(generate(165, 7, 62, 9));
        this.men.getData().setAll(generate(179, 7, 80, 11));
        this.bodyOutput.setText("New random samples generated.");
    }

    private void onDrawChartClicked(final MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        final var hit = ChartSupport.findData(this.drawChart, event.getTarget());
        if (hit.isPresent()) {
            hit.get().series().getData().remove(hit.get().data());
            this.drawOutput.setText("Removed a point from " + hit.get().series().getName() + ".");
            return;
        }
        final var x = this.drawXAxis.getValueForDisplay(
                this.drawXAxis.sceneToLocal(event.getSceneX(), event.getSceneY()).getX()).doubleValue();
        final var y = this.drawYAxis.getValueForDisplay(
                this.drawYAxis.sceneToLocal(event.getSceneX(), event.getSceneY()).getY()).doubleValue();
        if (x < this.drawXAxis.getLowerBound() || x > this.drawXAxis.getUpperBound()
                || y < this.drawYAxis.getLowerBound() || y > this.drawYAxis.getUpperBound()) {
            return;
        }
        final var index = Math.max(0, this.drawSeries.getSelectionModel().getSelectedIndex());
        final var series = this.drawChart.getData().get(index);
        series.getData().add(new XYChart.Data<>(x, y));
        this.drawOutput.setText(String.format(Locale.ROOT, "Added (%.1f, %.1f) to %s – %d points in total.",
                x, y, series.getName(), pointCount()));
    }

    private int pointCount() {
        return this.drawChart.getData().stream().mapToInt(series -> series.getData().size()).sum();
    }

    @FXML
    private void onClearPoints() {
        for (final var series : this.drawChart.getData()) {
            series.getData().clear();
        }
        this.drawOutput.setText("All points removed.");
    }
}
