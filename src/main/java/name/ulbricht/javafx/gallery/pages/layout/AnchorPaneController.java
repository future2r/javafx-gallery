package name.ulbricht.javafx.gallery.pages.layout;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.AnchorPane;

import java.util.function.BiConsumer;

/// Controller of the AnchorPane demo page: toggling anchors and a resizable anchored layout.
public class AnchorPaneController {

    @FXML
    private AnchorPane anchorPane;
    @FXML
    private Label anchoredBox;
    @FXML
    private CheckBox anchorTop;
    @FXML
    private CheckBox anchorLeft;
    @FXML
    private CheckBox anchorRight;
    @FXML
    private CheckBox anchorBottom;
    @FXML
    private Label offsetLabel;
    @FXML
    private Slider offset;

    @FXML
    private AnchorPane dialogPane;
    @FXML
    private Label paneWidthLabel;
    @FXML
    private Slider paneWidth;
    @FXML
    private Label paneHeightLabel;
    @FXML
    private Slider paneHeight;

    /// Creates the controller; called by the FXML loader.
    public AnchorPaneController() {
    }

    @FXML
    private void initialize() {
        this.offsetLabel.textProperty().bind(Bindings.format("Offset: %.0f", this.offset.valueProperty()));
        this.anchorTop.selectedProperty().subscribe((_, _) -> updateAnchors());
        this.anchorLeft.selectedProperty().subscribe((_, _) -> updateAnchors());
        this.anchorRight.selectedProperty().subscribe((_, _) -> updateAnchors());
        this.anchorBottom.selectedProperty().subscribe((_, _) -> updateAnchors());
        this.offset.valueProperty().subscribe((_, _) -> updateAnchors());
        updateAnchors();

        this.dialogPane.prefWidthProperty().bind(this.paneWidth.valueProperty());
        this.dialogPane.prefHeightProperty().bind(this.paneHeight.valueProperty());
        this.paneWidthLabel.textProperty().bind(Bindings.format("Width: %.0f", this.paneWidth.valueProperty()));
        this.paneHeightLabel.textProperty().bind(Bindings.format("Height: %.0f", this.paneHeight.valueProperty()));
    }

    private void updateAnchors() {
        final Double value = this.offset.getValue();
        apply(this.anchorTop, AnchorPane::setTopAnchor, value);
        apply(this.anchorLeft, AnchorPane::setLeftAnchor, value);
        apply(this.anchorRight, AnchorPane::setRightAnchor, value);
        apply(this.anchorBottom, AnchorPane::setBottomAnchor, value);
        // a child without anchors is placed at its layout position
        if (!this.anchorTop.isSelected() && !this.anchorBottom.isSelected()) {
            this.anchoredBox.setLayoutY(0);
        }
        if (!this.anchorLeft.isSelected() && !this.anchorRight.isSelected()) {
            this.anchoredBox.setLayoutX(0);
        }
        this.anchorPane.requestLayout();
    }

    private void apply(final CheckBox toggle, final BiConsumer<Node, Double> setter, final Double value) {
        setter.accept(this.anchoredBox, toggle.isSelected() ? value : null);
    }
}
