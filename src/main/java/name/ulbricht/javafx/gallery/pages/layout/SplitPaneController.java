package name.ulbricht.javafx.gallery.pages.layout;

import name.ulbricht.javafx.gallery.pages.PageSupport;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Orientation;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitPane;
import javafx.util.Subscription;

import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/// Controller of the SplitPane demo page: orientation, divider positions and nested split panes.
public class SplitPaneController {

    @FXML
    private SplitPane split;
    @FXML
    private Label firstSide;
    @FXML
    private ComboBox<Orientation> orientation;
    @FXML
    private Label positionLabel;
    @FXML
    private Slider position;
    @FXML
    private CheckBox resizableWithParent;

    @FXML
    private SplitPane outerSplit;
    @FXML
    private SplitPane innerSplit;
    @FXML
    private Label nestedOutput;

    private final Map<SplitPane.Divider, Subscription> dividerSubscriptions = new IdentityHashMap<>();
    private int addedPanes;

    /// Creates the controller; called by the FXML loader.
    public SplitPaneController() {
    }

    @FXML
    private void initialize() {
        this.orientation.getItems().setAll(Orientation.values());
        this.orientation.setValue(this.split.getOrientation());
        this.split.orientationProperty().bind(this.orientation.valueProperty());
        this.position.valueProperty().bindBidirectional(this.split.getDividers().getFirst().positionProperty());
        this.positionLabel.textProperty()
                .bind(Bindings.format(Locale.ROOT, "Divider position: %.2f", this.position.valueProperty()));
        this.resizableWithParent.selectedProperty().subscribe((_, resizable) ->
                SplitPane.setResizableWithParent(this.firstSide, resizable));

        this.outerSplit.getDividers().forEach(this::watchDivider);
        this.innerSplit.getDividers().forEach(this::watchDivider);
        this.outerSplit.getDividers().addListener((ListChangeListener<SplitPane.Divider>) change -> {
            while (change.next()) {
                change.getRemoved().forEach(this::unwatchDivider);
                change.getAddedSubList().forEach(this::watchDivider);
            }
            updateNestedOutput();
        });
        updateNestedOutput();
    }

    private void watchDivider(final SplitPane.Divider divider) {
        this.dividerSubscriptions.put(divider, divider.positionProperty().subscribe(() -> updateNestedOutput()));
    }

    private void unwatchDivider(final SplitPane.Divider divider) {
        final var subscription = this.dividerSubscriptions.remove(divider);
        if (subscription != null) {
            subscription.unsubscribe();
        }
    }

    private void updateNestedOutput() {
        this.nestedOutput.setText("Outer dividers: " + format(this.outerSplit)
                + "   Inner divider: " + format(this.innerSplit));
    }

    private static String format(final SplitPane pane) {
        return pane.getDividers().stream()
                .map(divider -> String.format(Locale.ROOT, "%.2f", divider.getPosition()))
                .collect(Collectors.joining(", "));
    }

    @FXML
    private void onResetDividers() {
        final var count = this.outerSplit.getDividers().size();
        final var positions = new double[count];
        if (count == 2) {
            positions[0] = 0.25;
            positions[1] = 0.75;
        } else {
            for (var i = 0; i < count; i++) {
                positions[i] = (i + 1.0) / (count + 1.0);
            }
        }
        this.outerSplit.setDividerPositions(positions);
        this.innerSplit.setDividerPositions(0.7);
    }

    @FXML
    private void onAddPane() {
        if (this.outerSplit.getItems().size() >= 6) {
            return;
        }
        this.addedPanes++;
        final var label = PageSupport.demoBox("Pane " + this.addedPanes, this.addedPanes);
        label.setMinWidth(40);
        label.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        this.outerSplit.getItems().add(label);
    }

    @FXML
    private void onRemovePane() {
        if (this.outerSplit.getItems().size() > 2) {
            this.outerSplit.getItems().removeLast();
        }
    }
}
