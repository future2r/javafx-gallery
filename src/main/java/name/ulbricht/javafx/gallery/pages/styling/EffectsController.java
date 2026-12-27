package name.ulbricht.javafx.gallery.pages.styling;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.effect.Bloom;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.effect.Glow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.effect.Light;
import javafx.scene.effect.Lighting;
import javafx.scene.effect.MotionBlur;
import javafx.scene.effect.Reflection;
import javafx.scene.effect.SepiaTone;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/// Demo page for the effects of `javafx.scene.effect`: every effect with its parameters and effect chains.
public class EffectsController {

    private static final List<String> EFFECTS = List.of("None", "DropShadow", "InnerShadow", "GaussianBlur", "Glow",
            "Bloom", "Reflection", "ColorAdjust", "SepiaTone", "MotionBlur", "Lighting");

    @FXML
    private StackPane effectStage;
    @FXML
    private Label effectOutput;
    @FXML
    private ComboBox<String> effectChoice;
    @FXML
    private VBox effectParameters;

    @FXML
    private StackPane chainStage;
    @FXML
    private Label chainOutput;
    @FXML
    private CheckBox chainBlur;
    @FXML
    private CheckBox chainSepia;
    @FXML
    private CheckBox chainReflection;
    @FXML
    private CheckBox chainShadow;

    private Node effectTarget;
    private Node chainTarget;

    /// Creates the controller; called by the FXML loader.
    public EffectsController() {
    }

    @FXML
    private void initialize() {
        this.effectTarget = createCard();
        placeOnStage(this.effectStage, this.effectTarget);
        this.effectChoice.getItems().setAll(EFFECTS);
        this.effectChoice.valueProperty().subscribe((_, newEffect) -> selectEffect(newEffect));
        this.effectChoice.setValue("DropShadow");

        this.chainTarget = createCard();
        placeOnStage(this.chainStage, this.chainTarget);
        for (final var box : List.of(this.chainBlur, this.chainSepia, this.chainReflection, this.chainShadow)) {
            box.selectedProperty().subscribe((_, _) -> updateChain());
        }
        updateChain();
    }

    /// The sample content the effects are applied to.
    private static Node createCard() {
        final var background = new Rectangle(240, 140);
        background.setArcWidth(28);
        background.setArcHeight(28);
        background.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#5fb0f0")), new Stop(1, Color.web("#1f5fa8"))));

        final var text = new Text("JavaFX");
        text.setFont(Font.font("System", FontWeight.BOLD, 44));
        text.setFill(Color.WHITE);

        final var badge = new Circle(16, Color.web("#ffd54f"));
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        StackPane.setMargin(badge, new Insets(14));

        final var card = new StackPane(background, text, badge);
        card.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);
        return card;
    }

    private static void placeOnStage(final StackPane stage, final Node card) {
        StackPane.setAlignment(card, Pos.TOP_CENTER);
        StackPane.setMargin(card, new Insets(40, 0, 0, 0));
        stage.getChildren().add(card);
    }

    // --- Example 1 -----------------------------------------------------------------------------------------

    private void selectEffect(final String name) {
        this.effectParameters.getChildren().clear();
        // each method also adds the controls for the parameters of its effect
        final var effect = name == null ? null : switch (name) {
            case "DropShadow" -> createDropShadow();
            case "InnerShadow" -> createInnerShadow();
            case "GaussianBlur" -> createGaussianBlur();
            case "Glow" -> createGlow();
            case "Bloom" -> createBloom();
            case "Reflection" -> createReflection();
            case "ColorAdjust" -> createColorAdjust();
            case "SepiaTone" -> createSepiaTone();
            case "MotionBlur" -> createMotionBlur();
            case "Lighting" -> createLighting();
            default -> null;
        };
        this.effectTarget.setEffect(effect);
        this.effectOutput.setText(effect == null
                ? "node.setEffect(null)"
                : "node.setEffect(new " + effect.getClass().getSimpleName() + "(…))");
    }

    private Effect createDropShadow() {
        final var shadow = new DropShadow(20, 8, 8, Color.color(0, 0, 0, 0.5));
        addSlider("Radius", shadow.radiusProperty(), 0, 60);
        addSlider("Offset X", shadow.offsetXProperty(), -30, 30);
        addSlider("Offset Y", shadow.offsetYProperty(), -30, 30);
        addSlider("Spread", shadow.spreadProperty(), 0, 1);
        addColorPicker("Color", shadow.colorProperty());
        return shadow;
    }

    private Effect createInnerShadow() {
        final var shadow = new InnerShadow(20, 6, 6, Color.color(0, 0, 0, 0.7));
        addSlider("Radius", shadow.radiusProperty(), 0, 60);
        addSlider("Choke", shadow.chokeProperty(), 0, 1);
        addSlider("Offset X", shadow.offsetXProperty(), -30, 30);
        addSlider("Offset Y", shadow.offsetYProperty(), -30, 30);
        addColorPicker("Color", shadow.colorProperty());
        return shadow;
    }

    private Effect createGaussianBlur() {
        final var blur = new GaussianBlur(10);
        addSlider("Radius", blur.radiusProperty(), 0, 63);
        return blur;
    }

    private Effect createGlow() {
        final var glow = new Glow(0.8);
        addSlider("Level", glow.levelProperty(), 0, 1);
        return glow;
    }

    private Effect createBloom() {
        final var bloom = new Bloom(0.3);
        addSlider("Threshold", bloom.thresholdProperty(), 0, 1);
        return bloom;
    }

    private Effect createReflection() {
        final var reflection = new Reflection(4, 0.6, 0.5, 0);
        addSlider("Top offset", reflection.topOffsetProperty(), -20, 60);
        addSlider("Fraction", reflection.fractionProperty(), 0, 1);
        addSlider("Top opacity", reflection.topOpacityProperty(), 0, 1);
        addSlider("Bottom opacity", reflection.bottomOpacityProperty(), 0, 1);
        return reflection;
    }

    private Effect createColorAdjust() {
        final var adjust = new ColorAdjust(0.4, 0, 0, 0);
        addSlider("Hue", adjust.hueProperty(), -1, 1);
        addSlider("Saturation", adjust.saturationProperty(), -1, 1);
        addSlider("Brightness", adjust.brightnessProperty(), -1, 1);
        addSlider("Contrast", adjust.contrastProperty(), -1, 1);
        return adjust;
    }

    private Effect createSepiaTone() {
        final var sepia = new SepiaTone(0.8);
        addSlider("Level", sepia.levelProperty(), 0, 1);
        return sepia;
    }

    private Effect createMotionBlur() {
        final var blur = new MotionBlur(0, 20);
        addSlider("Angle", blur.angleProperty(), -180, 180);
        addSlider("Radius", blur.radiusProperty(), 0, 63);
        return blur;
    }

    private Effect createLighting() {
        final var light = new Light.Distant(45, 45, Color.WHITE);
        final var lighting = new Lighting(light);
        lighting.setSurfaceScale(5);
        addSlider("Azimuth", light.azimuthProperty(), 0, 360);
        addSlider("Elevation", light.elevationProperty(), 0, 90);
        addSlider("Surface scale", lighting.surfaceScaleProperty(), 0, 10);
        addSlider("Diffuse constant", lighting.diffuseConstantProperty(), 0, 2);
        addSlider("Specular constant", lighting.specularConstantProperty(), 0, 2);
        addSlider("Specular exponent", lighting.specularExponentProperty(), 0, 40);
        return lighting;
    }

    /// Adds a slider for a property of the current effect.
    private void addSlider(final String name, final DoubleProperty property, final double min, final double max) {
        final var slider = new Slider(min, max, property.get());
        slider.valueProperty().bindBidirectional(property);
        final var label = new Label();
        label.getStyleClass().add("options-title");
        label.textProperty().bind(Bindings.format(Locale.ROOT, "%s: %.2f", name, slider.valueProperty()));
        this.effectParameters.getChildren().addAll(label, slider);
    }

    /// Adds a color picker for a property of the current effect.
    private void addColorPicker(final String name, final ObjectProperty<Color> property) {
        final var picker = new ColorPicker(property.get());
        picker.setMaxWidth(Double.MAX_VALUE);
        picker.valueProperty().bindBidirectional(property);
        final var label = new Label(name);
        label.getStyleClass().add("options-title");
        this.effectParameters.getChildren().addAll(label, picker);
    }

    // --- Example 2 -----------------------------------------------------------------------------------------

    private void updateChain() {
        Effect effect = null;
        final var names = new ArrayList<String>();
        if (this.chainBlur.isSelected()) {
            effect = new GaussianBlur(4);
            names.add("GaussianBlur");
        }
        if (this.chainSepia.isSelected()) {
            final var sepia = new SepiaTone(0.8);
            sepia.setInput(effect);
            effect = sepia;
            names.add("SepiaTone");
        }
        if (this.chainReflection.isSelected()) {
            final var reflection = new Reflection(4, 0.6, 0.5, 0);
            reflection.setInput(effect);
            effect = reflection;
            names.add("Reflection");
        }
        if (this.chainShadow.isSelected()) {
            final var shadow = new DropShadow(18, 6, 6, Color.color(0, 0, 0, 0.5));
            shadow.setInput(effect);
            effect = shadow;
            names.add("DropShadow");
        }
        this.chainTarget.setEffect(effect);
        this.chainOutput.setText(names.isEmpty() ? "No effect." : String.join(" → ", names));
    }
}
