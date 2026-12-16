package name.ulbricht.javafx.gallery;

import javafx.scene.image.WritableImage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/// Writes rendered images to PNG files.
final class PngFiles {

    private PngFiles() {
    }

    /// Writes an opaque image and creates the missing directories.
    ///
    /// @param image the image
    /// @param file the PNG file
    /// @throws IOException if the file cannot be written
    static void write(final WritableImage image, final Path file) throws IOException {
        final var width = (int) image.getWidth();
        final var height = (int) image.getHeight();
        final var buffered = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final var reader = image.getPixelReader();
        for (var y = 0; y < height; y++) {
            for (var x = 0; x < width; x++) {
                buffered.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        Files.createDirectories(file.getParent());
        ImageIO.write(buffered, "png", file.toFile());
    }
}
