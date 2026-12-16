package name.ulbricht.javafx.gallery.pages.layout;

import javafx.fxml.FXML;
import javafx.scene.control.Accordion;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TitledPane;

import java.util.List;

/// Controller of the Accordion demo page: expanded pane handling and an accordion sidebar with lists.
public class AccordionController {

    @FXML
    private Accordion accordion;
    @FXML
    private TitledPane generalPane;
    @FXML
    private Label accordionOutput;
    @FXML
    private CheckBox animated;

    @FXML
    private Accordion sidebar;
    @FXML
    private TitledPane mailPane;
    @FXML
    private ListView<String> mailList;
    @FXML
    private ListView<String> calendarList;
    @FXML
    private ListView<String> contactsList;
    @FXML
    private Label sidebarOutput;

    /// Creates the controller; called by the FXML loader.
    public AccordionController() {
    }

    @FXML
    private void initialize() {
        for (final var pane : this.accordion.getPanes()) {
            pane.animatedProperty().bind(this.animated.selectedProperty());
        }
        this.accordion.expandedPaneProperty().subscribe((_, pane) ->
                this.accordionOutput.setText(pane == null
                        ? "All panes are collapsed."
                        : "Expanded pane: " + pane.getText()));
        this.generalPane.setExpanded(true);
        this.accordion.setExpandedPane(this.generalPane);

        this.mailList.getItems().setAll("Inbox (3)", "Drafts", "Sent", "Junk", "Archive");
        this.calendarList.getItems().setAll("Today", "This week", "This month", "Birthdays", "Holidays");
        this.contactsList.getItems().setAll("Ada Lovelace", "Alan Turing", "Grace Hopper", "Linus Torvalds");
        final var lists = List.of(this.mailList, this.calendarList, this.contactsList);
        for (final var list : lists) {
            list.getSelectionModel().selectedItemProperty().subscribe((_, item) -> {
                if (item != null) {
                    lists.stream().filter(other -> other != list)
                            .forEach(other -> other.getSelectionModel().clearSelection());
                    this.sidebarOutput.setText("Selected: " + item);
                }
            });
        }
        this.mailPane.setExpanded(true);
        this.sidebar.setExpandedPane(this.mailPane);
    }

    @FXML
    private void onExpandNext() {
        final var panes = this.accordion.getPanes();
        final var current = this.accordion.getExpandedPane();
        final var next = current == null ? 0 : (panes.indexOf(current) + 1) % panes.size();
        panes.get(next).setExpanded(true);
        this.accordion.setExpandedPane(panes.get(next));
    }

    @FXML
    private void onCollapseAll() {
        final var current = this.accordion.getExpandedPane();
        if (current != null) {
            current.setExpanded(false);
        }
    }
}
