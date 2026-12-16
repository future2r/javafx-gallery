package name.ulbricht.javafx.gallery.pages.text;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.TextAlignment;

/// Demo page for [Label]: wrapping, graphics, mnemonics and text overrun.
public class LabelController {

    @FXML
    private Label wrapLabel;
    @FXML
    private CheckBox wrapText;
    @FXML
    private ComboBox<TextAlignment> textAlignment;
    @FXML
    private Label graphicLabel;
    @FXML
    private ComboBox<ContentDisplay> contentDisplay;
    @FXML
    private Label gapTitle;
    @FXML
    private Slider graphicTextGap;
    @FXML
    private Label nameLabel;
    @FXML
    private TextField nameField;
    @FXML
    private Label emailLabel;
    @FXML
    private TextField emailField;
    @FXML
    private Label overrunLabel;
    @FXML
    private Label overrunOutput;
    @FXML
    private Slider overrunWidth;
    @FXML
    private ComboBox<OverrunStyle> textOverrun;
    @FXML
    private TextField ellipsisString;

    /// Creates the controller; called by the FXML loader.
    public LabelController() {
    }

    @FXML
    private void initialize() {
        this.wrapLabel.wrapTextProperty().bind(this.wrapText.selectedProperty());
        this.textAlignment.getItems().setAll(TextAlignment.values());
        this.textAlignment.setValue(TextAlignment.LEFT);
        this.wrapLabel.textAlignmentProperty().bind(this.textAlignment.valueProperty());

        final var gear = new SVGPath();
        gear.setContent("M9.4 1l.4 2a5 5 0 0 1 1.4.8l1.9-.7 1.4 2.4-1.5 1.3a5 5 0 0 1 0 1.6l1.5 1.3-1.4 2.4-1.9-.7"
                + "a5 5 0 0 1-1.4.8l-.4 2H6.6l-.4-2a5 5 0 0 1-1.4-.8l-1.9.7L1.5 9.7 3 8.4a5 5 0 0 1 0-1.6L1.5 5.5"
                + "l1.4-2.4 1.9.7a5 5 0 0 1 1.4-.8l.4-2zM8 5.5a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5z");
        gear.setStyle("-fx-fill: -fx-accent;");
        gear.setScaleX(1.4);
        gear.setScaleY(1.4);
        this.graphicLabel.setGraphic(gear);
        this.contentDisplay.getItems().setAll(ContentDisplay.values());
        this.contentDisplay.setValue(ContentDisplay.LEFT);
        this.graphicLabel.contentDisplayProperty().bind(this.contentDisplay.valueProperty());
        this.graphicLabel.graphicTextGapProperty().bind(this.graphicTextGap.valueProperty());
        this.gapTitle.textProperty().bind(this.graphicTextGap.valueProperty().asString("Graphic text gap: %.0f"));

        this.nameLabel.setLabelFor(this.nameField);
        this.emailLabel.setLabelFor(this.emailField);

        this.overrunLabel.setMinWidth(0);
        this.overrunLabel.prefWidthProperty().bind(this.overrunWidth.valueProperty());
        this.overrunLabel.maxWidthProperty().bind(this.overrunWidth.valueProperty());
        this.textOverrun.getItems().setAll(OverrunStyle.values());
        this.textOverrun.setValue(OverrunStyle.ELLIPSIS);
        this.overrunLabel.textOverrunProperty().bind(this.textOverrun.valueProperty());
        this.overrunLabel.ellipsisStringProperty().bind(this.ellipsisString.textProperty());
        this.overrunOutput.textProperty().bind(this.overrunWidth.valueProperty().asString("Label width: %.0f px"));
    }
}
