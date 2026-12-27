package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.theme.Theme;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.event.ActionEvent;
import javafx.scene.control.ColorPicker;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Checks the CSS page, whose looked-up colors depend on the theme.
class CssPageTest extends PageTest {

    @AfterEach
    void resetTheme() throws Exception {
        FxThread.run(() -> ThemeManager.get().setTheme(Theme.SYSTEM));
    }

    @Test
    void onlyTheSelectedLookedUpColorIsOverridden() throws Exception {
        FxThread.run(() -> {
            ThemeManager.get().setTheme(Theme.DARK);
            load("css");
            final var accent = this.<ColorPicker>node("accentColor");
            accent.setValue(Color.RED);
            accent.fireEvent(new ActionEvent());
            assertEquals("-fx-accent: #ff0000; -fx-focus-color: #ff0000;",
                    node("lookedUpContainer").getStyle());
        });
    }

    @Test
    void checkMarkIsVisibleOnALightBaseColorInTheDarkTheme() throws Exception {
        FxThread.run(() -> {
            ThemeManager.get().setTheme(Theme.DARK);
            load("css");
            final var base = this.<ColorPicker>node("baseColor");
            base.setValue(Color.WHITE);
            base.fireEvent(new ActionEvent());
            layout();
            final var mark = (Region) node("lookedUpContainer").lookup(".check-box:selected .mark");
            assertEquals(Color.web("#333333"), mark.getBackground().getFills().getLast().getFill());
        });
    }

    @Test
    void colorPickersFollowTheThemeUnlessOverridden() throws Exception {
        FxThread.run(() -> {
            ThemeManager.get().setTheme(Theme.LIGHT);
            load("css");
            final var base = this.<ColorPicker>node("baseColor");
            final var accent = this.<ColorPicker>node("accentColor");
            accent.setValue(Color.RED);
            accent.fireEvent(new ActionEvent());
            ThemeManager.get().setTheme(Theme.DARK);
            assertEquals(Color.web("#3a3b3f"), base.getValue());
            assertEquals(Color.RED, accent.getValue());
        });
    }
}
