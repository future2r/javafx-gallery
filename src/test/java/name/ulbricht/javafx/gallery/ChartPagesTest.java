package name.ulbricht.javafx.gallery;

import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks the data and the axes on the chart pages.
class ChartPagesTest extends PageTest {

    @Test
    void barChartOrderChangesTheAxis() throws Exception {
        onPage("bar-chart", () -> {
            final var order = this.<ComboBox<String>>node("languageOrder");
            final var axis = (CategoryAxis) this.<BarChart<Number, String>>node("languageChart").getYAxis();
            assertEquals("Kotlin", axis.getCategories().getFirst());
            order.setValue("Descending");
            layout();
            assertEquals("JavaScript", axis.getCategories().getFirst());
            assertEquals("Kotlin", axis.getCategories().getLast());
            order.setValue("As listed");
            layout();
            assertEquals(List.of("JavaScript", "Python", "SQL"), axis.getCategories().subList(0, 3));
        });
    }

    @Test
    void lineChartWithoutSeriesGetsNoDataPoint() throws Exception {
        onPage("line-chart", () -> {
            final var output = this.<Label>node("salesOutput");
            fire("Add data point");
            assertEquals("Added week 9.", output.getText());
            fire("Remove last series");
            fire("Remove last series");
            fire("Add data point");
            assertEquals("There is no series to add a data point to.", output.getText());
        });
    }

    @Test
    void weekAxisLabelsOnlyWholeWeeks() throws Exception {
        onPage("line-chart", () -> {
            final var chart = this.<LineChart<Number, Number>>node("salesChart");
            chart.setAnimated(false);
            chart.getXAxis().setAnimated(false);
            for (var i = 0; i < 30; i++) {
                layout();
                final var labels = chart.getXAxis().getChildrenUnmodifiable().stream()
                        .filter(Text.class::isInstance).map(text -> ((Text) text).getText())
                        .filter(label -> !label.isEmpty()).toList();
                assertTrue(labels.size() > 1, labels.toString());
                assertTrue(labels.stream().allMatch(label -> label.matches("\\d+")), labels.toString());
                fire("Add data point");
            }
        });
    }

    @Test
    void randomizedAreaChartStaysNearTheOriginalValues() throws Exception {
        onPage("area-chart", () -> {
            final var data = this.<AreaChart<Number, Number>>node("visitorsChart").getData().getLast().getData();
            final var original = data.stream().map(item -> item.getYValue().doubleValue()).toList();
            for (var i = 0; i < 50; i++) {
                fire("Randomize data");
            }
            for (var i = 0; i < data.size(); i++) {
                final var ratio = data.get(i).getYValue().doubleValue() / original.get(i);
                assertTrue(ratio > 0.5 && ratio < 1.5, "Month " + (i + 1) + ": " + ratio);
            }
        });
    }
}
