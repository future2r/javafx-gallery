package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;
import name.ulbricht.javafx.gallery.pages.data.Person;
import name.ulbricht.javafx.gallery.shell.Disposable;
import name.ulbricht.javafx.gallery.shell.Navigator;
import name.ulbricht.javafx.gallery.theme.Theme;
import name.ulbricht.javafx.gallery.theme.ThemeManager;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckBoxTreeItem;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.ComboBoxTreeTableCell;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.chrono.Chronology;
import java.time.chrono.IsoChronology;
import java.time.chrono.ThaiBuddhistChronology;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/// Changes option controls on a few pages and checks how the examples react, with the state that the page shows right
/// after loading as starting point.
class PageInteractionTest {

    private static final Set<Worker.State> LOAD_ENDED = EnumSet.of(Worker.State.SUCCEEDED, Worker.State.FAILED,
            Worker.State.CANCELLED);

    private static Navigator navigator;

    private Navigator.LoadedView loaded;
    private ScrollPane scroller;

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
            final var lines = text.isEmpty() ? 0 : text.split("\n", -1).length;
            assertEquals(text.length() + " characters, " + lines + " line(s)", output.getText());
            final var changes = countChanges(output);
            area.setText("ab\ncd");
            assertEquals("5 characters, 2 line(s)", output.getText());
            assertEquals(1, changes.get());
            area.setText("ab\n");
            assertEquals("3 characters, 2 line(s)", output.getText());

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
    void barChartOrderChangesTheAxis() throws Exception {
        FxThread.call(() -> {
            load("bar-chart");
            final var order = this.<ComboBox<String>>node("languageOrder");
            final var axis = (CategoryAxis) this.<BarChart<Number, String>>node("languageChart").getYAxis();
            assertEquals("Kotlin", axis.getCategories().getFirst());
            order.setValue("Descending");
            layout();
            assertEquals("JavaScript", axis.getCategories().getFirst());
            assertEquals("Kotlin", axis.getCategories().getLast());
            order.setValue("As listed");
            layout();
            assertEquals(List.of("JavaScript", "Python", "SQL"), axis.getCategories().subList(0, 3));
            return null;
        });
    }

    @Test
    void lineChartWithoutSeriesGetsNoDataPoint() throws Exception {
        FxThread.call(() -> {
            load("line-chart");
            final var output = this.<Label>node("salesOutput");
            fire("Add data point");
            assertEquals("Added week 9.", output.getText());
            fire("Remove last series");
            fire("Remove last series");
            fire("Add data point");
            assertEquals("There is no series to add a data point to.", output.getText());
            return null;
        });
    }

    @Test
    void weekAxisLabelsOnlyWholeWeeks() throws Exception {
        FxThread.call(() -> {
            load("line-chart");
            final var chart = this.<LineChart<Number, Number>>node("salesChart");
            chart.setAnimated(false);
            chart.getXAxis().setAnimated(false);
            for (var i = 0; i < 30; i++) {
                layout();
                final var labels = chart.getXAxis().getChildrenUnmodifiable().stream()
                        .filter(Text.class::isInstance).map(text -> ((Text) text).getText())
                        .filter(label -> !label.isEmpty()).toList();
                assertTrue(labels.size() > 1, labels.toString());
                assertTrue(labels.stream().allMatch(label -> label.matches("\\d+")), labels.toString());
                fire("Add data point");
            }
            return null;
        });
    }

    @Test
    void tableOutputShowsTheSortDirection() throws Exception {
        FxThread.call(() -> {
            load("table-view");
            final var table = this.<TableView<Person>>node("basicTable");
            final var output = this.<Label>node("basicOutput");
            final var firstName = table.getColumns().getFirst();
            table.getSortOrder().add(firstName);
            assertTrue(output.getText().endsWith("Sorted by: First name ↑"), output.getText());
            firstName.setSortType(TableColumn.SortType.DESCENDING);
            assertTrue(output.getText().endsWith("Sorted by: First name ↓"), output.getText());
            return null;
        });
    }

    @Test
    void parentsFollowTheirChildrenAgainAfterIndependentItems() throws Exception {
        FxThread.call(() -> {
            load("tree-view");
            final var root = (CheckBoxTreeItem<String>) this.<TreeView<String>>node("checkTree").getRoot();
            final var independent = this.<CheckBox>node("independent");
            independent.setSelected(true);
            final var herbs = (CheckBoxTreeItem<String>) root.getChildren().getLast();
            herbs.getChildren().forEach(item -> ((CheckBoxTreeItem<String>) item).setSelected(true));
            final var meat = (CheckBoxTreeItem<String>) root.getChildren().get(2);
            meat.setSelected(true);
            assertFalse(herbs.isSelected());

            independent.setSelected(false);
            assertTrue(herbs.isSelected());
            assertFalse(meat.isSelected());
            assertFalse(meat.isIndeterminate());
            assertTrue(root.isIndeterminate());
            assertEquals("Selected: Mozzarella, Basil, Oregano", this.<Label>node("checkOutput").getText());
            return null;
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "", "7.5"})
    void spinnerRevertsInvalidInput(final String input) throws Exception {
        FxThread.call(() -> {
            load("spinner");
            final var spinner = this.<Spinner<Integer>>node("editableSpinner");
            final var editor = spinner.getEditor();
            editor.setText("77");
            editor.fireEvent(new ActionEvent());
            assertEquals(77, spinner.getValue());

            editor.setText(input);
            editor.fireEvent(new ActionEvent());
            assertEquals(77, spinner.getValue());
            assertEquals("77", editor.getText());
            return null;
        });
    }

    @Test
    void restrictedDatesCannotBeTyped() throws Exception {
        FxThread.call(() -> {
            load("date-picker");
            assertFalse(this.<DatePicker>node("restrictedPicker").isEditable());
            return null;
        });
    }

    @ParameterizedTest
    @CsvSource({
        "24, Font size: 24",
        "'', Please enter a size between 4 and 120.",
        "NaN, '\"NaN\" is not a number.'",
        "14d, '\"14d\" is not a number.'",
        "121, Please enter a size between 4 and 120.",
        "big, '\"big\" is not a number.'"})
    void comboBoxChecksTheFontSize(final String input, final String expected) throws Exception {
        FxThread.call(() -> {
            load("combo-box");
            this.<ComboBox<String>>node("sizeCombo").setValue(input);
            assertEquals(expected, this.<Label>node("sizeOutput").getText());
            return null;
        });
    }

    @Test
    void onlyTheSelectedLookedUpColorIsOverridden() throws Exception {
        FxThread.call(() -> {
            ThemeManager.get().setTheme(Theme.DARK);
            try {
                load("css");
                final var accent = this.<ColorPicker>node("accentColor");
                accent.setValue(Color.RED);
                accent.fireEvent(new ActionEvent());
                assertEquals("-fx-accent: #ff0000; -fx-focus-color: #ff0000;",
                        node("lookedUpContainer").getStyle());
            } finally {
                ThemeManager.get().setTheme(Theme.SYSTEM);
            }
            return null;
        });
    }

    @Test
    void checkMarkIsVisibleOnALightBaseColorInTheDarkTheme() throws Exception {
        FxThread.call(() -> {
            ThemeManager.get().setTheme(Theme.DARK);
            try {
                load("css");
                final var base = this.<ColorPicker>node("baseColor");
                base.setValue(Color.WHITE);
                base.fireEvent(new ActionEvent());
                layout();
                final var mark = (Region) node("lookedUpContainer").lookup(".check-box:selected .mark");
                assertEquals(Color.web("#333333"), mark.getBackground().getFills().getLast().getFill());
            } finally {
                ThemeManager.get().setTheme(Theme.SYSTEM);
            }
            return null;
        });
    }

    @Test
    void dialogGrowsWithItsHelpText() throws Exception {
        FxThread.call(() -> {
            load("dialog");
            final var stage = new Stage();
            stage.setScene(this.scroller.getScene());
            stage.show();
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
            return null;
        });
    }

    @Test
    void contextMenuShowsTheChosenItemBetweenItsEvents() throws Exception {
        FxThread.call(() -> {
            load("context-menu");
            final var stage = new Stage();
            stage.setScene(this.scroller.getScene());
            stage.show();
            fire("Show menu");
            final var menu = (ContextMenu) Window.getWindows().stream()
                    .filter(ContextMenu.class::isInstance)
                    .findFirst().orElseThrow();
            menu.getItems().getFirst().fire();
            menu.hide();
            stage.hide();
            assertEquals("Events: WINDOW_SHOWING → WINDOW_SHOWN → Share chosen → WINDOW_HIDING → WINDOW_HIDDEN",
                    this.<Label>node("eventOutput").getText());
            return null;
        });
    }

    @Test
    void playingTheTransitionsAgainResetsTheBoxes() throws Exception {
        FxThread.call(() -> {
            load("transitions");
            final var boxes = this.<Pane>node("groupStage").getChildren();
            // the last buttons with these texts belong to the group, the first ones to the single transition
            final var play = buttons("Play").getLast();
            play.fire();
            buttons("Stop").getLast().fire();
            boxes.forEach(box -> box.setTranslateX(400));
            play.fire();
            assertEquals(30, boxes.getLast().getTranslateX());
            return null;
        });
    }

    @Test
    void mediaViewIsDisabledUntilThePlayerIsReady() throws Exception {
        FxThread.call(() -> {
            load("media-view");
            assertTrue(node("playButton").isDisabled());
            assertTrue(node("stopButton").isDisabled());
            assertTrue(node("seekSlider").isDisabled());
            final var player = this.<MediaView>node("mediaView").getMediaPlayer();
            assertEquals(player == null ? "Status: (no player yet)" : "Status: UNKNOWN",
                    this.<Label>node("statusLabel").getText());
            return null;
        });
    }

    /// Reports errors itself, since JavaFX rejects the video only now and then.
    @Test
    void mediaViewLoadsTheVideoAgainAfterAnError() throws Exception {
        loadMediaView();
        disposePage();
        FxThread.call(() -> {
            load("media-view");
            final var view = this.<MediaView>node("mediaView");
            final var output = this.<Label>node("mediaOutput");
            final var first = view.getMediaPlayer();
            first.getOnError().run();
            final var second = view.getMediaPlayer();
            assertNotSame(first, second);
            assertEquals("", output.getText());
            assertTrue(node("seekSlider").isDisabled());
            first.getOnError().run();
            assertSame(second, view.getMediaPlayer(), "A replaced player must not count again");

            for (var attempt = 2; attempt < 10; attempt++) {
                view.getMediaPlayer().getOnError().run();
                assertEquals("", output.getText());
            }
            final var last = view.getMediaPlayer();
            last.getOnError().run();
            assertSame(last, view.getMediaPlayer());
            assertTrue(output.getText().startsWith("Media error: "), output.getText());
            return null;
        });
    }

    @Test
    void mediaViewSeeksAndStops() throws Exception {
        loadMediaView();
        final var playing = FxThread.call(() -> {
            final var slider = this.<Slider>node("seekSlider");
            final var time = this.<Label>node("timeLabel");
            assertFalse(node("playButton").isDisabled());
            assertFalse(slider.isDisabled());
            slider.setValue(4);
            assertEquals("0:04 / 0:10", time.getText());
            fire("Stop");
            assertEquals(0, slider.getValue());
            assertEquals("0:00 / 0:10", time.getText());
            // the media library of JavaFX sometimes reports the end of the video at once, which must not stop it here
            this.<CheckBox>node("loopCheck").setSelected(true);
            fire("Play");
            return becomes(this.<Label>node("statusLabel").textProperty(), "Status: PLAYING"::equals);
        });
        playing.get(30, TimeUnit.SECONDS);
        final var stopped = FxThread.call(() -> {
            assertFalse(node("seekSlider").isDisabled());
            fire("Stop");
            return becomes(this.<Label>node("statusLabel").textProperty(), "Status: STOPPED"::equals);
        });
        stopped.get(30, TimeUnit.SECONDS);
        assertTrue(FxThread.call(() -> node("seekSlider").isDisabled()), "A stopped player cannot seek");
    }

    /// Calls the handler for the end of the video itself: repeating the video is up to JavaFX and takes too long here.
    @Test
    void mediaViewStopsAtTheEndOnlyWithoutLoop() throws Exception {
        loadMediaView();
        final var playing = FxThread.call(() -> {
            this.<CheckBox>node("loopCheck").setSelected(true);
            fire("Play");
            return becomes(this.<Label>node("statusLabel").textProperty(), "Status: PLAYING"::equals);
        });
        playing.get(30, TimeUnit.SECONDS);
        final var player = FxThread.call(() -> this.<MediaView>node("mediaView").getMediaPlayer());
        assertNull(player.getOnRepeat(), "JavaFX calls it in addition to onEndOfMedia, so cycles would count twice");
        final var stopped = FxThread.call(() -> {
            assertEndOfMediaCountsOneCycle(player);
            assertTrue(this.<Label>node("timeLabel").getText().endsWith(" / 0:10"));
            return becomes(this.<Label>node("statusLabel").textProperty(), "Status: STOPPED"::equals);
        });
        assertThrows(TimeoutException.class, () -> stopped.get(500, TimeUnit.MILLISECONDS));
        FxThread.call(() -> {
            this.<CheckBox>node("loopCheck").setSelected(false);
            assertEndOfMediaCountsOneCycle(player);
            return null;
        });
        stopped.get(30, TimeUnit.SECONDS);
    }

    @ParameterizedTest
    @CsvSource({
        "slider, simpleOutput, Value: 40.0",
        "spinner, doubleOutput, Value: 2.50",
        "split-pane, positionLabel, Divider position: 0.50"})
    void numbersDoNotDependOnTheDefaultLocale(final String page, final String label, final String expected)
            throws Exception {
        final var locale = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);
        try {
            FxThread.call(() -> {
                load(page);
                assertEquals(expected, this.<Label>node(label).getText());
                return null;
            });
        } finally {
            Locale.setDefault(locale);
        }
    }

    @Test
    void sidebarShowsAPageThatIsSelectedAgain() throws Exception {
        FxThread.call(() -> {
            load("accordion");
            final var mail = this.<ListView<String>>field("mailList").getSelectionModel();
            final var calendar = this.<ListView<String>>field("calendarList").getSelectionModel();
            mail.select(0);
            calendar.select(0);
            assertEquals("Selected: Today", this.<Label>node("sidebarOutput").getText());
            mail.select(0);
            assertEquals("Selected: Inbox (3)", this.<Label>node("sidebarOutput").getText());
            return null;
        });
    }

    @Test
    void datePickerShowsAndParsesTheDatesOfEveryChronology() throws Exception {
        final var locale = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);
        try {
            FxThread.call(() -> {
                load("date-picker");
                final var picker = this.<DatePicker>node("formatPicker");
                final var chronology = this.<ComboBox<Chronology>>node("chronology");
                final var date = LocalDate.of(2026, 12, 16);
                picker.setValue(date);
                assertEquals("yyyy-MM-dd", picker.getPromptText());
                for (final var item : chronology.getItems()) {
                    chronology.setValue(item);
                    final var text = picker.getEditor().getText();
                    assertEquals(date, picker.getConverter().fromString(text), text);
                }
                chronology.setValue(ThaiBuddhistChronology.INSTANCE);
                assertEquals("16 December 2569 BE", picker.getEditor().getText());
                assertEquals("d MMMM y G", picker.getPromptText());
                picker.getEditor().setText("21 December 2569 BE");
                picker.commitValue();
                assertEquals(LocalDate.of(2026, 12, 21), picker.getValue());

                chronology.setValue(IsoChronology.INSTANCE);
                assertEquals("2026-12-21", picker.getEditor().getText());
                assertEquals("yyyy-MM-dd", picker.getPromptText());
                return null;
            });
        } finally {
            Locale.setDefault(locale);
        }
    }

    @Test
    void randomizedAreaChartStaysNearTheOriginalValues() throws Exception {
        FxThread.call(() -> {
            load("area-chart");
            final var data = this.<AreaChart<Number, Number>>node("visitorsChart").getData().getLast().getData();
            final var original = data.stream().map(item -> item.getYValue().doubleValue()).toList();
            for (var i = 0; i < 50; i++) {
                fire("Randomize data");
            }
            for (var i = 0; i < data.size(); i++) {
                final var ratio = data.get(i).getYValue().doubleValue() / original.get(i);
                assertTrue(ratio > 0.5 && ratio < 1.5, "Month " + (i + 1) + ": " + ratio);
            }
            return null;
        });
    }

    @Test
    void everyDepartmentOfTheOrganizationCanBeSelected() throws Exception {
        FxThread.call(() -> {
            load("tree-table-view");
            final var column = this.<TreeTableColumn<Person, String>>field("orgDepartment");
            final var cell = (ComboBoxTreeTableCell<Person, String>) column.getCellFactory().call(column);
            final var table = this.<TreeTableView<Person>>field("orgTable");
            for (var row = 0; row < table.getExpandedItemCount(); row++) {
                final var department = column.getCellData(row);
                assertTrue(cell.getItems().contains(department), department);
            }
            return null;
        });
    }

    @Test
    void upperCaseSelectionKeepsTheWholeTextSelected() throws Exception {
        FxThread.call(() -> {
            load("text-area");
            final var area = this.<TextArea>node("editArea");
            area.setText("Straße links");
            area.selectRange(0, 6);
            fire("Upper-case selection");
            assertEquals("STRASSE links", area.getText());
            assertEquals("STRASSE", area.getSelectedText());
            return null;
        });
    }

    @Test
    void colorPickersFollowTheThemeUnlessOverridden() throws Exception {
        FxThread.call(() -> {
            ThemeManager.get().setTheme(Theme.LIGHT);
            try {
                load("css");
                final var base = this.<ColorPicker>node("baseColor");
                final var accent = this.<ColorPicker>node("accentColor");
                accent.setValue(Color.RED);
                accent.fireEvent(new ActionEvent());
                ThemeManager.get().setTheme(Theme.DARK);
                assertEquals(Color.web("#3a3b3f"), base.getValue());
                assertEquals(Color.RED, accent.getValue());
            } finally {
                ThemeManager.get().setTheme(Theme.SYSTEM);
            }
            return null;
        });
    }

    @Test
    void upperCaseFieldKeepsTheCaretBehindTheTypedText() throws Exception {
        FxThread.call(() -> {
            load("text-field");
            final var field = this.<TextField>node("upperField");
            field.clear();
            for (final var typed : List.of("a", "ß", "b")) {
                field.insertText(field.getCaretPosition(), typed);
            }
            assertEquals("ASSB", field.getText());
            assertEquals(4, field.getCaretPosition());
            return null;
        });
    }

    @Test
    void requiredSelectionSelectsAToggleButton() throws Exception {
        FxThread.call(() -> {
            load("toggle-button");
            final var required = this.<CheckBox>node("requireSelection");
            final var left = this.<ToggleButton>node("alignLeft");
            left.setSelected(false);
            assertTrue(left.isSelected());
            required.setSelected(false);
            left.setSelected(false);
            assertEquals("No button selected", this.<Label>node("groupOutput").getText());
            required.setSelected(true);
            assertTrue(left.isSelected());
            return null;
        });
    }

    @Test
    void stoppedAnimationTimerShowsNoFrameRate() throws Exception {
        FxThread.call(() -> {
            load("timeline");
            this.<CheckBox>node("timerRunning").setSelected(false);
            assertEquals("Stopped.", this.<Label>node("fpsOutput").getText());
            return null;
        });
    }

    @Test
    void timelineShowsTheRateWhilePaused() throws Exception {
        FxThread.call(() -> {
            load("timeline");
            fire("Pause");
            this.<Slider>node("rate").setValue(2.5);
            final var output = this.<Label>node("keyFrameOutput").getText();
            assertTrue(output.endsWith("rate: 2.50"), output);
            return null;
        });
    }

    @Test
    void toolBarTurnsItsSeparators() throws Exception {
        FxThread.call(() -> {
            load("tool-bar");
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
            return null;
        });
    }

    @Test
    void splitPaneResizesWithThePage() throws Exception {
        FxThread.call(() -> {
            load("split-pane");
            final var split = this.<SplitPane>node("split");
            final var width = split.getWidth();
            this.scroller.resize(1400, 800);
            layout();
            assertTrue(split.getWidth() > width, split.getWidth() + " > " + width);
            return null;
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"progress-bar", "progress-indicator"})
    void leavingTheProgressPagesCancelsTheTask(final String id) throws Exception {
        FxThread.call(() -> {
            load(id);
            this.<Button>node("startButton").fire();
            assertEquals("Task running …", this.<Label>node("taskOutput").getText());
            ((Disposable) this.loaded.controller()).dispose();
            assertEquals("Task cancelled.", this.<Label>node("taskOutput").getText());
            assertFalse(node("startButton").isDisabled());
            assertTrue(node("cancelButton").isDisabled());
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
        FxThread.call(() -> {
            final var address = this.<TextField>node("addressField");
            address.setText(address.getText().replaceFirst("^file:/+", "file:/"));
            final var locations = new ArrayList<String>();
            this.<WebView>node("browser").getEngine().locationProperty().subscribe(location -> {
                locations.add(location);
            });
            fire("Go");
            assertTrue(locations.stream().allMatch(location -> location.startsWith("file:")), locations.toString());

            final var title = "It's a \\ <b>\u2028\u2029</b>";
            this.<TextField>node("titleField").setText(title);
            fire("Set title via DOM");
            assertEquals(title, this.<WebView>node("scriptView").getEngine()
                    .executeScript("document.getElementById('title').textContent"));
            return null;
        });
    }

    private void load(final String id) {
        this.loaded = navigator.loadPage(GalleryCatalog.byId(id).orElseThrow());
        this.scroller = new ScrollPane(this.loaded.root());
        this.scroller.setFitToWidth(true);
        new Scene(this.scroller, 1100, 800);
        layout();
    }

    private void layout() {
        this.scroller.applyCss();
        this.scroller.layout();
    }

    @SuppressWarnings("unchecked")
    private <T extends Node> T node(final String id) {
        final var node = this.loaded.root().lookup("#" + id);
        assertTrue(node != null, "No node #" + id);
        return (T) node;
    }

    private void fire(final String buttonText) {
        buttons(buttonText).getFirst().fire();
        this.loaded.root().layout();
    }

    private List<Button> buttons(final String text) {
        return this.loaded.root().lookupAll(".button").stream()
                .filter(n -> n instanceof Button b && b.getText().equals(text))
                .map(Button.class::cast)
                .toList();
    }

    private int subscriptionCount() throws ReflectiveOperationException {
        return this.<Map<?, ?>>field("dividerSubscriptions").size();
    }

    /// Returns the value of a field of the controller, e.g. a node that is not in the scene graph yet.
    @SuppressWarnings("unchecked")
    private <T> T field(final String name) throws ReflectiveOperationException {
        final var field = this.loaded.controller().getClass().getDeclaredField(name);
        field.setAccessible(true);
        return (T) field.get(this.loaded.controller());
    }

    private void assertEndOfMediaCountsOneCycle(final MediaPlayer player) {
        final var label = this.<Label>node("cycleLabel");
        final var prefix = "Finished cycles: ";
        final var before = Integer.parseInt(label.getText().substring(prefix.length()));
        player.getOnEndOfMedia().run();
        assertEquals(prefix + (before + 1), label.getText());
    }

    /// Loads the MediaView page, waits until its player is ready and mutes it, so that no test is heard. The media
    /// library of JavaFX sometimes rejects the valid video (`ERROR_MEDIA_INVALID`), with any player; the page is then
    /// loaded again.
    ///
    /// Skips the test if JavaFX cannot create any player, as on the Linux machines of GitHub; on Windows it must.
    /// Skips it also if the system has no decoder for the sound (AAC), as Windows Server on the machines of GitHub.
    private void loadMediaView() throws Exception {
        for (var attempt = 1; true; attempt++) {
            final var loading = FxThread.call(() -> {
                load("media-view");
                return becomes(this.<Label>node("mediaOutput").textProperty(), text -> !text.isEmpty());
            });
            final var output = loading.get(30, TimeUnit.SECONDS);
            if (output.startsWith("Loaded ")) {
                FxThread.call(() -> {
                    this.<ToggleButton>node("muteToggle").setSelected(true);
                    assertTrue(this.<MediaView>node("mediaView").getMediaPlayer().isMute());
                    return null;
                });
                return;
            }
            assumeTrue(System.getProperty("os.name").startsWith("Windows")
                    || !output.contains("Could not create player"), output);
            assumeFalse(output.contains("ERROR_MEDIA_AAC_FORMAT_UNSUPPORTED"), output);
            assertTrue(attempt < 60, output);
            disposePage();
            Thread.sleep(250);
        }
    }

    private static <T> CompletableFuture<T> becomes(final ObservableValue<T> observable, final Predicate<T> expected) {
        final var result = new CompletableFuture<T>();
        observable.subscribe(value -> {
            if (expected.test(value)) {
                result.complete(value);
            }
        });
        return result;
    }

    private static AtomicInteger countChanges(final Labeled labeled) {
        final var count = new AtomicInteger();
        labeled.textProperty().subscribe((_, _) -> count.incrementAndGet());
        return count;
    }
}
