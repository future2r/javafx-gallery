package name.ulbricht.javafx.gallery.shell;

import name.ulbricht.javafx.gallery.theme.Theme;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;

import java.util.Locale;

/// Settings page: theme selection and information about the runtime.
public class SettingsController {

    @FXML
    private ToggleGroup themeGroup;
    @FXML
    private RadioButton lightTheme;
    @FXML
    private RadioButton darkTheme;
    @FXML
    private RadioButton systemTheme;
    @FXML
    private Label systemSchemeLabel;
    @FXML
    private Label javaVersion;
    @FXML
    private Label javafxVersion;
    @FXML
    private Label operatingSystem;

    /// Creates the controller; called by the FXML loader.
    public SettingsController() {
        // the controls are set up in initialize()
    }

    @FXML
    private void initialize() {
        final var themes = ThemeManager.get();
        this.lightTheme.setUserData(Theme.LIGHT);
        this.darkTheme.setUserData(Theme.DARK);
        this.systemTheme.setUserData(Theme.SYSTEM);
        this.lightTheme.setText(Theme.LIGHT.getDisplayName());
        this.darkTheme.setText(Theme.DARK.getDisplayName());
        this.systemTheme.setText(Theme.SYSTEM.getDisplayName());

        final var selected = switch (themes.getTheme()) {
            case LIGHT -> this.lightTheme;
            case DARK -> this.darkTheme;
            case SYSTEM -> this.systemTheme;
        };
        selected.setSelected(true);
        this.themeGroup.selectedToggleProperty().subscribe((_, newToggle) -> {
            if (newToggle != null) {
                themes.setTheme((Theme) newToggle.getUserData());
            }
        });

        this.systemSchemeLabel.textProperty().bind(Platform.getPreferences().colorSchemeProperty()
                .map(scheme -> "The operating system currently uses the " + scheme.name().toLowerCase(Locale.ROOT)
                        + " color scheme."));

        this.javaVersion.setText(System.getProperty("java.vendor") + " " + Runtime.version());
        this.javafxVersion.setText(System.getProperty("javafx.runtime.version", "unknown"));
        this.operatingSystem.setText(System.getProperty("os.name") + " " + System.getProperty("os.version")
                + " (" + System.getProperty("os.arch") + ")");
    }
}
