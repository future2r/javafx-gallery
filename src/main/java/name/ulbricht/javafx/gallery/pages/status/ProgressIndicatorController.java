package name.ulbricht.javafx.gallery.pages.status;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Slider;

import java.util.List;

/// Controller of the ProgressIndicator demo page: determinate, indeterminate and Task-driven progress.
public class ProgressIndicatorController implements Disposable {

    @FXML
    private ProgressIndicator determinate;
    @FXML
    private Label determinateOutput;
    @FXML
    private Slider progress;
    @FXML
    private Label sizeLabel;
    @FXML
    private Slider size;

    @FXML
    private ProgressIndicator small;
    @FXML
    private ProgressIndicator medium;
    @FXML
    private ProgressIndicator large;
    @FXML
    private CheckBox active;

    @FXML
    private ProgressIndicator taskIndicator;
    @FXML
    private Label taskMessage;
    @FXML
    private Button startButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Label taskOutput;

    private TaskExample taskExample;

    /// Creates the controller; called by the FXML loader.
    public ProgressIndicatorController() {
    }

    @FXML
    private void initialize() {
        this.determinate.progressProperty().bind(this.progress.valueProperty().divide(100));
        this.determinateOutput.textProperty().bind(Bindings.format("Progress: %.0f %%", this.progress.valueProperty()));
        this.determinate.prefWidthProperty().bind(this.size.valueProperty());
        this.determinate.prefHeightProperty().bind(this.size.valueProperty());
        this.sizeLabel.textProperty().bind(Bindings.format("Size: %.0f px", this.size.valueProperty()));

        final var indeterminateProgress = Bindings.when(this.active.selectedProperty())
                .then(ProgressIndicator.INDETERMINATE_PROGRESS).otherwise(0.0);
        for (final var indicator : List.of(this.small, this.medium, this.large)) {
            indicator.progressProperty().bind(indeterminateProgress);
        }

        this.taskExample = new TaskExample(this.taskIndicator, this.taskMessage, this.startButton, this.cancelButton,
                this.taskOutput);
    }

    @FXML
    private void onStart() {
        this.taskExample.start();
    }

    @FXML
    private void onCancel() {
        this.taskExample.cancel();
    }

    @Override
    public void dispose() {
        this.taskExample.cancel();
    }
}
