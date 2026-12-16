package name.ulbricht.javafx.gallery.catalog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Checks searching and sorting the catalog and the links to the API documentation.
class GalleryCatalogTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void emptyQueryMatchesAllPages(final String query) {
        assertTrue(GalleryCatalog.all().stream().allMatch(page -> page.matches(query)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"tableview", " TableView ", "DATA GRID", "collections"})
    void queryIsSearchedInTitleKeywordsAndCategoriesIgnoringCase(final String query) {
        assertTrue(page("table-view").matches(query));
        assertFalse(page("button").matches(query));
    }

    @ParameterizedTest
    @CsvSource({"line chart, line-chart", "Date  Picker, date-picker", "datagrid, table-view", "data grid, table-view"})
    void querySpacesAreIgnored(final String query, final String id) {
        assertTrue(page(id).matches(query));
        assertFalse(page("button").matches(query));
    }

    @Test
    void queryIsSearchedInTheSimpleClassNameOnly() {
        assertTrue(page("3d").matches("Shape3D"));
        assertFalse(page("button").matches("javafx.scene"));
        assertFalse(page("button").matches("control"));
    }

    @Test
    void pagesAreSortedByTitleIgnoringCase() {
        final var titles = GalleryCatalog.allByTitle().stream().map(ControlPage::title).toList();
        assertEquals(GalleryCatalog.all().size(), titles.size());
        assertEquals(titles.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), titles);
    }

    @Test
    void documentedClassesExistInTheirModules() {
        for (final var page : GalleryCatalog.all()) {
            if (page.id().equals("css")) {
                // a guide, not a class
                assertEquals("JavaFX CSS Reference Guide", page.apiDisplayName());
                continue;
            }
            final var type = assertDoesNotThrow(() -> Class.forName(page.apiClass(), false,
                    GalleryCatalog.class.getClassLoader()));
            assertEquals(page.apiModule(), type.getModule().getName(), page.id());
            assertEquals(type.getSimpleName() + " API documentation", page.apiDisplayName());
            assertTrue(page.javadocUrl().endsWith("/" + page.apiModule() + "/" + page.apiClass().replace('.', '/')
                    + ".html"), page.javadocUrl());
        }
    }

    @Test
    void pageNeedsACategory() {
        assertThrows(IllegalArgumentException.class,
                () -> new ControlPage("id", "Title", List.of(), "", "", "", "", List.of()));
    }

    private static ControlPage page(final String id) {
        return GalleryCatalog.byId(id).orElseThrow();
    }
}
