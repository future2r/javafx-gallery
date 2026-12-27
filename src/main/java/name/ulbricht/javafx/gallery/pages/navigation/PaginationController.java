package name.ulbricht.javafx.gallery.pages.navigation;

import name.ulbricht.javafx.gallery.pages.PageSupport;
import name.ulbricht.javafx.gallery.pages.data.SampleData;
import name.ulbricht.javafx.gallery.shell.Disposable;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Pagination;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.List;

/// Controller of the Pagination demo page: page factories, indicator settings, a paged list and an auto-advancing
/// flip view.
public class PaginationController implements Disposable {

    /// A slide of the flip view; its background is a gradient between the two colors.
    private record Slide(String title, Color startColor, Color endColor) {
    }

    private static final List<Slide> SLIDES = List.of(
            new Slide("Sunrise", Color.web("#f7b267"), Color.web("#f25c54")),
            new Slide("Ocean", Color.web("#4facfe"), Color.web("#00f2fe")),
            new Slide("Forest", Color.web("#43e97b"), Color.web("#38a169")),
            new Slide("Desert", Color.web("#f6d365"), Color.web("#fda085")),
            new Slide("Night sky", Color.web("#30cfd0"), Color.web("#330867")));

    private final List<String> items = SampleData.generateItems("Item", 1000);

    @FXML
    private Pagination basicPagination;
    @FXML
    private Label basicOutput;
    @FXML
    private Spinner<Integer> pageCount;
    @FXML
    private Spinner<Integer> maxIndicators;
    @FXML
    private CheckBox bulletStyle;

    @FXML
    private Pagination listPagination;
    @FXML
    private ComboBox<Integer> itemsPerPage;
    @FXML
    private Label listOutput;

    @FXML
    private Pagination flipPagination;
    @FXML
    private CheckBox autoAdvance;

    private Timeline autoAdvanceTimeline;

    /// Creates the controller; called by the FXML loader.
    public PaginationController() {
    }

    @FXML
    private void initialize() {
        initBasicPagination();
        initListPagination();
        initFlipPagination();
    }

    private void initBasicPagination() {
        this.basicPagination.setPageFactory(PaginationController::createBasicPage);
        this.pageCount.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 10));
        this.maxIndicators.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 10));
        this.basicPagination.pageCountProperty().bind(this.pageCount.valueProperty());
        this.basicPagination.maxPageIndicatorCountProperty().bind(this.maxIndicators.valueProperty());
        this.bulletStyle.selectedProperty().subscribe((_, bullet) -> {
            if (bullet) {
                this.basicPagination.getStyleClass().add(Pagination.STYLE_CLASS_BULLET);
            } else {
                this.basicPagination.getStyleClass().remove(Pagination.STYLE_CLASS_BULLET);
            }
        });
        this.basicPagination.currentPageIndexProperty().subscribe((_, _) -> updateBasicOutput());
        this.basicPagination.pageCountProperty().subscribe((_, _) -> updateBasicOutput());
        updateBasicOutput();
    }

    private void updateBasicOutput() {
        this.basicOutput.setText("Page " + (this.basicPagination.getCurrentPageIndex() + 1) + " of "
                + this.basicPagination.getPageCount());
    }

    private static Node createBasicPage(final int index) {
        final var box = PageSupport.demoBox("Page " + (index + 1), index);
        box.setPrefSize(260, 140);
        box.setStyle("-fx-font-size: 22px;");
        final var page = new StackPane(box);
        page.setAlignment(Pos.CENTER);
        return page;
    }

    private void initListPagination() {
        this.itemsPerPage.getItems().setAll(10, 20, 50, 100);
        this.itemsPerPage.valueProperty().subscribe((_, value) -> {
            if (value != null) {
                updateListPagination(value);
            }
        });
        this.itemsPerPage.setValue(10);
        this.listPagination.currentPageIndexProperty().subscribe((_, _) -> updateListOutput());
    }

    private void updateListPagination(final int perPage) {
        this.listPagination.setPageCount((this.items.size() + perPage - 1) / perPage);
        this.listPagination.setCurrentPageIndex(0);
        // a new factory instance forces the Pagination to recreate the current page
        this.listPagination.setPageFactory(index -> {
            final var from = index * perPage;
            if (from >= this.items.size()) {
                return null;
            }
            final var list = new ListView<String>();
            list.getItems().setAll(this.items.subList(from, Math.min(from + perPage, this.items.size())));
            return list;
        });
        updateListOutput();
    }

    private void updateListOutput() {
        final var perPage = this.itemsPerPage.getValue();
        if (perPage == null) {
            return;
        }
        final var from = this.listPagination.getCurrentPageIndex() * perPage;
        final var to = Math.min(from + perPage, this.items.size());
        this.listOutput.setText("Showing items " + (from + 1) + "–" + to + " of " + this.items.size() + ".");
    }

    private void initFlipPagination() {
        this.flipPagination.setPageCount(SLIDES.size());
        this.flipPagination.setPageFactory(PaginationController::createSlide);
        this.autoAdvanceTimeline = new Timeline(new KeyFrame(Duration.seconds(3), _ ->
                this.flipPagination.setCurrentPageIndex(
                        (this.flipPagination.getCurrentPageIndex() + 1) % this.flipPagination.getPageCount())));
        this.autoAdvanceTimeline.setCycleCount(Animation.INDEFINITE);
        this.autoAdvance.selectedProperty().subscribe((_, enabled) -> {
            if (enabled) {
                this.autoAdvanceTimeline.play();
            } else {
                this.autoAdvanceTimeline.stop();
            }
        });
    }

    private static Node createSlide(final int index) {
        if (index < 0 || index >= SLIDES.size()) {
            return null;
        }
        final var slide = SLIDES.get(index);
        final var background = new Rectangle(380, 200);
        background.setArcWidth(16);
        background.setArcHeight(16);
        background.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, slide.startColor()), new Stop(1, slide.endColor())));
        final var title = new Label(slide.title());
        title.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");
        final var caption = new Label("Slide " + (index + 1) + " of " + SLIDES.size());
        caption.setStyle("-fx-text-fill: white;");
        final var text = new VBox(4, title, caption);
        text.setAlignment(Pos.CENTER);
        return new StackPane(background, text);
    }

    @Override
    public void dispose() {
        if (this.autoAdvanceTimeline != null) {
            this.autoAdvanceTimeline.stop();
        }
    }
}
