package name.ulbricht.javafx.gallery.pages.dialogs;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Window;

import java.io.File;
import java.util.stream.Collectors;

/// Controller of the FileChooser & DirectoryChooser demo page: opening files, saving files and picking folders.
/// The last used directory is remembered as the initial directory of the next dialog.
public class FileChooserController {

    @FXML
    private CheckBox multiple;
    @FXML
    private CheckBox useFilters;
    @FXML
    private Label openOutput;
    @FXML
    private TextField initialFileName;
    @FXML
    private Label saveOutput;
    @FXML
    private Label directoryOutput;

    private File lastDirectory;

    /// Creates the controller; called by the FXML loader.
    public FileChooserController() {
    }

    @FXML
    private void initialize() {
        final var home = new File(System.getProperty("user.home"));
        this.lastDirectory = home.isDirectory() ? home : null;
    }

    @FXML
    private void onOpen(final ActionEvent event) {
        final var chooser = new FileChooser();
        chooser.setTitle(this.multiple.isSelected() ? "Open files" : "Open file");
        chooser.setInitialDirectory(validDirectory());
        if (this.useFilters.isSelected()) {
            chooser.getExtensionFilters().addAll(
                    new ExtensionFilter("All files", "*.*"),
                    new ExtensionFilter("Text files", "*.txt", "*.md", "*.csv"),
                    new ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                    new ExtensionFilter("Videos", "*.mp4", "*.m4v"));
        }

        if (this.multiple.isSelected()) {
            openMultiple(chooser, owner(event));
        } else {
            openSingle(chooser, owner(event));
        }
    }

    private void openMultiple(final FileChooser chooser, final Window owner) {
        final var files = chooser.showOpenMultipleDialog(owner);
        if (files == null || files.isEmpty()) {
            this.openOutput.setText("Cancelled.");
        } else {
            remember(files.getFirst());
            this.openOutput.setText(files.size() + " file(s): "
                    + files.stream().map(File::getName).collect(Collectors.joining(", ")));
        }
    }

    private void openSingle(final FileChooser chooser, final Window owner) {
        final var file = chooser.showOpenDialog(owner);
        if (file == null) {
            this.openOutput.setText("Cancelled.");
        } else {
            remember(file);
            this.openOutput.setText("Picked: " + file.getAbsolutePath() + " (" + file.length() + " bytes)");
        }
    }

    @FXML
    private void onSave(final ActionEvent event) {
        final var chooser = new FileChooser();
        chooser.setTitle("Save as");
        chooser.setInitialDirectory(validDirectory());
        chooser.setInitialFileName(this.initialFileName.getText());
        final var text = new ExtensionFilter("Plain text", "*.txt");
        chooser.getExtensionFilters().addAll(
                text,
                new ExtensionFilter("Markdown", "*.md"),
                new ExtensionFilter("Rich text", "*.rtf"));
        chooser.setSelectedExtensionFilter(text);

        final var file = chooser.showSaveDialog(owner(event));
        if (file == null) {
            this.saveOutput.setText("Cancelled.");
        } else {
            remember(file);
            final var selected = chooser.getSelectedExtensionFilter();
            this.saveOutput.setText("Would save to: " + file.getAbsolutePath()
                    + (selected == null ? "" : " as " + selected.getDescription()));
        }
    }

    @FXML
    private void onChooseDirectory(final ActionEvent event) {
        final var chooser = new DirectoryChooser();
        chooser.setTitle("Choose a folder");
        chooser.setInitialDirectory(validDirectory());

        final var directory = chooser.showDialog(owner(event));
        if (directory == null) {
            this.directoryOutput.setText("Cancelled.");
        } else {
            this.lastDirectory = directory;
            final var entries = directory.list();
            this.directoryOutput.setText("Picked: " + directory.getAbsolutePath()
                    + (entries == null ? "" : " (" + entries.length + " entries)"));
        }
    }

    private void remember(final File file) {
        final var parent = file.getParentFile();
        if (parent != null) {
            this.lastDirectory = parent;
        }
    }

    /// The initial directory must exist, otherwise the native dialog may fail to open.
    private File validDirectory() {
        return this.lastDirectory != null && this.lastDirectory.isDirectory() ? this.lastDirectory : null;
    }

    private static Window owner(final ActionEvent event) {
        return ((Node) event.getSource()).getScene().getWindow();
    }
}
