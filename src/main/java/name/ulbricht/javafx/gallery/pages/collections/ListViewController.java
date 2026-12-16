package name.ulbricht.javafx.gallery.pages.collections;

import name.ulbricht.javafx.gallery.pages.data.Person;
import name.ulbricht.javafx.gallery.pages.data.SampleData;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.util.List;

/// Controller of the ListView demo page: selection modes, custom cells, editing and horizontal orientation.
public class ListViewController {

    private static final Color[] AVATAR_COLORS = {
            Color.web("#3d8fd1"), Color.web("#e5734b"), Color.web("#56b16a"), Color.web("#b06ad1"),
            Color.web("#d1a33d"), Color.web("#3dbbd1")};

    private static final List<String> COLOR_NAMES = List.of(
            "Crimson", "Coral", "Gold", "YellowGreen", "SeaGreen", "Teal", "DodgerBlue", "RoyalBlue",
            "SlateBlue", "Orchid", "HotPink", "Sienna", "SlateGray");

    @FXML
    private ListView<String> basicList;
    @FXML
    private Label basicOutput;
    @FXML
    private ComboBox<SelectionMode> selectionMode;
    @FXML
    private CheckBox disableBasic;

    @FXML
    private ListView<Person> personList;
    @FXML
    private Label personOutput;
    @FXML
    private CheckBox fixedCellSize;

    @FXML
    private ListView<String> editableList;
    @FXML
    private Button removeButton;
    @FXML
    private Label editOutput;
    @FXML
    private CheckBox editableCheck;

    @FXML
    private ListView<String> colorList;
    @FXML
    private Label colorOutput;
    @FXML
    private ComboBox<Orientation> orientation;

    private int newItemCounter;

    /// Creates the controller; called by the FXML loader.
    public ListViewController() {
    }

    @FXML
    private void initialize() {
        initBasicList();
        initPersonList();
        initEditableList();
        initColorList();
    }

    private void initBasicList() {
        this.basicList.getItems().setAll(SampleData.FRUITS);
        this.selectionMode.getItems().setAll(SelectionMode.values());
        this.selectionMode.setValue(SelectionMode.SINGLE);
        this.selectionMode.valueProperty().subscribe((_, newMode) -> {
            if (newMode != null) {
                this.basicList.getSelectionModel().setSelectionMode(newMode);
            }
        });
        this.basicList.disableProperty().bind(this.disableBasic.selectedProperty());
        this.basicList.getSelectionModel().getSelectedItems().addListener((ListChangeListener<String>) _ -> {
            final var selected = List.copyOf(this.basicList.getSelectionModel().getSelectedItems());
            this.basicOutput.setText(selected.isEmpty()
                    ? "Nothing selected."
                    : "Selected: " + String.join(", ", selected));
        });
    }

    private void initPersonList() {
        this.personList.getItems().setAll(Person.createSamples(25));
        this.personList.setCellFactory(_ -> new PersonCell());
        this.personList.getSelectionModel().selectedItemProperty().subscribe((_, person) ->
                this.personOutput.setText(person == null ? "Select a person."
                        : "Selected: " + person.getFullName() + " (" + person.getDepartment() + ")"));
        this.fixedCellSize.selectedProperty().subscribe((_, fixed) ->
                this.personList.setFixedCellSize(fixed ? 52 : -1));
    }

    private void initEditableList() {
        this.editableList.getItems().setAll("Buy milk", "Call grandma", "Write report", "Book flights", "Water plants");
        this.editableList.setCellFactory(TextFieldListCell.forListView());
        this.editableList.editableProperty().bind(this.editableCheck.selectedProperty());
        this.removeButton.disableProperty().bind(this.editableList.getSelectionModel().selectedItemProperty().isNull());
        // addEventHandler keeps the default commit handler, which writes the new value into the items list
        this.editableList.addEventHandler(ListView.<String>editCommitEvent(), event ->
                this.editOutput.setText("Item " + (event.getIndex() + 1) + " changed to \"" + event.getNewValue()
                        + "\""));
        this.editableList.addEventHandler(ListView.<String>editCancelEvent(), event ->
                this.editOutput.setText("Edit of item " + (event.getIndex() + 1) + " cancelled."));
    }

    private void initColorList() {
        this.colorList.getItems().setAll(COLOR_NAMES);
        this.colorList.setOrientation(Orientation.HORIZONTAL);
        this.colorList.setCellFactory(_ -> new ColorCell());
        this.orientation.getItems().setAll(Orientation.values());
        this.orientation.setValue(Orientation.HORIZONTAL);
        this.orientation.valueProperty().subscribe((_, value) -> {
            if (value == null) {
                return;
            }
            this.colorList.setOrientation(value);
            if (value == Orientation.HORIZONTAL) {
                this.colorList.setPrefSize(480, 110);
            } else {
                this.colorList.setPrefSize(220, 260);
            }
        });
        this.colorList.getSelectionModel().selectedItemProperty().subscribe((_, color) ->
                this.colorOutput.setText(color == null ? "Select a color." : "Selected color: " + color));
    }

    @FXML
    private void onAddItem() {
        this.newItemCounter++;
        final var item = "New item " + this.newItemCounter;
        this.editableList.getItems().add(item);
        final var index = this.editableList.getItems().size() - 1;
        this.editableList.getSelectionModel().clearAndSelect(index);
        this.editableList.scrollTo(index);
        this.editOutput.setText("Added \"" + item + "\"");
        if (this.editableList.isEditable()) {
            // start editing after the new cell has been laid out
            Platform.runLater(() -> {
                this.editableList.requestFocus();
                this.editableList.edit(index);
            });
        }
    }

    @FXML
    private void onRemoveItem() {
        final var index = this.editableList.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            final var removed = this.editableList.getItems().remove(index);
            this.editOutput.setText("Removed \"" + removed + "\"");
        }
    }

    /// Renders a person with an avatar circle, the name and the e-mail address.
    private static final class PersonCell extends ListCell<Person> {

        private final Circle avatar = new Circle(18);
        private final Label initials = new Label();
        private final Label name = new Label();
        private final Label email = new Label();
        private final HBox graphic;

        PersonCell() {
            this.initials.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
            this.name.setStyle("-fx-font-weight: bold;");
            this.email.setOpacity(0.7);
            final var text = new VBox(2, this.name, this.email);
            text.setAlignment(Pos.CENTER_LEFT);
            this.graphic = new HBox(10, new StackPane(this.avatar, this.initials), text);
            this.graphic.setAlignment(Pos.CENTER_LEFT);
            this.graphic.setPadding(new Insets(2, 0, 2, 0));
        }

        @Override
        protected void updateItem(final Person person, final boolean empty) {
            super.updateItem(person, empty);
            setText(null);
            if (empty || person == null) {
                setGraphic(null);
            } else {
                this.avatar.setFill(
                        AVATAR_COLORS[Math.floorMod(person.getFullName().hashCode(), AVATAR_COLORS.length)]);
                this.initials.setText(person.getInitials());
                this.name.setText(person.getFullName());
                this.email.setText(person.getEmail());
                setGraphic(this.graphic);
            }
        }
    }

    /// Renders a color name with a color swatch above the text.
    private static final class ColorCell extends ListCell<String> {

        private final Rectangle swatch = new Rectangle(56, 40);

        ColorCell() {
            this.swatch.setArcWidth(8);
            this.swatch.setArcHeight(8);
            setContentDisplay(ContentDisplay.TOP);
            setAlignment(Pos.CENTER);
        }

        @Override
        protected void updateItem(final String color, final boolean empty) {
            super.updateItem(color, empty);
            if (empty || color == null) {
                setText(null);
                setGraphic(null);
            } else {
                this.swatch.setFill(Color.web(color));
                setText(color);
                setGraphic(this.swatch);
            }
        }
    }
}
