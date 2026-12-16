package name.ulbricht.javafx.gallery.pages.status;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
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

    private Task<Void> task;

    /// Creates the controller; called by the FXML loader.
    public ProgressBarController() {
    }

    @FXML
    private void initialize() {
        this.determinateBar.progressProperty().bind(this.progress.valueProperty().divide(100));
        this.determinateOutput.textProperty().bind(Bindings.format("Progress: %.0f %%", this.progress.valueProperty()));

        this.indeterminateBar.progressProperty().bind(Bindings.when(this.indeterminate.selectedProperty())
                .then(ProgressBar.INDETERMINATE_PROGRESS).otherwise(0.65));
    }

    @FXML
    private void onStart() {
        cancelTask();
        this.task = new FakeWorkTask();
        this.taskBar.progressProperty().bind(this.task.progressProperty());
        this.taskMessage.textProperty().bind(this.task.messageProperty());
        this.startButton.disableProperty().bind(this.task.runningProperty());
        this.cancelButton.disableProperty().bind(this.task.runningProperty().not());
        this.task.setOnSucceeded(_ -> this.taskOutput.setText("Task succeeded."));
        this.task.setOnCancelled(_ -> this.taskOutput.setText("Task cancelled."));
        this.task.setOnFailed(_ -> this.taskOutput.setText("Task failed: " + this.task.getException()));
        this.taskOutput.setText("Task running …");

        final var thread = new Thread(this.task, "progress-bar-demo");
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
