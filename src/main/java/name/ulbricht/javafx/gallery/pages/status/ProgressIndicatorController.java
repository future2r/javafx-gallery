package name.ulbricht.javafx.gallery.pages.status;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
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

    private Task<Void> task;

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
    }

    @FXML
    private void onStart() {
        cancelTask();
        this.task = new FakeWorkTask();
        this.taskIndicator.progressProperty().bind(this.task.progressProperty());
        this.taskMessage.textProperty().bind(this.task.messageProperty());
        this.startButton.disableProperty().bind(this.task.runningProperty());
        this.cancelButton.disableProperty().bind(this.task.runningProperty().not());
        this.task.setOnSucceeded(_ -> this.taskOutput.setText("Task succeeded."));
        this.task.setOnCancelled(_ -> this.taskOutput.setText("Task cancelled."));
        this.task.setOnFailed(_ -> this.taskOutput.setText("Task failed: " + this.task.getException()));
        this.taskOutput.setText("Task running …");

        final var thread = new Thread(this.task, "progress-indicator-demo");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onCancel() {
        cancelTask();
    }

    private void cancelTask() {
        if (this.task != null && this.task.isRunning()) {
            this.task.cancel();
        }
    }

    @Override
    public void dispose() {
        cancelTask();
    }
}
