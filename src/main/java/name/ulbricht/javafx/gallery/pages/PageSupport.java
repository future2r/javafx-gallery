package name.ulbricht.javafx.gallery.pages;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.util.Locale;

/// Helpers shared by the demo pages of several categories.
public final class PageSupport {

    private static final String[] ALT_CLASSES = {"", "alt-1", "alt-2", "alt-3"};

    private PageSupport() {
    }

    /// Creates a colored box (style class `demo-box`) that stands for any child node in the layout examples.
    ///
    /// @param text  the text of the box
    /// @param index the position of the box; consecutive boxes get different colors
    /// @return the box
    public static Label demoBox(final String text, final int index) {
        final var box = new Label(text);
        box.getStyleClass().add("demo-box");
        final var alt = ALT_CLASSES[index % ALT_CLASSES.length];
        if (!alt.isEmpty()) {
            box.getStyleClass().add(alt);
        }
        return box;
    }

    /// Creates a line icon in the text color, for menu items and toolbar buttons.
    ///
    /// @param content SVG path data of the icon
    /// @return the icon
    public static Node lineIcon(final String content) {
        final var path = new SVGPath();
        path.setContent(content);
        path.setStyle("-fx-fill: transparent; -fx-stroke: -fx-text-base-color; -fx-stroke-width: 1.2;");
        return path;
    }

    /// Expands or collapses a tree item and all its descendants.
    ///
    /// @param item     the topmost item
    /// @param expanded whether to expand or to collapse
    public static void setExpanded(final TreeItem<?> item, final boolean expanded) {
        if (!item.isLeaf()) {
            item.setExpanded(expanded);
            for (final var child : item.getChildren()) {
                setExpanded(child, expanded);
            }
        }
    }

    /// Formats a color for CSS, ignoring its opacity.
    ///
    /// @param color the color
    /// @return the color as `#rrggbb`
    public static String toWeb(final Color color) {
        return String.format(Locale.ROOT, "#%02x%02x%02x", Math.round(color.getRed() * 255),
                Math.round(color.getGreen() * 255), Math.round(color.getBlue() * 255));
    }
}
