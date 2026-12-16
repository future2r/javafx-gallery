package name.ulbricht.javafx.gallery.pages.collections;

import name.ulbricht.javafx.gallery.pages.data.FileItem;
import name.ulbricht.javafx.gallery.pages.data.Person;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeSortMode;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.ComboBoxTreeTableCell;
import javafx.scene.control.cell.TextFieldTreeTableCell;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;

/// Controller of the TreeTableView demo page: a sortable file system tree table and an editable organization chart.
public class TreeTableViewController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM);

    @FXML
    private TreeTableView<FileItem> fileTable;
    @FXML
    private TreeTableColumn<FileItem, String> nameColumn;
    @FXML
    private TreeTableColumn<FileItem, Long> sizeColumn;
    @FXML
    private TreeTableColumn<FileItem, String> typeColumn;
    @FXML
    private TreeTableColumn<FileItem, LocalDate> modifiedColumn;
    @FXML
    private Label fileOutput;
    @FXML
    private CheckBox showRoot;
    @FXML
    private CheckBox menuButtonVisible;
    @FXML
    private ComboBox<TreeSortMode> sortMode;

    @FXML
    private TreeTableView<Person> orgTable;
    @FXML
    private TreeTableColumn<Person, String> orgFirstName;
    @FXML
    private TreeTableColumn<Person, String> orgLastName;
    @FXML
    private TreeTableColumn<Person, String> orgDepartment;
    @FXML
    private TreeTableColumn<Person, String> orgEmail;
    @FXML
    private Label orgOutput;
    @FXML
    private CheckBox editableCheck;
    @FXML
    private CheckBox cellSelection;

    /// Creates the controller; called by the FXML loader.
    public TreeTableViewController() {
    }

    @FXML
    private void initialize() {
        initFileTable();
        initOrgTable();
    }

    private void initFileTable() {
        this.nameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().name()));
        this.sizeColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getValue().size()));
        this.sizeColumn.setCellFactory(_ -> new TreeTableCell<>() {
            {
                setAlignment(Pos.CENTER_RIGHT);
            }

            @Override
            protected void updateItem(final Long size, final boolean empty) {
                super.updateItem(size, empty);
                setText(empty || size == null ? null : FileItem.formatSize(size));
            }
        });
        this.typeColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().type()));
        this.modifiedColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getValue().modified()));
        this.modifiedColumn.setCellFactory(_ -> new TreeTableCell<>() {
            @Override
            protected void updateItem(final LocalDate date, final boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : DATE_FORMAT.format(date));
            }
        });

        this.fileTable.setRoot(FileItem.createSampleTree());
        this.fileTable.showRootProperty().bind(this.showRoot.selectedProperty());
        this.fileTable.tableMenuButtonVisibleProperty().bind(this.menuButtonVisible.selectedProperty());
        this.sortMode.getItems().setAll(TreeSortMode.values());
        this.sortMode.setValue(this.fileTable.getSortMode());
        this.sortMode.valueProperty().subscribe((_, mode) -> {
            if (mode != null) {
                this.fileTable.setSortMode(mode);
            }
        });
        this.fileTable.getSelectionModel().selectedItemProperty().subscribe((_, item) -> {
            if (item == null) {
                this.fileOutput.setText("Select a row.");
            } else {
                final var file = item.getValue();
                this.fileOutput.setText("Selected: " + file.name() + " – " + file.type() + ", " + file.formattedSize()
                        + (file.directory() ? " in " + item.getChildren().size() + " items" : ""));
            }
        });
    }

    @FXML
    private void onExpandAll() {
        setExpanded(this.fileTable.getRoot(), true);
    }

    @FXML
    private void onCollapseAll() {
        setExpanded(this.fileTable.getRoot(), false);
        this.fileTable.getRoot().setExpanded(true);
    }

    private static <T> void setExpanded(final TreeItem<T> item, final boolean expanded) {
        if (!item.isLeaf()) {
            item.setExpanded(expanded);
            for (final var child : item.getChildren()) {
                setExpanded(child, expanded);
            }
        }
    }

    private void initOrgTable() {
        this.orgFirstName.setCellValueFactory(c -> c.getValue().getValue().firstNameProperty());
        this.orgFirstName.setCellFactory(TextFieldTreeTableCell.forTreeTableColumn());
        this.orgLastName.setCellValueFactory(c -> c.getValue().getValue().lastNameProperty());
        this.orgLastName.setCellFactory(TextFieldTreeTableCell.forTreeTableColumn());
        this.orgDepartment.setCellValueFactory(c -> c.getValue().getValue().departmentProperty());
        this.orgDepartment.setCellFactory(ComboBoxTreeTableCell.forTreeTableColumn(
                FXCollections.observableArrayList(Person.DEPARTMENTS)));
        this.orgEmail.setCellValueFactory(c -> c.getValue().getValue().emailProperty());
        this.orgEmail.setCellFactory(TextFieldTreeTableCell.forTreeTableColumn());

        final var ceo = node("Grace", "Hopper", "Management",
                node("Ada", "Lovelace", "Development",
                        node("Linus", "Torvalds", "Development"),
                        node("Margaret", "Hamilton", "Development"),
                        node("Dennis", "Ritchie", "Development")),
                node("Dieter", "Rams", "Design",
                        node("Paula", "Scher", "Design"),
                        node("Massimo", "Vignelli", "Design")),
                node("Mary", "Kay", "Sales",
                        node("Zig", "Ziglar", "Sales"),
                        node("Estee", "Lauder", "Marketing")));
        expandAll(ceo);
        this.orgTable.setRoot(ceo);
        this.orgTable.editableProperty().bind(this.editableCheck.selectedProperty());
        this.orgTable.getSelectionModel().cellSelectionEnabledProperty().bind(this.cellSelection.selectedProperty());

        for (final var column : List.of(this.orgFirstName, this.orgLastName, this.orgDepartment, this.orgEmail)) {
            column.addEventHandler(TreeTableColumn.<Person, String>editCommitEvent(), event ->
                    this.orgOutput.setText(event.getTableColumn().getText() + " changed from \"" + event.getOldValue()
                            + "\" to \"" + event.getNewValue() + "\""));
        }
    }

    private static void expandAll(final TreeItem<Person> item) {
        item.setExpanded(true);
        item.getChildren().forEach(TreeTableViewController::expandAll);
    }

    @SafeVarargs
    private static TreeItem<Person> node(final String first, final String last, final String department,
                                         final TreeItem<Person>... reports) {
        final var email = (first + "." + last).toLowerCase(java.util.Locale.ROOT) + "@example.com";
        final var item = new TreeItem<Person>(new Person(first, last, email, department, 40, true));
        for (final var report : reports) {
            item.getChildren().add(report);
        }
        return item;
    }
}
