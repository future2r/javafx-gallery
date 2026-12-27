package name.ulbricht.javafx.gallery.catalog;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/// A single demo page of the gallery.
///
/// @param id          unique, stable id (used for persistence and navigation)
/// @param title       display title
/// @param categories  categories the page appears in; the first one is the primary category
/// @param description short description shown in the page header and on tiles
/// @param fxml        FXML resource, relative to `/name/ulbricht/javafx/gallery/pages/`
/// @param apiModule   JavaFX module containing the documented class, e.g. `javafx.controls`
/// @param apiClass    fully qualified name of the documented class
/// @param keywords    additional search terms
public record ControlPage(String id, String title, List<Category> categories, String description,
                          String fxml, String apiModule, String apiClass, List<String> keywords) {

    private static final String JAVADOC_BASE = "https://openjfx.io/javadoc/27/";
    private static final String PAGES_ROOT = "/name/ulbricht/javafx/gallery/pages/";

    /// Validates the components and makes defensive copies of the lists.
    ///
    /// @throws IllegalArgumentException if `categories` is empty
    public ControlPage {
        Objects.requireNonNull(id);
        Objects.requireNonNull(title);
        categories = List.copyOf(categories);
        if (categories.isEmpty()) {
            throw new IllegalArgumentException("Page " + id + " needs at least one category");
        }
        keywords = List.copyOf(keywords);
    }

    /// Returns the category under which the page is primarily listed.
    ///
    /// @return the first of the page's categories
    public Category primaryCategory() {
        return this.categories.getFirst();
    }

    /// Returns the absolute resource path of the FXML file.
    ///
    /// @return the FXML resource path, starting with `/`
    public String fxmlResource() {
        return PAGES_ROOT + this.fxml;
    }

    /// Returns the link to the official JavaFX API documentation of the demonstrated class.
    ///
    /// @return the URL of the API documentation page
    public String javadocUrl() {
        return JAVADOC_BASE + this.apiModule + "/" + this.apiClass.replace('.', '/') + ".html";
    }

    /// Returns the display name of the documentation link, e.g. `Button API documentation` or
    /// `JavaFX CSS Reference Guide`.
    ///
    /// @return the link text
    public String apiDisplayName() {
        if (this.apiClass.endsWith("doc-files.cssref")) {
            return "JavaFX CSS Reference Guide";
        }
        return simpleClassName() + " API documentation";
    }

    private String simpleClassName() {
        return this.apiClass.substring(this.apiClass.lastIndexOf('.') + 1);
    }

    /// Checks whether the page matches a search query. The match ignores case and spaces (`line chart` finds
    /// `LineChart`) and covers title, keywords, simple class name and category titles.
    ///
    /// @param query the search text, may be `null` or blank
    /// @return `true` if the query is `null` or blank, or if any of the searched texts contains it
    public boolean matches(final String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        final var searched = normalize(query);
        return normalize(this.title).contains(searched)
                || normalize(simpleClassName()).contains(searched)
                || this.keywords.stream().anyMatch(keyword -> normalize(keyword).contains(searched))
                || this.categories.stream().anyMatch(category -> normalize(category.getTitle()).contains(searched));
    }

    private static String normalize(final String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }
}
