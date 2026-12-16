package name.ulbricht.javafx.gallery.shell;

import name.ulbricht.javafx.gallery.catalog.Category;
import name.ulbricht.javafx.gallery.catalog.GalleryCatalog;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// Checks that the keys stored in the settings lead back to their destinations.
class DestinationTest {

    static Stream<Destination> destinations() {
        return Stream.of(
                Stream.of(new Destination.Home(), new Destination.Settings()),
                Stream.of(Category.values()).map(Destination.CategoryOverview::new),
                GalleryCatalog.all().stream().map(Destination.Demo::new)).flatMap(stream -> stream);
    }

    @ParameterizedTest
    @MethodSource("destinations")
    void keyLeadsBackToTheDestination(final Destination destination) {
        assertEquals(Optional.of(destination), Destination.fromKey(destination.key()));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "unknown", "page:", "page:unknown", "category:", "category:UNKNOWN"})
    void unknownKeyHasNoDestination(final String key) {
        assertEquals(Optional.empty(), Destination.fromKey(key));
    }
}
