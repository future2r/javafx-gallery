package name.ulbricht.javafx.gallery.shell;

import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

/// The modal "About JavaFX Gallery" dialog (F1). Its layout is `AboutDialog.fxml`, which includes the same
/// `About.fxml` as the Settings page.
public final class AboutDialog {

    /// The title of the dialog window.
    public static final String TITLE = "About JavaFX Gallery";

    private AboutDialog() {
    }

    /// Creates the dialog, styled with the current theme and carrying the application icon; the caller shows it.
    ///
    /// @param owner the owner window, or `null` for none
    /// @return the dialog
    public static Dialog<ButtonType> create(final Window owner) {
        final var dialog = new Dialog<ButtonType>();
        dialog.setTitle(TITLE);
        dialog.setDialogPane(loadPane());
        dialog.initOwner(owner);
        ThemeManager.get().style(dialog);
        AppIcons.apply(dialog);
        return dialog;
    }

    private static DialogPane loadPane() {
        final var location = Objects.requireNonNull(AboutDialog.class.getResource("AboutDialog.fxml"));
        try {
            return FXMLLoader.load(location);
        } catch (final IOException e) {
            throw new UncheckedIOException("Could not load " + location, e);
        }
    }
}
