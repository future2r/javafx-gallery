package name.ulbricht.javafx.gallery.pages.dialogs;

import name.ulbricht.javafx.gallery.shell.Disposable;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Popup;
import javafx.stage.PopupWindow.AnchorLocation;

import java.util.Objects;

/// Controller of the Popup demo page: a flyout card with auto-hide options and a teaching tip that can be placed on
/// any side of its target.
public class PopupController implements Disposable {

    private static final double GAP = 6;

    @FXML
    private Button flyoutButton;
    @FXML
    private Label flyoutOutput;
    @FXML
    private CheckBox autoHide;
    @FXML
    private CheckBox hideOnEscape;
    @FXML
    private CheckBox consumeAutoHiding;

    @FXML
    private Button tipTarget;
    @FXML
    private Label tipOutput;
    @FXML
    private ComboBox<Side> placement;

    private Popup flyout;
    private VBox flyoutCard;
    private Popup tip;
    private VBox tipCard;

    /// Creates the controller; called by the FXML loader.
    public PopupController() {
    }

    @FXML
    private void initialize() {
        this.placement.getItems().setAll(Side.values());
        this.placement.setValue(Side.RIGHT);
    }

    // --- Example 1 ---------------------------------------------------------------------------------------------

    @FXML
    private void onShowFlyout() {
        if (this.flyout == null) {
            createFlyout();
        }
        if (this.flyout.isShowing()) {
            this.flyout.hide();
            return;
        }
        this.flyout.setAutoHide(this.autoHide.isSelected());
        this.flyout.setHideOnEscape(this.hideOnEscape.isSelected());
        this.flyout.setConsumeAutoHidingEvents(this.consumeAutoHiding.isSelected());
        ThemeManager.get().style(this.flyoutCard);

        this.flyoutOutput.setText(this.autoHide.isSelected()
                ? "Flyout open – click outside to close it."
                : "Flyout open – click the button again to close it.");
        final var bounds = this.flyoutButton.localToScreen(this.flyoutButton.getBoundsInLocal());
        this.flyout.show(this.flyoutButton, bounds.getMinX(), bounds.getMaxY() + GAP);
    }

    private void createFlyout() {
        final var title = new Label("All items will be removed. Do you want to continue?");
        title.setWrapText(true);
        final var confirm = new Button("Yes, empty my cart");
        confirm.setDefaultButton(true);
        confirm.setOnAction(_ -> {
            this.flyoutOutput.setText("Cart emptied.");
            this.flyout.hide();
        });
        this.flyoutCard = card(title, confirm);
        this.flyoutCard.setPrefWidth(260);

        this.flyout = new Popup();
        this.flyout.getContent().add(this.flyoutCard);
        this.flyout.setOnHidden(_ -> {
            if (!"Cart emptied.".equals(this.flyoutOutput.getText())) {
                this.flyoutOutput.setText("Flyout closed without confirming.");
            }
        });
    }

    // --- Example 2 ---------------------------------------------------------------------------------------------

    @FXML
    private void onShowTip() {
        if (this.tip == null) {
            createTip();
        }
        this.tip.hide();
        ThemeManager.get().style(this.tipCard);

        final var side = Objects.requireNonNullElse(this.placement.getValue(), Side.RIGHT);
        final var target = this.tipTarget.localToScreen(this.tipTarget.getBoundsInLocal());
        final double x;
        final double y;
        switch (side) {
            case TOP -> {
                this.tip.setAnchorLocation(AnchorLocation.CONTENT_BOTTOM_LEFT);
                x = target.getMinX();
                y = target.getMinY() - GAP;
            }
            case BOTTOM -> {
                this.tip.setAnchorLocation(AnchorLocation.CONTENT_TOP_LEFT);
                x = target.getMinX();
                y = target.getMaxY() + GAP;
            }
            case LEFT -> {
                this.tip.setAnchorLocation(AnchorLocation.CONTENT_TOP_RIGHT);
                x = target.getMinX() - GAP;
                y = target.getMinY();
            }
            default -> {
                this.tip.setAnchorLocation(AnchorLocation.CONTENT_TOP_LEFT);
                x = target.getMaxX() + GAP;
                y = target.getMinY();
            }
        }
        this.tip.show(this.tipTarget, x, y);
        this.tipOutput.setText("Placed at " + side + " with anchor location " + this.tip.getAnchorLocation() + ".");
    }

    private void createTip() {
        final var title = new Label("Did you know?");
        title.setStyle("-fx-font-weight: bold;");
        final var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        final var close = new Button("✕");
        close.setOnAction(_ -> this.tip.hide());
        final var header = new HBox(8, title, spacer, close);
        header.setAlignment(Pos.CENTER_LEFT);

        final var text = new Label("Teaching tips point at a specific element. "
                + "Choose another placement in the options to move this one.");
        text.setWrapText(true);
        final var gotIt = new Button("Got it");
        gotIt.setOnAction(_ -> {
            this.tipOutput.setText("Tip dismissed.");
            this.tip.hide();
        });
        this.tipCard = card(header, text, gotIt);
        this.tipCard.setPrefWidth(280);

        this.tip = new Popup();
        this.tip.setAutoHide(true);
        this.tip.setHideOnEscape(true);
        this.tip.getContent().add(this.tipCard);
    }

    /// Creates a card styled like the example cards; the "root" style class gives it the theme's base colors.
    private static VBox card(final Node... children) {
        final var card = new VBox(12, children);
        card.getStyleClass().addAll("root", "example-card");
        card.setStyle("-fx-padding: 16;");
        card.setEffect(new DropShadow(12, Color.rgb(0, 0, 0, 0.35)));
        return card;
    }

    @Override
    public void dispose() {
        if (this.flyout != null) {
            this.flyout.hide();
        }
        if (this.tip != null) {
            this.tip.hide();
        }
    }
}
