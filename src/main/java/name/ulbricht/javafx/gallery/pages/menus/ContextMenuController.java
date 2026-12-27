package name.ulbricht.javafx.gallery.pages.menus;

import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.Clipboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.util.List;
import java.util.Locale;

/// Controller of the ContextMenu demo page: a custom context menu for a TextArea, a context menu on a plain node and
/// a programmatically shown context menu.
public class ContextMenuController {

    /// A color of the target with its name in the menu and its looked-up color in the stylesheet.
    private record FillColor(String name, String cssColor) {
    }

    private static final List<FillColor> COLORS = List.of(
            new FillColor("Blue", "-gallery-demo-fill"),
            new FillColor("Orange", "-gallery-demo-fill-2"),
            new FillColor("Green", "-gallery-demo-fill-3"),
            new FillColor("Purple", "-gallery-demo-fill-4"));

    @FXML
    private TextArea textArea;
    @FXML
    private ContextMenu textContextMenu;
    @FXML
    private MenuItem cutItem;
    @FXML
    private MenuItem copyItem;
    @FXML
    private Menu caseMenu;
    @FXML
    private Label textOutput;
    @FXML
    private CheckBox useCustomMenu;

    @FXML
    private Label target;
    @FXML
    private Label targetOutput;
    @FXML
    private CheckBox leftClickToo;

    @FXML
    private Button showButton;
    @FXML
    private Label eventOutput;
    @FXML
    private ComboBox<Side> sideChoice;
    @FXML
    private CheckBox autoHide;

    private final ToggleGroup colorGroup = new ToggleGroup();
    private final CheckMenuItem roundedItem = new CheckMenuItem("Rounded corners");
    private final CheckMenuItem largeTextItem = new CheckMenuItem("Large text");
    private FillColor fillColor = COLORS.getFirst();
    private ContextMenu programmaticMenu;

    /// Creates the controller; called by the FXML loader.
    public ContextMenuController() {
    }

    @FXML
    private void initialize() {
        initTextMenu();
        initTargetMenu();
        initProgrammaticMenu();
    }

    // --- Example 1 ---------------------------------------------------------------------------------------------

    private void initTextMenu() {
        this.cutItem.disableProperty().bind(this.textArea.selectedTextProperty().isEmpty());
        this.copyItem.disableProperty().bind(this.textArea.selectedTextProperty().isEmpty());
        this.caseMenu.disableProperty().bind(this.textArea.selectedTextProperty().isEmpty());
        this.useCustomMenu.selectedProperty().subscribe((_, newValue) -> {
            this.textArea.setContextMenu(newValue ? this.textContextMenu : null);
            this.textOutput.setText(newValue ? "Custom context menu active." : "Built-in context menu active.");
        });
    }

    @FXML
    private void onCut() {
        this.textArea.cut();
        this.textOutput.setText("Cut to clipboard.");
    }

    @FXML
    private void onCopy() {
        this.textArea.copy();
        this.textOutput.setText("Copied to clipboard.");
    }

    @FXML
    private void onPaste() {
        if (Clipboard.getSystemClipboard().hasString()) {
            this.textArea.paste();
            this.textOutput.setText("Pasted from clipboard.");
        } else {
            this.textOutput.setText("The clipboard contains no text.");
        }
    }

    @FXML
    private void onUpperCase() {
        this.textArea.replaceSelection(this.textArea.getSelectedText().toUpperCase(Locale.ROOT));
        this.textOutput.setText("Converted to upper case.");
    }

    @FXML
    private void onLowerCase() {
        this.textArea.replaceSelection(this.textArea.getSelectedText().toLowerCase(Locale.ROOT));
        this.textOutput.setText("Converted to lower case.");
    }

    @FXML
    private void onSelectAll() {
        this.textArea.selectAll();
        this.textOutput.setText("Selected all text.");
    }

    // --- Example 2 ---------------------------------------------------------------------------------------------

    private void initTargetMenu() {
        this.target.setContextMenu(createTargetMenu());
        this.target.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (this.leftClickToo.isSelected() && event.getButton() == MouseButton.PRIMARY) {
                this.target.getContextMenu().show(this.target, event.getScreenX(), event.getScreenY());
            }
        });
        updateTarget();
    }

    private ContextMenu createTargetMenu() {
        final var colorMenu = new Menu("Color");
        for (final var color : COLORS) {
            final var item = new RadioMenuItem(color.name());
            item.setToggleGroup(this.colorGroup);
            item.setSelected(color.equals(this.fillColor));
            item.setOnAction(_ -> {
                this.fillColor = color;
                updateTarget();
                this.targetOutput.setText("Color: " + color.name());
            });
            colorMenu.getItems().add(item);
        }
        this.roundedItem.setOnAction(_ -> {
            updateTarget();
            this.targetOutput.setText("Rounded corners: " + (this.roundedItem.isSelected() ? "on" : "off"));
        });
        this.largeTextItem.setOnAction(_ -> {
            updateTarget();
            this.targetOutput.setText("Large text: " + (this.largeTextItem.isSelected() ? "on" : "off"));
        });
        final var reset = new MenuItem("Reset");
        reset.setOnAction(_ -> {
            this.fillColor = COLORS.getFirst();
            this.colorGroup.selectToggle(this.colorGroup.getToggles().getFirst());
            this.roundedItem.setSelected(false);
            this.largeTextItem.setSelected(false);
            updateTarget();
            this.targetOutput.setText("Reset to defaults.");
        });
        return new ContextMenu(colorMenu, this.roundedItem, this.largeTextItem, new SeparatorMenuItem(), reset);
    }

    private void updateTarget() {
        this.target.setStyle("-fx-background-color: %s; -fx-background-radius: %d; -fx-font-size: %s;".formatted(
                this.fillColor.cssColor(), this.roundedItem.isSelected() ? 40 : 4,
                this.largeTextItem.isSelected() ? "1.6em" : "1em"));
    }

    // --- Example 3 ---------------------------------------------------------------------------------------------

    private void initProgrammaticMenu() {
        this.sideChoice.getItems().setAll(Side.values());
        this.sideChoice.setValue(Side.BOTTOM);
    }

    @FXML
    private void onShowMenu() {
        if (this.programmaticMenu == null) {
            this.programmaticMenu = createProgrammaticMenu();
        }
        if (this.programmaticMenu.isShowing()) {
            this.programmaticMenu.hide();
        }
        this.programmaticMenu.setAutoHide(this.autoHide.isSelected());
        this.programmaticMenu.show(this.showButton, this.sideChoice.getValue(), 0, 0);
    }

    private ContextMenu createProgrammaticMenu() {
        final var menu = new ContextMenu();
        for (final var text : List.of("Share", "Rename", "Duplicate", "Delete")) {
            final var item = new MenuItem(text);
            item.setOnAction(_ -> log(text + " chosen"));
            menu.getItems().add(item);
        }
        menu.setOnShowing(this::logEvent);
        menu.setOnShown(this::logEvent);
        menu.setOnHiding(this::logEvent);
        menu.setOnHidden(this::logEvent);
        return menu;
    }

    private void logEvent(final Event event) {
        log(event.getEventType().getName());
    }

    /// Appends an entry to the output; the first one after the menu was hidden starts anew.
    private void log(final String entry) {
        final var previous = this.eventOutput.getText();
        this.eventOutput.setText(previous.startsWith("Events:") && !previous.contains("WINDOW_HIDDEN")
                ? previous + " → " + entry
                : "Events: " + entry);
    }
}
