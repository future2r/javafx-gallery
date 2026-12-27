package name.ulbricht.javafx.gallery;

import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ToolBar;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks the pages for menus, tool bars and dialogs.
class MenuAndDialogPagesTest extends PageTest {

    @Test
    void dialogGrowsWithItsHelpText() throws Exception {
        onPage("dialog", () -> {
            final var stage = showInWindow();
            this.<ComboBox<Modality>>node("modality").setValue(Modality.NONE);
            fire("Show dialog");
            final var dialog = Window.getWindows().stream()
                    .filter(window -> window != stage)
                    .findFirst().orElseThrow();
            final var height = dialog.getHeight();
            final var help = dialog.getScene().getRoot().lookupAll(".button").stream()
                    .map(Button.class::cast)
                    .filter(button -> button.getText().equals("Help"))
                    .findFirst().orElseThrow();
            help.fire();
            assertTrue(dialog.isShowing());
            assertTrue(dialog.getHeight() > height);
            dialog.hide();
            stage.hide();
        });
    }

    @Test
    void contextMenuShowsTheChosenItemBetweenItsEvents() throws Exception {
        onPage("context-menu", () -> {
            final var stage = showInWindow();
            fire("Show menu");
            final var menu = (ContextMenu) Window.getWindows().stream()
                    .filter(ContextMenu.class::isInstance)
                    .findFirst().orElseThrow();
            menu.getItems().getFirst().fire();
            menu.hide();
            stage.hide();
            assertEquals("Events: WINDOW_SHOWING → WINDOW_SHOWN → Share chosen → WINDOW_HIDING → WINDOW_HIDDEN",
                    this.<Label>node("eventOutput").getText());
        });
    }

    @Test
    void toolBarTurnsItsSeparators() throws Exception {
        onPage("tool-bar", () -> {
            final var toolBar = this.<ToolBar>node("orientedToolBar");
            final var separator = toolBar.getItems().stream()
                    .filter(Separator.class::isInstance)
                    .map(Separator.class::cast)
                    .findFirst().orElseThrow();
            for (final var orientation : List.of(Orientation.VERTICAL, Orientation.HORIZONTAL)) {
                this.<ComboBox<Orientation>>node("orientationChoice").setValue(orientation);
                layout();
                assertEquals(orientation, toolBar.getOrientation());
                assertNotEquals(orientation, separator.getOrientation());
            }
        });
    }

    /// Shows the page in a window (on the headless platform), which its menus and dialogs need.
    private Stage showInWindow() {
        final var stage = new Stage();
        stage.setScene(scene());
        stage.show();
        return stage;
    }
}
