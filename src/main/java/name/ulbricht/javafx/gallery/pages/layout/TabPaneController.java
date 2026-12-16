package name.ulbricht.javafx.gallery.pages.layout;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;

/// Controller of the TabPane demo page: closing policy, side, drag policy, adding tabs and tab decorations.
public class TabPaneController {

    @FXML
    private TabPane tabPane;
    @FXML
    private Label tabOutput;
    @FXML
    private ComboBox<TabPane.TabClosingPolicy> closingPolicy;
    @FXML
    private ComboBox<Side> side;
    @FXML
    private ComboBox<TabPane.TabDragPolicy> dragPolicy;

    @FXML
    private TabPane graphicTabs;
    @FXML
    private Tab homeTab;
    @FXML
    private Tab mailTab;
    @FXML
    private Tab settingsTab;
    @FXML
    private CheckBox fixedWidth;
    @FXML
    private CheckBox floating;

    private int tabCounter = 3;

    /// Creates the controller; called by the FXML loader.
    public TabPaneController() {
    }

    @FXML
    private void initialize() {
        this.closingPolicy.getItems().setAll(TabPane.TabClosingPolicy.values());
        this.closingPolicy.setValue(TabPane.TabClosingPolicy.SELECTED_TAB);
        this.tabPane.tabClosingPolicyProperty().bind(this.closingPolicy.valueProperty());
        this.side.getItems().setAll(Side.values());
        this.side.setValue(Side.TOP);
        this.tabPane.sideProperty().bind(this.side.valueProperty());
        this.dragPolicy.getItems().setAll(TabPane.TabDragPolicy.values());
        this.dragPolicy.setValue(TabPane.TabDragPolicy.REORDER);
        this.tabPane.tabDragPolicyProperty().bind(this.dragPolicy.valueProperty());

        this.tabPane.getTabs().forEach(this::registerClosedHandler);
        this.tabPane.getSelectionModel().selectedItemProperty().subscribe((_, tab) ->
                this.tabOutput.setText(tab == null ? "No tab selected." : "Selected tab: " + tab.getText()));
        final var selected = this.tabPane.getSelectionModel().getSelectedItem();
        this.tabOutput.setText(selected == null ? "No tab selected." : "Selected tab: " + selected.getText());

        this.homeTab.setGraphic(icon("M8 1.5 1 7.5h2v7h4v-4h2v4h4v-7h2z", "#3d8fd1"));
        this.mailTab.setGraphic(new Circle(5, Color.web("#e5734b")));
        this.mailTab.setTooltip(new Tooltip("3 unread messages"));
        this.settingsTab.setGraphic(icon("M8 5a3 3 0 1 0 0 6 3 3 0 0 0 0-6zm0-4 1.2 2.1 2.4-.5.5 2.4L14.2 6 13 8l1.2 2"
                + "-2.1 1-.5 2.4-2.4-.5L8 15l-1.2-2.1-2.4.5-.5-2.4L1.8 10 3 8 1.8 6l2.1-1 .5-2.4 2.4.5z", "#56b16a"));
        for (final var tab : this.graphicTabs.getTabs()) {
            if (tab.getContent() instanceof Label label) {
                label.setPadding(new Insets(16));
            }
        }
        this.fixedWidth.selectedProperty().subscribe((_, fixed) -> {
            this.graphicTabs.setTabMinWidth(fixed ? 120 : 0);
            this.graphicTabs.setTabMaxWidth(fixed ? 120 : Double.MAX_VALUE);
        });
        this.floating.selectedProperty().subscribe((_, isFloating) -> {
            if (isFloating) {
                this.graphicTabs.getStyleClass().add(TabPane.STYLE_CLASS_FLOATING);
            } else {
                this.graphicTabs.getStyleClass().remove(TabPane.STYLE_CLASS_FLOATING);
            }
        });
    }

    private static SVGPath icon(final String content, final String color) {
        final var path = new SVGPath();
        path.setContent(content);
        path.setStyle("-fx-fill: " + color + ";");
        path.setScaleX(0.8);
        path.setScaleY(0.8);
        return path;
    }

    private void registerClosedHandler(final Tab tab) {
        tab.setOnClosed(_ -> this.tabOutput.setText("Closed tab: " + tab.getText()));
    }

    @FXML
    private void onAddTab() {
        this.tabCounter++;
        final var content = new TextArea("Content of document " + this.tabCounter);
        content.setWrapText(true);
        final var tab = new Tab("Document " + this.tabCounter, content);
        registerClosedHandler(tab);
        this.tabPane.getTabs().add(tab);
        this.tabPane.getSelectionModel().select(tab);
    }
}
