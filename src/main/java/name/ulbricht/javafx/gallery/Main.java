package name.ulbricht.javafx.gallery;

import javafx.application.Application;

/// Entry point. It does not extend [Application], so the application can also be started from the class path
/// (e.g. from an IDE run configuration without module support).
public final class Main {

    private Main() {
    }

    /// Launches the JavaFX application.
    ///
    /// @param args the command line arguments, passed on to JavaFX
    public static void main(final String[] args) {
        Application.launch(GalleryApp.class, args);
    }
}
