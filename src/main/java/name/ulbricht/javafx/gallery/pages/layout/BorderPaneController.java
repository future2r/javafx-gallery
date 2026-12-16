package name.ulbricht.javafx.gallery.pages.layout;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;

import java.util.List;

/// Controller of the BorderPane demo page: toggling the five regions and a typical application layout.
public class BorderPaneController {

    @FXML
    private BorderPane regionsPane;
    @FXML
    private Label topBox;
    @FXML
    private Label leftBox;
    @FXML
    private Label centerBox;
    @FXML
    private Label rightBox;
    @FXML
    private Label bottomBox;
    @FXML
    private CheckBox showTop;
    @FXML
    private CheckBox showLeft;
    @FXML
    private CheckBox showCenter;
    @FXML
    private CheckBox showRight;
    @FXML
    private CheckBox showBottom;
    @FXML
    private Label marginLabel;
    @FXML
    private Slider margin;

    @FXML
    private ListView<String> navigationList;
    @FXML
    private TextArea editor;
    @FXML
    private Label statusLabel;

    /// Creates the controller; called by the FXML loader.
    public BorderPaneController() {
    }

    @FXML
    private void initialize() {
        bindRegion(this.showTop, this.regionsPane.topProperty(), this.topBox);
        bindRegion(this.showLeft, this.regionsPane.leftProperty(), this.leftBox);
        bindRegion(this.showCenter, this.regionsPane.centerProperty(), this.centerBox);
        bindRegion(this.showRight, this.regionsPane.rightProperty(), this.rightBox);
        bindRegion(this.showBottom, this.regionsPane.bottomProperty(), this.bottomBox);

        this.marginLabel.textProperty()
                .bind(Bindings.format("Margin of all regions: %.0f", this.margin.valueProperty()));
        this.margin.valueProperty().subscribe((_, value) -> {
            final var insets = new Insets(value.doubleValue());
            for (final Node node : List.of(this.topBox, this.leftBox, this.centerBox, this.rightBox, this.bottomBox)) {
                BorderPane.setMargin(node, insets);
            }
        });

        this.navigationList.getItems().setAll("Inbox", "Drafts", "Sent", "Archive", "Trash");
        this.navigationList.getSelectionModel().selectedItemProperty().subscribe((_, item) -> {
            if (item != null) {
                this.editor.setText("Content of \"" + item + "\" would be shown here.");
            }
        });
        this.navigationList.getSelectionModel().selectFirst();
        this.statusLabel.textProperty().bind(Bindings.createStringBinding(
                () -> "Characters: " + this.editor.getLength() + "   Folder: "
                        + this.navigationList.getSelectionModel().getSelectedItem(),
                this.editor.lengthProperty(), this.navigationList.getSelectionModel().selectedItemProperty()));
    }

    private static void bindRegion(final CheckBox toggle, final ObjectProperty<Node> region, final Node node) {
        toggle.selectedProperty().subscribe((_, show) -> region.set(show ? node : null));
    }
}
