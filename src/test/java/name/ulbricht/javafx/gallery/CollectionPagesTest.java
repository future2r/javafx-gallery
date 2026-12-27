package name.ulbricht.javafx.gallery;

import name.ulbricht.javafx.gallery.pages.data.Person;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckBoxTreeItem;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.ComboBoxTreeTableCell;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks sorting, selection and editing on the pages for tables and trees.
class CollectionPagesTest extends PageTest {

    @Test
    void tableOutputShowsTheSortDirection() throws Exception {
        onPage("table-view", () -> {
            final var table = this.<TableView<Person>>node("basicTable");
            final var output = this.<Label>node("basicOutput");
            final var firstName = table.getColumns().getFirst();
            table.getSortOrder().add(firstName);
            assertTrue(output.getText().endsWith("Sorted by: First name ↑"), output.getText());
            firstName.setSortType(TableColumn.SortType.DESCENDING);
            assertTrue(output.getText().endsWith("Sorted by: First name ↓"), output.getText());
        });
    }

    @Test
    void parentsFollowTheirChildrenAgainAfterIndependentItems() throws Exception {
        onPage("tree-view", () -> {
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
        });
    }

    @Test
    void everyDepartmentOfTheOrganizationCanBeSelected() throws Exception {
        onPage("tree-table-view", () -> {
            final var column = this.<TreeTableColumn<Person, String>>field("orgDepartment");
            final var cell = (ComboBoxTreeTableCell<Person, String>) column.getCellFactory().call(column);
            final var table = this.<TreeTableView<Person>>field("orgTable");
            for (var row = 0; row < table.getExpandedItemCount(); row++) {
                final var department = column.getCellData(row);
                assertTrue(cell.getItems().contains(department), department);
            }
        });
    }
}
