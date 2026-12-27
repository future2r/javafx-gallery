package name.ulbricht.javafx.gallery.pages.shapes;

import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.ConditionalFeature;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.DrawMode;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.Sphere;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.List;

/// Demo page for 3D graphics: [javafx.scene.shape.Shape3D] nodes with [PhongMaterial]s, lights and a
/// [PerspectiveCamera] inside a [SubScene].
public class Graphics3DController implements Disposable {

    private static final double WIDTH = 560;
    private static final double HEIGHT = 360;
    private static final boolean DEPTH_BUFFER = true;

    @FXML
    private StackPane shapesHolder;
    @FXML
    private Label shapesOutput;
    @FXML
    private Slider rotateX;
    @FXML
    private Slider rotateY;
    @FXML
    private Slider cameraDistance;
    @FXML
    private ComboBox<DrawMode> drawMode;
    @FXML
    private ComboBox<CullFace> cullFace;
    @FXML
    private CheckBox pointLightOn;
    @FXML
    private CheckBox ambientLightOn;
    @FXML
    private CheckBox autoRotate;

    @FXML
    private StackPane materialsHolder;
    @FXML
    private Slider specularPower;
    @FXML
    private ColorPicker lightColor;
    @FXML
    private Slider lightX;
    @FXML
    private Slider sphereRotation;

    private Timeline autoRotation;
    private double dragAnchorX;
    private double dragAnchorY;
    private double dragAngleX;
    private double dragAngleY;

    /// Creates the controller; called by the FXML loader.
    public Graphics3DController() {
    }

    @FXML
    private void initialize() {
        initShapesScene();
        initMaterialsScene();
    }

    // --- Example 1 -----------------------------------------------------------------------------------------

    private void initShapesScene() {
        final var camera = createCamera();
        camera.translateZProperty().bind(this.cameraDistance.valueProperty().negate());

        final var subScene = new SubScene(new Group(createShapes(), createPointLight(), createAmbientLight()),
                WIDTH, HEIGHT, DEPTH_BUFFER, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.web("#1e2430"));
        subScene.setCamera(camera);
        rotateByDragging(subScene);
        this.shapesHolder.getChildren().add(subScene);

        initAutoRotation();

        this.shapesOutput.setText(Platform.isSupported(ConditionalFeature.SCENE3D)
                ? "3D is supported by this graphics pipeline."
                : "This graphics pipeline does not support 3D – the scene may not render correctly.");
    }

    /// Creates the four shapes in a group that turns with the rotation sliders.
    private Group createShapes() {
        final var box = new Box(110, 110, 110);
        box.setMaterial(material("#3d8fd1"));
        box.setTranslateX(-240);

        final var sphere = new Sphere(65);
        sphere.setMaterial(material("#e5734b"));
        sphere.setTranslateX(-80);

        final var cylinder = new Cylinder(50, 140);
        cylinder.setMaterial(material("#56b16a"));
        cylinder.setTranslateX(80);

        final var pyramid = new MeshView(pyramidMesh(130, 65));
        pyramid.setMaterial(material("#b06ad1"));
        pyramid.setTranslateX(240);

        this.drawMode.getItems().setAll(DrawMode.values());
        this.drawMode.setValue(DrawMode.FILL);
        this.cullFace.getItems().setAll(CullFace.values());
        this.cullFace.setValue(CullFace.BACK);
        for (final var shape : List.of(box, sphere, cylinder, pyramid)) {
            shape.drawModeProperty().bind(this.drawMode.valueProperty());
            shape.cullFaceProperty().bind(this.cullFace.valueProperty());
        }

        final var rotationX = new Rotate(0, Rotate.X_AXIS);
        rotationX.angleProperty().bind(this.rotateX.valueProperty());
        final var rotationY = new Rotate(0, Rotate.Y_AXIS);
        rotationY.angleProperty().bind(this.rotateY.valueProperty());
        final var shapes = new Group(box, sphere, cylinder, pyramid);
        shapes.getTransforms().addAll(rotationX, rotationY);
        return shapes;
    }

    private PointLight createPointLight() {
        final var pointLight = new PointLight(Color.WHITE);
        pointLight.setTranslateX(-400);
        pointLight.setTranslateY(-400);
        pointLight.setTranslateZ(-700);
        pointLight.lightOnProperty().bind(this.pointLightOn.selectedProperty());
        return pointLight;
    }

    private AmbientLight createAmbientLight() {
        final var ambientLight = new AmbientLight(Color.gray(0.35));
        ambientLight.lightOnProperty().bind(this.ambientLightOn.selectedProperty());
        return ambientLight;
    }

    private void rotateByDragging(final SubScene subScene) {
        subScene.setOnMousePressed(e -> {
            this.dragAnchorX = e.getSceneX();
            this.dragAnchorY = e.getSceneY();
            this.dragAngleX = this.rotateX.getValue();
            this.dragAngleY = this.rotateY.getValue();
        });
        subScene.setOnMouseDragged(e -> {
            this.rotateY.setValue(normalizeAngle(this.dragAngleY - (e.getSceneX() - this.dragAnchorX) * 0.5));
            this.rotateX.setValue(normalizeAngle(this.dragAngleX + (e.getSceneY() - this.dragAnchorY) * 0.5));
        });
    }

    private void initAutoRotation() {
        this.autoRotation = new Timeline(new KeyFrame(Duration.millis(16),
                _ -> this.rotateY.setValue(normalizeAngle(this.rotateY.getValue() + 0.5))));
        this.autoRotation.setCycleCount(Animation.INDEFINITE);
        this.autoRotate.selectedProperty().subscribe((_, on) -> {
            if (on) {
                this.autoRotation.play();
            } else {
                this.autoRotation.stop();
            }
        });
    }

    /// A square pyramid; faces are counter-clockwise when seen from outside, so back face culling works.
    private static TriangleMesh pyramidMesh(final float height, final float halfBase) {
        final var top = -height / 2;
        final var bottom = height / 2;
        final var mesh = new TriangleMesh();
        mesh.getPoints().addAll(
                0, top, 0,                    // 0 apex
                -halfBase, bottom, -halfBase, // 1 front left
                halfBase, bottom, -halfBase,  // 2 front right
                halfBase, bottom, halfBase,   // 3 back right
                -halfBase, bottom, halfBase); // 4 back left
        mesh.getTexCoords().addAll(0, 0);
        mesh.getFaces().addAll(
                0, 0, 1, 0, 2, 0,  // front
                0, 0, 2, 0, 3, 0,  // right
                0, 0, 3, 0, 4, 0,  // back
                0, 0, 4, 0, 1, 0,  // left
                1, 0, 3, 0, 2, 0,  // bottom
                1, 0, 4, 0, 3, 0); // bottom
        return mesh;
    }

    private static PhongMaterial material(final String color) {
        final var material = new PhongMaterial(Color.web(color));
        material.setSpecularColor(Color.gray(0.6));
        material.setSpecularPower(24);
        return material;
    }

    /// Returns the same direction as an angle from -180 up to 180 degrees, the range of the sliders.
    private static double normalizeAngle(final double angle) {
        return ((angle + 180) % 360 + 360) % 360 - 180;
    }

    // --- Example 2 -----------------------------------------------------------------------------------------

    private void initMaterialsScene() {
        final var diffuseOnly = new PhongMaterial(Color.web("#3d8fd1"));
        diffuseOnly.setSpecularColor(Color.BLACK);

        final var specular = new PhongMaterial(Color.web("#e5734b"));
        specular.setSpecularColor(Color.WHITE);
        specular.specularPowerProperty().bind(this.specularPower.valueProperty());

        final var textured = new PhongMaterial(Color.WHITE);
        textured.setDiffuseMap(checkerboard(256, 8));
        textured.setSpecularColor(Color.gray(0.4));

        final var spheres = new Group(
                sphere(diffuseOnly, -190),
                sphere(specular, 0),
                sphere(textured, 190));

        final var light = new PointLight();
        light.colorProperty().bind(this.lightColor.valueProperty());
        this.lightColor.setValue(Color.WHITE);
        light.translateXProperty().bind(this.lightX.valueProperty());
        light.setTranslateY(-250);
        light.setTranslateZ(-600);
        final var ambient = new AmbientLight(Color.gray(0.2));

        final var camera = createCamera();
        camera.setTranslateZ(-900);

        final var subScene = new SubScene(new Group(spheres, light, ambient), WIDTH, 280, DEPTH_BUFFER,
                SceneAntialiasing.BALANCED);
        subScene.setFill(Color.web("#1e2430"));
        subScene.setCamera(camera);
        this.materialsHolder.getChildren().add(subScene);
    }

    private Sphere sphere(final PhongMaterial material, final double x) {
        final var sphere = new Sphere(80, 64);
        sphere.setMaterial(material);
        sphere.setTranslateX(x);
        final var rotate = new Rotate(0, Rotate.Y_AXIS);
        rotate.angleProperty().bind(this.sphereRotation.valueProperty());
        sphere.getTransforms().add(rotate);
        return sphere;
    }

    private static WritableImage checkerboard(final int size, final int cells) {
        final var image = new WritableImage(size, size);
        final var writer = image.getPixelWriter();
        final var cell = size / cells;
        final var light = Color.web("#f2f2f2");
        final var dark = Color.web("#2f6db3");
        for (var y = 0; y < size; y++) {
            for (var x = 0; x < size; x++) {
                writer.setColor(x, y, ((x / cell) + (y / cell)) % 2 == 0 ? light : dark);
            }
        }
        return image;
    }

    private static PerspectiveCamera createCamera() {
        final var fixedEyeAtCameraZero = true;
        final var camera = new PerspectiveCamera(fixedEyeAtCameraZero);
        camera.setNearClip(1);
        camera.setFarClip(10_000);
        camera.setFieldOfView(35);
        return camera;
    }

    @Override
    public void dispose() {
        this.autoRotation.stop();
    }
}
