package name.ulbricht.javafx.gallery.pages.collections;

import name.ulbricht.javafx.gallery.pages.data.Person;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/// Controller of the TableView demo page: sorting, resizing, selection, editable cells and filtering.
public class TableViewController {

    @FXML
    private TableView<Person> basicTable;
    @FXML
    private TableColumn<Person, String> basicFirstName;
    @FXML
    private TableColumn<Person, String> basicLastName;
    @FXML
    private TableColumn<Person, Integer> basicAge;
    @FXML
    private TableColumn<Person, String> basicDepartment;
    @FXML
    private TableColumn<Person, String> basicEmail;
    @FXML
    private TableColumn<Person, Boolean> basicActive;
    @FXML
    private Label basicOutput;
    @FXML
    private ComboBox<String> resizePolicy;
    @FXML
    private ComboBox<SelectionMode> selectionMode;
    @FXML
    private CheckBox cellSelection;
    @FXML
    private CheckBox menuButtonVisible;

    @FXML
    private TableView<Person> editTable;
    @FXML
    private TableColumn<Person, String> editFirstName;
    @FXML
    private TableColumn<Person, String> editLastName;
    @FXML
    private TableColumn<Person, Integer> editAge;
    @FXML
    private TableColumn<Person, String> editDepartment;
    @FXML
    private TableColumn<Person, Boolean> editActive;
    @FXML
    private Label editOutput;
    @FXML
    private CheckBox editableCheck;

    @FXML
    private TextField filterField;
    @FXML
    private TableView<Person> filterTable;
    @FXML
    private TableColumn<Person, String> filterName;
    @FXML
    private TableColumn<Person, String> filterDepartment;
    @FXML
    private TableColumn<Person, String> filterEmail;
    @FXML
    private Label filterOutput;
    @FXML
    private CheckBox activeOnly;

    private FilteredList<Person> filteredPersons;

    /// Creates the controller; called by the FXML loader.
    public TableViewController() {
    }

    @FXML
    private void initialize() {
        initBasicTable();
        initEditTable();
        initFilterTable();
    }

    private void initBasicTable() {
        this.basicFirstName.setCellValueFactory(c -> c.getValue().firstNameProperty());
        this.basicLastName.setCellValueFactory(c -> c.getValue().lastNameProperty());
        this.basicAge.setCellValueFactory(c -> c.getValue().ageProperty().asObject());
        this.basicDepartment.setCellValueFactory(c -> c.getValue().departmentProperty());
        this.basicEmail.setCellValueFactory(c -> c.getValue().emailProperty());
        this.basicActive.setCellValueFactory(c -> c.getValue().activeProperty());
        this.basicActive.setCellFactory(CheckBoxTableCell.forTableColumn(this.basicActive));
        this.basicTable.setItems(Person.createSamples(40));

        initResizePolicies();
        initSelectionOptions();
        this.basicTable.tableMenuButtonVisibleProperty().bind(this.menuButtonVisible.selectedProperty());

        final InvalidationListener selectionListener = _ -> updateBasicOutput();
        this.basicTable.getSelectionModel().getSelectedItems().addListener(selectionListener);
        this.basicTable.getSelectionModel().getSelectedCells().addListener(selectionListener);
        this.basicTable.getSortOrder().addListener(selectionListener);
        // clicking the header of a sorted column only changes its sort type
        this.basicTable.getColumns().forEach(column -> column.sortTypeProperty().subscribe(() -> updateBasicOutput()));
    }

    @SuppressWarnings("rawtypes")
    private void initResizePolicies() {
        final var policies = new LinkedHashMap<String, Callback<TableView.ResizeFeatures, Boolean>>();
        policies.put("Unconstrained", TableView.UNCONSTRAINED_RESIZE_POLICY);
        policies.put("Constrained: all columns", TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        policies.put("Constrained: last column", TableView.CONSTRAINED_RESIZE_POLICY_LAST_COLUMN);
        policies.put("Constrained: next column", TableView.CONSTRAINED_RESIZE_POLICY_NEXT_COLUMN);
        policies.put("Constrained: subsequent columns", TableView.CONSTRAINED_RESIZE_POLICY_SUBSEQUENT_COLUMNS);
        policies.put("Constrained: flex last column", TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        policies.put("Constrained: flex next column", TableView.CONSTRAINED_RESIZE_POLICY_FLEX_NEXT_COLUMN);
        this.resizePolicy.getItems().setAll(policies.keySet());
        this.resizePolicy.setValue("Unconstrained");
        this.resizePolicy.valueProperty().subscribe((_, name) -> {
            if (name != null) {
                this.basicTable.setColumnResizePolicy(policies.get(name));
            }
        });
    }

    private void initSelectionOptions() {
        this.selectionMode.getItems().setAll(SelectionMode.values());
        this.selectionMode.setValue(SelectionMode.SINGLE);
        this.selectionMode.valueProperty().subscribe((_, mode) -> {
            if (mode != null) {
                this.basicTable.getSelectionModel().setSelectionMode(mode);
            }
        });
        this.basicTable.getSelectionModel().cellSelectionEnabledProperty().bind(this.cellSelection.selectedProperty());
    }

    private void updateBasicOutput() {
        this.basicOutput.setText(describeSelection() + describeSortOrder());
    }

    private String describeSelection() {
        final var selection = this.basicTable.getSelectionModel();
        if (selection.getSelectedItems().isEmpty()) {
            return "Nothing selected.";
        }
        if (selection.isCellSelectionEnabled()) {
            return selection.getSelectedCells().size() + " cell(s) selected.";
        }
        return "Selected: " + selection.getSelectedItems().stream()
                .map(Person::getFullName)
                .collect(Collectors.joining(", "));
    }

    private String describeSortOrder() {
        if (this.basicTable.getSortOrder().isEmpty()) {
            return "";
        }
        return "  Sorted by: " + this.basicTable.getSortOrder().stream()
                .map(column -> column.getText()
                        + (column.getSortType() == TableColumn.SortType.ASCENDING ? " ↑" : " ↓"))
                .collect(Collectors.joining(", "));
    }

    private void initEditTable() {
        final var persons = Person.createSamples(12);
        this.editTable.setItems(persons);
        this.editTable.editableProperty().bind(this.editableCheck.selectedProperty());

        this.editFirstName.setCellValueFactory(c -> c.getValue().firstNameProperty());
        this.editFirstName.setCellFactory(TextFieldTableCell.forTableColumn());
        this.editLastName.setCellValueFactory(c -> c.getValue().lastNameProperty());
        this.editLastName.setCellFactory(TextFieldTableCell.forTableColumn());

        this.editAge.setCellValueFactory(c -> c.getValue().ageProperty().asObject());
        this.editAge.setCellFactory(TextFieldTableCell.forTableColumn(new LenientIntegerConverter()));
        this.editAge.setOnEditCommit(event -> {
            final var age = event.getNewValue();
            if (age == null || age < 0 || age > 150) {
                this.editOutput.setText("Please enter an age between 0 and 150.");
                this.editTable.refresh();
            } else {
                event.getRowValue().setAge(age);
                this.editOutput.setText("Age of " + event.getRowValue().getFullName() + " changed to " + age);
            }
        });

        this.editDepartment.setCellValueFactory(c -> c.getValue().departmentProperty());
        this.editDepartment.setCellFactory(ComboBoxTableCell.forTableColumn(
                FXCollections.observableArrayList(Person.DEPARTMENTS)));

        this.editActive.setCellValueFactory(c -> c.getValue().activeProperty());
        this.editActive.setCellFactory(CheckBoxTableCell.forTableColumn(this.editActive));

        for (final var column : List.of(this.editFirstName, this.editLastName, this.editDepartment)) {
            column.addEventHandler(TableColumn.<Person, String>editCommitEvent(), event ->
                    this.editOutput.setText(event.getTableColumn().getText() + " of row "
                            + (event.getTablePosition().getRow() + 1)
                            + " changed to \"" + event.getNewValue() + "\""));
        }
        for (final var person : persons) {
            person.activeProperty().subscribe((_, active) ->
                    this.editOutput.setText(person.getFullName() + " is now " + (active ? "active." : "inactive.")));
        }
    }

    private void initFilterTable() {
        this.filterName.setCellValueFactory(c -> Bindings.concat(
                c.getValue().firstNameProperty(), " ", c.getValue().lastNameProperty()));
        this.filterDepartment.setCellValueFactory(c -> c.getValue().departmentProperty());
        this.filterEmail.setCellValueFactory(c -> c.getValue().emailProperty());
        this.filterTable.setPlaceholder(new Label("No matching persons."));

        final var persons = Person.createSamples(60);
        this.filteredPersons = new FilteredList<>(persons, _ -> true);
        final var sortedPersons = new SortedList<Person>(this.filteredPersons);
        sortedPersons.comparatorProperty().bind(this.filterTable.comparatorProperty());
        this.filterTable.setItems(sortedPersons);

        this.filterField.textProperty().subscribe((_, _) -> updateFilter());
        this.activeOnly.selectedProperty().subscribe((_, _) -> updateFilter());
        updateFilter();
    }

    private void updateFilter() {
        final var text = Objects.requireNonNullElse(this.filterField.getText(), "").trim().toLowerCase(Locale.ROOT);
        final var onlyActive = this.activeOnly.isSelected();
        this.filteredPersons.setPredicate(person -> {
            if (onlyActive && !person.isActive()) {
                return false;
            }
            return text.isEmpty()
                    || person.getFullName().toLowerCase(Locale.ROOT).contains(text)
                    || person.getDepartment().toLowerCase(Locale.ROOT).contains(text)
                    || person.getEmail().toLowerCase(Locale.ROOT).contains(text);
        });
        this.filterOutput.setText(this.filteredPersons.size() + " of " + this.filteredPersons.getSource().size()
                + " persons shown.");
    }

    /// Converts text to Integer and returns `null` instead of throwing for invalid input.
    private static final class LenientIntegerConverter extends StringConverter<Integer> {

        @Override
        public String toString(final Integer value) {
            return value == null ? "" : value.toString();
        }

        @Override
        public Integer fromString(final String text) {
            try {
                return text == null ? null : Integer.valueOf(text.trim());
            } catch (NumberFormatException _) {
                return null;
            }
        }
    }
}
