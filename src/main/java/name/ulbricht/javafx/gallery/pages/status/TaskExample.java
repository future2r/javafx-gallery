package name.ulbricht.javafx.gallery.pages.status;

import javafx.concurrent.Task;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

/// The Task-driven example of the progress pages: runs a [FakeWorkTask] and binds the controls of the page to it.
final class TaskExample {

    private final ProgressIndicator indicator;
    private final Label message;
    private final Button startButton;
    private final Button cancelButton;
    private final Label output;

    private Task<Void> task;

    TaskExample(final ProgressIndicator indicator, final Label message, final Button startButton,
                final Button cancelButton, final Label output) {
        this.indicator = indicator;
        this.message = message;
        this.startButton = startButton;
        this.cancelButton = cancelButton;
        this.output = output;
    }

    /// Starts a new task; one that is still running is cancelled.
    void start() {
        cancel();
        this.task = new FakeWorkTask();
        this.indicator.progressProperty().bind(this.task.progressProperty());
        this.message.textProperty().bind(this.task.messageProperty());
        this.startButton.disableProperty().bind(this.task.runningProperty());
        this.cancelButton.disableProperty().bind(this.task.runningProperty().not());
        this.task.setOnSucceeded(_ -> this.output.setText("Task succeeded."));
        this.task.setOnCancelled(_ -> this.output.setText("Task cancelled."));
        this.task.setOnFailed(_ -> this.output.setText("Task failed: " + this.task.getException()));
        this.output.setText("Task running …");

        final var thread = new Thread(this.task, "progress-demo");
        thread.setDaemon(true);
        thread.start();
    }

    void cancel() {
        if (this.task != null) {
            this.task.cancel();
        }
    }
}
