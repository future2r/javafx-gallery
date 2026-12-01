package name.ulbricht.javafx.gallery.shell;

import name.ulbricht.javafx.gallery.catalog.Category;
import name.ulbricht.javafx.gallery.catalog.ControlPage;
import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;

import java.util.Objects;
import java.util.Optional;

/// A navigation target of the gallery shell.
public sealed interface Destination {

    /// Returns the stable key of the destination, used to persist the last visited destination.
    ///
    /// @return the key, e.g. `page:button`
    String key();

    /// Returns the display title, e.g. for the navigation tree.
    ///
    /// @return the title
    String title();

    /// The start page with tiles for all categories and controls.
    record Home() implements Destination {
        @Override
        public String key() {
            return "home";
        }

        @Override
        public String title() {
            return "Home";
        }
    }

    /// The settings page.
    record Settings() implements Destination {
        @Override
        public String key() {
            return "settings";
        }

        @Override
        public String title() {
            return "Settings";
        }
    }

    /// The tile overview of a category.
    ///
    /// @param category the category to show
    record CategoryOverview(Category category) implements Destination {
        /// Checks that the category is not `null`.
        public CategoryOverview {
            Objects.requireNonNull(category);
        }

        @Override
        public String key() {
            return "category:" + this.category.name();
        }

        @Override
        public String title() {
            return this.category.getTitle();
        }
    }

    /// A control demo page.
    ///
    /// @param page the catalog entry of the page to show
    record Demo(ControlPage page) implements Destination {
        /// Checks that the page is not `null`.
        public Demo {
            Objects.requireNonNull(page);
        }

        @Override
        public String key() {
            return "page:" + this.page.id();
        }

        @Override
        public String title() {
            return this.page.title();
        }
    }

    /// Resolves a key created by [#key()].
    ///
    /// @param key the key, may be `null`
    /// @return the destination, or empty if the key is `null` or unknown
    static Optional<Destination> fromKey(final String key) {
        if (key == null) {
            return Optional.empty();
        }
        if (key.equals("home")) {
            return Optional.of(new Home());
        }
        if (key.equals("settings")) {
            return Optional.of(new Settings());
        }
        if (key.startsWith("category:")) {
            try {
                return Optional.of(new CategoryOverview(Category.valueOf(key.substring("category:".length()))));
            } catch (IllegalArgumentException _) {
                return Optional.empty();
            }
        }
        if (key.startsWith("page:")) {
            return GalleryCatalog.byId(key.substring("page:".length())).map(Demo::new);
        }
        return Optional.empty();
    }
}
