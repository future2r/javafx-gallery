package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;
import name.ulbricht.javafx.gallery.shell.Disposable;
import name.ulbricht.javafx.gallery.shell.Navigator;
import javafx.concurrent.Worker;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.web.WebView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Changes option controls on a few pages and checks that the examples react exactly once, with the state that
/// the page shows right after loading as starting point.
class PageInteractionTest {

    private static final Set<Worker.State> LOAD_ENDED = EnumSet.of(Worker.State.SUCCEEDED, Worker.State.FAILED,
            Worker.State.CANCELLED);

    private static Navigator navigator;

    private Navigator.LoadedView loaded;

    @BeforeAll
    static void createNavigator() throws Exception {
        navigator = FxThread.call(() -> new Navigator(_ -> { }));
    }

    @AfterEach
    void disposePage() throws Exception {
        FxThread.call(() -> {
            if (this.loaded != null && this.loaded.controller() instanceof Disposable disposable) {
                disposable.dispose();
            }
            return null;
        });
    }

    @Test
    void checkBoxOutputsReactOnce() throws Exception {
        FxThread.call(() -> {
            load("check-box");
            final var output = this.<Label>node("twoStateOutput");
            assertEquals("Click the CheckBox.", output.getText());
            final var changes = countChanges(output);
            this.<CheckBox>node("twoState").setSelected(true);
            assertEquals("You checked the box.", output.getText());
            assertEquals(1, changes.get());

            final var selectAllOutput = this.<Label>node("selectAllOutput");
            assertEquals("1 of 3 options selected", selectAllOutput.getText());
            final var selectAllChanges = countChanges(selectAllOutput);
            this.<CheckBox>node("option2").setSelected(true);
            assertEquals("2 of 3 options selected", selectAllOutput.getText());
            assertEquals(1, selectAllChanges.get());
            assertTrue(this.<CheckBox>node("selectAll").isIndeterminate());
            return null;
        });
    }

    @Test
    void textAreaOutputsReactOnce() throws Exception {
        FxThread.call(() -> {
            load("text-area");
            final var area = this.<TextArea>node("simpleArea");
            final var output = this.<Label>node("simpleOutput");
            final var text = area.getText();
            assertEquals(text.length() + " characters, " + (text.isEmpty() ? 0 : text.lines().count()) + " line(s)",
                    output.getText());
            final var changes = countChanges(output);
            area.setText("ab\ncd");
            assertEquals("5 characters, 2 line(s)", output.getText());
            assertEquals(1, changes.get());

            final var slider = this.<Slider>node("fontSize");
            final var title = this.<Label>node("fontSizeTitle");
            assertEquals("Font size: " + Math.round(slider.getValue()) + " px", title.getText());
            final var titleChanges = countChanges(title);
            slider.setValue(slider.getValue() == 21 ? 23 : 21);
            assertEquals("Font size: " + Math.round(slider.getValue()) + " px", title.getText());
            assertEquals(1, titleChanges.get());
            assertTrue(this.<TextArea>node("fontArea").getStyle().contains(Math.round(slider.getValue()) + "px"));
            return null;
        });
    }

    @Test
    void textFieldNumericOutputReactsOnce() throws Exception {
        FxThread.call(() -> {
            load("text-field");
            final var output = this.<Label>node("numericOutput");
            final var initial = output.getText();
            assertTrue(initial.contains("0"), initial);
            final var changes = countChanges(output);
            @SuppressWarnings("unchecked")
            final var formatter = (TextFormatter<Integer>) this.<TextField>node("numericField")
                    .getTextFormatter();
            formatter.setValue(4711);
            assertTrue(output.getText().contains("4711"), output.getText());
            assertEquals(1, changes.get());
            return null;
        });
    }

    @Test
    void datePickerFormatOutputReactsOnce() throws Exception {
        FxThread.call(() -> {
            load("date-picker");
            final var picker = this.<DatePicker>node("formatPicker");
            final var output = this.<Label>node("formatOutput");
            assertEquals("ISO value: " + picker.getValue(), output.getText());
            final var changes = countChanges(output);
            picker.setValue(LocalDate.of(2024, 2, 29));
            assertEquals("ISO value: 2024-02-29", output.getText());
            assertEquals(1, changes.get());
            return null;
        });
    }

    @Test
    void passwordFieldValidationReactsOnce() throws Exception {
        FxThread.call(() -> {
            load("password-field");
            final var confirmOutput = this.<Label>node("confirmOutput");
            assertEquals("Repeat the password.", confirmOutput.getText());
            this.<PasswordField>node("newPassword").setText("Secret-123");
            final var changes = countChanges(confirmOutput);
            this.<PasswordField>node("confirmPassword").setText("Secret-123");
            assertEquals("Passwords match.", confirmOutput.getText());
            assertEquals(1, changes.get());
            return null;
        });
    }

    @Test
    void splitPaneWatchesExactlyTheCurrentDividers() throws Exception {
        FxThread.call(() -> {
            load("split-pane");
            final var outer = this.<SplitPane>node("outerSplit");
            final var inner = this.<SplitPane>node("innerSplit");
            final var output = this.<Label>node("nestedOutput");
            assertEquals(outer.getDividers().size() + inner.getDividers().size(), subscriptionCount());

            fire("Add pane");
            assertEquals(outer.getDividers().size() + inner.getDividers().size(), subscriptionCount());
            final var changes = countChanges(output);
            outer.getDividers().getLast().setPosition(0.9);
            assertEquals(1, changes.get());

            fire("Remove pane");
            assertEquals(outer.getDividers().size() + inner.getDividers().size(), subscriptionCount());
            return null;
        });
    }

    @Test
    void webViewsShowTheSamplePage() throws Exception {
        for (final var id : new String[] {"browser", "scriptView"}) {
            final var ended = new CompletableFuture<Worker.State>();
            FxThread.call(() -> {
                if (this.loaded == null) {
                    load("web-view");
                }
                this.<WebView>node(id).getEngine().getLoadWorker().stateProperty().subscribe(state -> {
                    if (LOAD_ENDED.contains(state)) {
                        ended.complete(state);
                    }
                });
                return null;
            });
            assertEquals(Worker.State.SUCCEEDED, ended.get(30, TimeUnit.SECONDS), id);
            assertEquals("Hello from WebView", FxThread.call(() -> this.<WebView>node(id).getEngine()
                    .executeScript("document.getElementById('title').textContent")));
        }
    }

    private void load(final String id) {
        this.loaded = navigator.loadPage(GalleryCatalog.byId(id).orElseThrow());
        final var scroller = new ScrollPane(this.loaded.root());
        scroller.setFitToWidth(true);
        new Scene(scroller, 1100, 800);
        scroller.applyCss();
        scroller.layout();
    }

    @SuppressWarnings("unchecked")
    private <T extends Node> T node(final String id) {
        final var node = this.loaded.root().lookup("#" + id);
        assertTrue(node != null, "No node #" + id);
        return (T) node;
    }

    private void fire(final String buttonText) {
        final var button = this.loaded.root().lookupAll(".button").stream()
                .filter(n -> n instanceof Button b && b.getText().equals(buttonText))
                .map(Button.class::cast)
                .findFirst().orElseThrow();
        button.fire();
        this.loaded.root().layout();
    }

    private int subscriptionCount() throws ReflectiveOperationException {
        final var field = this.loaded.controller().getClass().getDeclaredField("dividerSubscriptions");
        field.setAccessible(true);
        return ((Map<?, ?>) field.get(this.loaded.controller())).size();
    }

    private static AtomicInteger countChanges(final Labeled labeled) {
        final var count = new AtomicInteger();
        labeled.textProperty().subscribe((_, _) -> count.incrementAndGet());
        return count;
    }
}
