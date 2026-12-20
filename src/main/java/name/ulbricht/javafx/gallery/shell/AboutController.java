package name.ulbricht.javafx.gallery.shell;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.lang.module.ModuleDescriptor;
import java.util.Optional;

/// Controller of `About.fxml`, the About information shown on the Settings page and in the About dialog: fills in
/// the version of the application and of the runtime. Everything else is laid out in the FXML file.
public class AboutController {

    @FXML
    private Label version;
    @FXML
    private Label javaVersion;
    @FXML
    private Label javafxVersion;
    @FXML
    private Label operatingSystem;

    /// Creates the controller; called by the FXML loader.
    public AboutController() {
        // the labels are filled in initialize()
    }

    @FXML
    private void initialize() {
        this.version.setText(versionText(Optional.ofNullable(AboutController.class.getModule().getDescriptor())
                .flatMap(ModuleDescriptor::rawVersion)));
        this.javaVersion.setText(Runtime.version().toString());
        this.javafxVersion.setText(System.getProperty("javafx.runtime.version", "unknown"));
        this.operatingSystem.setText(operatingSystemText(System.getProperty("os.name"),
                System.getProperty("os.version"), System.getProperty("os.arch")));
    }

    /// Returns the version line of the application.
    ///
    /// @param rawVersion the version of the module, empty if it has none (e.g. when started from an IDE)
    /// @return "Version x.y.z", or "Development version" without a module version
    static String versionText(final Optional<String> rawVersion) {
        return rawVersion.filter(value -> !value.isBlank())
                .map(value -> "Version " + value)
                .orElse("Development version");
    }

    /// Returns the description of the operating system.
    ///
    /// @param name the name of the operating system
    /// @param version the version of the operating system
    /// @param arch the processor architecture
    /// @return "name version (arch)"
    static String operatingSystemText(final String name, final String version, final String arch) {
        return name + " " + version + " (" + arch + ")";
    }
}
