package name.ulbricht.javafx.gallery.pages.status;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;

/// Controller of the ProgressBar demo page: determinate, indeterminate and Task-driven progress.
public class ProgressBarController implements Disposable {

    @FXML
    private ProgressBar determinateBar;
    @FXML
    private Label determinateOutput;
    @FXML
    private Slider progress;

    @FXML
    private ProgressBar indeterminateBar;
    @FXML
    private CheckBox indeterminate;

    @FXML
    private ProgressBar taskBar;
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
    public ProgressBarController() {
    }

    @FXML
    private void initialize() {
        this.determinateBar.progressProperty().bind(this.progress.valueProperty().divide(100));
        this.determinateOutput.textProperty().bind(Bindings.format("Progress: %.0f %%", this.progress.valueProperty()));

        this.indeterminateBar.progressProperty().bind(Bindings.when(this.indeterminate.selectedProperty())
                .then(ProgressBar.INDETERMINATE_PROGRESS).otherwise(0.65));

        this.taskExample = new TaskExample(this.taskBar, this.taskMessage, this.startButton, this.cancelButton,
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
