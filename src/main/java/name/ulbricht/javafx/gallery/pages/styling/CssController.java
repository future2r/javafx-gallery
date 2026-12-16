package name.ulbricht.javafx.gallery.pages.styling;

import name.ulbricht.javafx.gallery.pages.PageSupport;
import name.ulbricht.javafx.gallery.shell.Disposable;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Subscription;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/// Demo page for CSS styling: inline styles, style classes from a `data:` URL stylesheet, a custom
/// [PseudoClass] and looked-up colors.
public class CssController implements Disposable {

    private static final Map<String, String> INLINE_PRESETS = new LinkedHashMap<>();

    static {
        INLINE_PRESETS.put("Pill with gradient", """
                -fx-background-color: linear-gradient(to bottom, #61a2b1, #2a5058);
                -fx-background-radius: 20;
                -fx-text-fill: white;
                -fx-padding: 10 24;""");
        INLINE_PRESETS.put("Outlined", """
                -fx-background-color: transparent;
                -fx-border-color: #e5734b;
                -fx-border-width: 2;
                -fx-border-radius: 6;
                -fx-text-fill: #e5734b;""");
        INLINE_PRESETS.put("Large and bold", """
                -fx-font-size: 20px;
                -fx-font-weight: bold;""");
        INLINE_PRESETS.put("Rotated with shadow", """
                -fx-rotate: -6;
                -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.45), 12, 0, 3, 3);""");
        INLINE_PRESETS.put("No inline style", "");
    }

    private static final String CLASS_STYLESHEET = """
            .demo-highlight {
                -fx-background-color: #ffd54f;
                -fx-text-fill: #202020;
                -fx-padding: 10 18;
            }
            .demo-rounded {
                -fx-background-radius: 18;
                -fx-border-radius: 18;
            }
            .demo-outlined {
                -fx-border-color: #3d8fd1;
                -fx-border-width: 3;
                -fx-padding: 10 18;
            }
            .demo-large {
                -fx-font-size: 22px;
                -fx-font-weight: bold;
            }
            """;

    private static final String PSEUDO_STYLESHEET = """
            .validated-field:invalid {
                -fx-border-color: #d9534f;
                -fx-border-width: 2;
                -fx-border-radius: 3;
            }
            .validated-field:valid {
                -fx-border-color: #56b16a;
                -fx-border-width: 2;
                -fx-border-radius: 3;
            }
            """;

    private static final PseudoClass VALID = PseudoClass.getPseudoClass("valid");
    private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}");

    /// The values of `-fx-base` and `-fx-accent` in Modena and in `dark.css`.
    private static final Color LIGHT_BASE = Color.web("#ececec");
    private static final Color LIGHT_ACCENT = Color.web("#0096c9");
    private static final Color DARK_BASE = Color.web("#3a3b3f");
    private static final Color DARK_ACCENT = Color.web("#3f8fdc");

    @FXML
    private Button inlineTarget;
    @FXML
    private Label inlineOutput;
    @FXML
    private ComboBox<String> inlinePreset;
    @FXML
    private TextArea inlineStyle;

    @FXML
    private VBox classContainer;
    @FXML
    private Label classTarget;
    @FXML
    private Label classOutput;
    @FXML
    private TextArea stylesheetText;
    @FXML
    private CheckBox classHighlight;
    @FXML
    private CheckBox classRounded;
    @FXML
    private CheckBox classOutlined;
    @FXML
    private CheckBox classLarge;

    @FXML
    private VBox pseudoContainer;
    @FXML
    private TextField emailField;
    @FXML
    private Label pseudoOutput;
    @FXML
    private CheckBox validationEnabled;

    @FXML
    private VBox lookedUpContainer;
    @FXML
    private Label lookedUpOutput;
    @FXML
    private ColorPicker baseColor;
    @FXML
    private ColorPicker accentColor;

    private String baseStyle = "";
    private String accentStyle = "";
    private Subscription themeSubscription;

    /// Creates the controller; called by the FXML loader.
    public CssController() {
    }

    @FXML
    private void initialize() {
        initInlineStyles();
        initStyleClasses();
        initPseudoClass();
        initLookedUpColors();
    }

    /// Encodes a stylesheet as a `data:` URL that can be added to `getStylesheets()`.
    private static String dataUrl(final String css) {
        return "data:text/css;base64," + Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
    }

    // --- Example 1 -----------------------------------------------------------------------------------------

    private void initInlineStyles() {
        this.inlinePreset.getItems().setAll(INLINE_PRESETS.keySet());
        this.inlinePreset.valueProperty().subscribe((_, preset) -> {
            if (preset != null) {
                this.inlineStyle.setText(INLINE_PRESETS.get(preset));
                onApplyInlineStyle();
            }
        });
        this.inlinePreset.getSelectionModel().selectFirst();
    }

    @FXML
    private void onApplyInlineStyle() {
        final var style = Objects.requireNonNullElse(this.inlineStyle.getText(), "").strip();
        this.inlineTarget.setStyle(style);
        this.inlineOutput.setText(style.isEmpty()
                ? "button.setStyle(\"\")"
                : "button.setStyle(\"" + style.replaceAll("\\s*\\n\\s*", " ") + "\")");
    }

    // --- Example 2 -----------------------------------------------------------------------------------------

    private void initStyleClasses() {
        this.stylesheetText.setText(CLASS_STYLESHEET);
        onApplyStylesheet();
        for (final var box : new CheckBox[]{this.classHighlight, this.classRounded, this.classOutlined,
                                            this.classLarge}) {
            box.selectedProperty().subscribe((_, selected) -> {
                if (selected) {
                    this.classTarget.getStyleClass().add(box.getText());
                } else {
                    this.classTarget.getStyleClass().remove(box.getText());
                }
                showStyleClasses();
            });
            if (box.isSelected()) {
                this.classTarget.getStyleClass().add(box.getText());
            }
        }
        showStyleClasses();
    }

    private void showStyleClasses() {
        this.classOutput.setText("getStyleClass() = " + this.classTarget.getStyleClass());
    }

    @FXML
    private void onApplyStylesheet() {
        final var css = Objects.requireNonNullElse(this.stylesheetText.getText(), "");
        this.classContainer.getStylesheets().setAll(dataUrl(css));
    }

    // --- Example 3 -----------------------------------------------------------------------------------------

    private void initPseudoClass() {
        this.pseudoContainer.getStylesheets().add(dataUrl(PSEUDO_STYLESHEET));
        this.emailField.textProperty().subscribe((_, _) -> validateEmail());
        this.validationEnabled.selectedProperty().subscribe((_, _) -> validateEmail());
        validateEmail();
    }

    private void validateEmail() {
        final var text = Objects.requireNonNullElse(this.emailField.getText(), "").strip();
        final var active = this.validationEnabled.isSelected() && !text.isEmpty();
        final var valid = EMAIL.matcher(text).matches();
        this.emailField.pseudoClassStateChanged(VALID, active && valid);
        this.emailField.pseudoClassStateChanged(INVALID, active && !valid);
        if (!active) {
            this.pseudoOutput.setText("No pseudo class active.");
        } else {
            this.pseudoOutput.setText("Pseudo class :" + (valid ? "valid" : "invalid") + " is active.");
        }
    }

    // --- Example 4 -----------------------------------------------------------------------------------------

    private void initLookedUpColors() {
        this.themeSubscription = ThemeManager.get().darkProperty().subscribe(this::showThemeColors);
        this.baseColor.setOnAction(_ -> {
            // dark.css fixes the color of check marks, so it must follow the base color here
            this.baseStyle = "-fx-base: " + PageSupport.toWeb(this.baseColor.getValue())
                    + "; -fx-mark-color: ladder(-fx-base, #ececec 49%, #333333 50%); ";
            applyLookedUpColors();
        });
        this.accentColor.setOnAction(_ -> {
            final var accent = PageSupport.toWeb(this.accentColor.getValue());
            this.accentStyle = "-fx-accent: " + accent + "; -fx-focus-color: " + accent + ";";
            applyLookedUpColors();
        });
        this.lookedUpOutput.setText("Pick a color to override the looked-up colors of the container.");
    }

    /// Shows the colors of the theme in the pickers whose color is not overridden.
    private void showThemeColors(final boolean dark) {
        if (this.baseStyle.isEmpty()) {
            this.baseColor.setValue(dark ? DARK_BASE : LIGHT_BASE);
        }
        if (this.accentStyle.isEmpty()) {
            this.accentColor.setValue(dark ? DARK_ACCENT : LIGHT_ACCENT);
        }
    }

    private void applyLookedUpColors() {
        final var style = (this.baseStyle + this.accentStyle).strip();
        this.lookedUpContainer.setStyle(style);
        this.lookedUpOutput.setText("container.setStyle(\"" + style + "\")");
    }

    @FXML
    private void onResetLookedUp() {
        this.baseStyle = "";
        this.accentStyle = "";
        showThemeColors(ThemeManager.get().isDark());
        this.lookedUpContainer.setStyle("");
        this.lookedUpOutput.setText("container.setStyle(\"\") – the theme's colors apply again.");
    }

    @Override
    public void dispose() {
        this.themeSubscription.unsubscribe();
    }
}
