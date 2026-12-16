package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.catalog.Category;
import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;
import name.ulbricht.javafx.gallery.shell.Destination;
import name.ulbricht.javafx.gallery.shell.Navigator;
import name.ulbricht.javafx.gallery.theme.Theme;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks the main window: search field, navigation tree, back button and history.
class ShellTest {

    private Navigator navigator;
    private TextField searchField;
    private TreeView<Destination> navTree;
    private Button backButton;
    private Label pageTitle;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void loadShell() throws Exception {
        FxThread.call(() -> {
            this.navigator = new Navigator(_ -> { });
            final var root = this.navigator.loadFxml(GalleryApp.class.getResource("shell/Shell.fxml")).root();
            new Scene(root, 1100, 700);
            root.applyCss();
            root.layout();
            this.searchField = (TextField) root.lookup("#searchField");
            this.navTree = (TreeView<Destination>) root.lookup("#navTree");
            this.backButton = (Button) root.lookup("#backButton");
            this.pageTitle = (Label) root.lookup("#pageTitle");
            this.navigator.navigate(new Destination.Home());
            return null;
        });
    }

    @AfterEach
    void disposePage() throws Exception {
        FxThread.call(() -> {
            this.navigator.disposeCurrent();
            return null;
        });
    }

    @Test
    void enterOpensTheFirstPageOfTheFilteredTree() throws Exception {
        FxThread.call(() -> {
            this.searchField.setText("chart");
            press(KeyCode.ENTER);
            assertEquals(demo("line-chart"), this.navigator.getCurrent());
            assertEquals(demo("line-chart"), this.navTree.getSelectionModel().getSelectedItem().getValue());
            assertEquals("LineChart", this.pageTitle.getText());
            return null;
        });
    }

    @Test
    void enterWithoutTextOrMatchStaysOnThePage() throws Exception {
        FxThread.call(() -> {
            for (final var text : new String[] {"", "  ", "no such control"}) {
                this.searchField.setText(text);
                press(KeyCode.ENTER);
                assertEquals(new Destination.Home(), this.navigator.getCurrent(), "\"" + text + "\"");
            }
            return null;
        });
    }

    @Test
    void escapeClearsTheSearchAndShowsTheWholeTree() throws Exception {
        FxThread.call(() -> {
            this.searchField.setText("slider");
            assertEquals(1, this.navTree.getRoot().getChildren().size());
            press(KeyCode.ESCAPE);
            assertEquals("", this.searchField.getText());
            assertEquals(1 + Category.values().length, this.navTree.getRoot().getChildren().size());
            assertEquals(new Destination.Home(), this.navTree.getSelectionModel().getSelectedItem().getValue());
            return null;
        });
    }

    @Test
    void searchKeysDoNotReachTheButtonsOfThePage() throws Exception {
        FxThread.call(() -> {
            this.navigator.navigate(demo("button"));
            final var root = this.navTree.getScene().getRoot();
            root.applyCss();
            root.layout();
            final var outputs = texts(root);
            this.searchField.setText("button");
            press(KeyCode.ENTER);
            press(KeyCode.ESCAPE);
            assertEquals(outputs, texts(root));
            return null;
        });
    }

    @Test
    void selectingATreeItemNavigates() throws Exception {
        FxThread.call(() -> {
            this.navTree.getSelectionModel().select(this.navTree.getRoot().getChildren().get(1));
            assertEquals(new Destination.CategoryOverview(Category.BASIC_INPUT), this.navigator.getCurrent());

            this.navigator.navigate(new Destination.Settings());
            assertNull(this.navTree.getSelectionModel().getSelectedItem());
            return null;
        });
    }

    @Test
    void collapsingACategoryKeepsItsPageOpen() throws Exception {
        FxThread.call(() -> {
            this.navigator.navigate(demo("button"));
            final var category = this.navTree.getSelectionModel().getSelectedItem().getParent();
            category.setExpanded(false);
            assertEquals(demo("button"), this.navigator.getCurrent());

            this.navTree.getSelectionModel().select(category);
            assertEquals(category.getValue(), this.navigator.getCurrent());
            return null;
        });
    }

    @Test
    void iconOfTheSelectedTreeItemIsVisible() throws Exception {
        FxThread.call(() -> {
            final var stage = new Stage();
            stage.setScene(this.navTree.getScene());
            ThemeManager.get().manage(stage.getScene());
            stage.show();
            this.navTree.requestFocus();
            this.navTree.applyCss();
            final var cell = (Region) this.navTree.lookup(".tree-cell:selected");
            final var icon = (Region) cell.lookup(".icon");
            assertTrue(this.navTree.isFocused());
            assertNotEquals(cell.getBackground().getFills().getFirst().getFill(),
                    icon.getBackground().getFills().getFirst().getFill());
            stage.hide();
            return null;
        });
    }

    @Test
    void pageListedTwiceKeepsTheSelectedTreeItem() throws Exception {
        FxThread.call(() -> {
            final var category = this.navTree.getRoot().getChildren().stream()
                    .filter(item -> item.getValue().equals(new Destination.CategoryOverview(Category.NAVIGATION)))
                    .findFirst().orElseThrow();
            category.setExpanded(true);
            final var tabPane = category.getChildren().stream()
                    .filter(item -> item.getValue().equals(demo("tab-pane")))
                    .findFirst().orElseThrow();
            this.navTree.getSelectionModel().select(tabPane);
            assertEquals(demo("tab-pane"), this.navigator.getCurrent());
            assertEquals(tabPane, this.navTree.getSelectionModel().getSelectedItem());
            return null;
        });
    }

    @Test
    void backButtonFollowsTheHistory() throws Exception {
        FxThread.call(() -> {
            this.navigator.navigate(new Destination.Home());
            assertTrue(this.backButton.isDisabled(), "The same destination must not be added to the history");

            this.navigator.navigate(demo("button"));
            this.navigator.navigate(demo("label"));
            assertFalse(this.backButton.isDisabled());
            this.backButton.fire();
            assertEquals(demo("button"), this.navigator.getCurrent());
            this.backButton.fire();
            assertEquals(new Destination.Home(), this.navigator.getCurrent());
            assertTrue(this.backButton.isDisabled());
            this.navigator.goBack();
            assertEquals(new Destination.Home(), this.navigator.getCurrent());
            return null;
        });
    }

    @Test
    void leavingAPageStopsItsAnimations() throws Exception {
        final var chart = FxThread.call(() -> {
            this.navigator.navigate(demo("line-chart"));
            final var root = this.navTree.getScene().getRoot();
            root.applyCss();
            return (XYChart<?, ?>) root.lookup("#liveChart");
        });
        final var atStart = lastX(chart);
        Thread.sleep(600);
        final var running = lastX(chart);
        assertNotEquals(atStart, running, "The live chart does not run");

        FxThread.call(() -> {
            this.navigator.navigate(new Destination.Home());
            return null;
        });
        final var atLeave = lastX(chart);
        Thread.sleep(600);
        assertEquals(atLeave, lastX(chart));
    }

    @Test
    void settingsPageShowsAndSelectsTheTheme() throws Exception {
        final var locale = Locale.getDefault();
        Locale.setDefault(Locale.of("tr", "TR"));
        try {
            FxThread.call(() -> {
                ThemeManager.get().setTheme(Theme.DARK);
                this.navigator.navigate(new Destination.Settings());
                final var root = this.navTree.getScene().getRoot();
                root.applyCss();
                assertTrue(((RadioButton) root.lookup("#darkTheme")).isSelected());
                ((RadioButton) root.lookup("#lightTheme")).fire();
                assertEquals(Theme.LIGHT, ThemeManager.get().getTheme());
                assertEquals("The operating system currently uses the light color scheme.",
                        ((Label) root.lookup("#systemSchemeLabel")).getText());
                return null;
            });
        } finally {
            Locale.setDefault(locale);
            FxThread.call(() -> {
                ThemeManager.get().setTheme(Theme.SYSTEM);
                return null;
            });
        }
    }

    private static Object lastX(final XYChart<?, ?> chart) throws Exception {
        return FxThread.call(() -> chart.getData().getFirst().getData().getLast().getXValue());
    }

    private static List<String> texts(final Parent root) {
        return root.lookupAll(".example-output").stream().map(Label.class::cast).map(Label::getText).toList();
    }

    private void press(final KeyCode code) {
        this.searchField.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    private static Destination demo(final String id) {
        return new Destination.Demo(GalleryCatalog.byId(id).orElseThrow());
    }
}
