import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/// Generates the application icon of the JavaFX Gallery: a blue rounded square with a 2 × 2 grid of tiles, the
/// top left one highlighted in yellow.
///
/// Run from the project root with JDK 27: `java tools/IconGenerator.java`. It overwrites the window icons
/// (`app-<size>.png` in the resources) and the jpackage icons in `src/packaging` (Windows `.ico`, Linux `.png`,
/// macOS `.icns`). Every size is drawn separately at its own resolution.
public final class IconGenerator {

    private static final Path WINDOW_ICONS = Path.of("src/main/resources/name/ulbricht/javafx/gallery/icons");
    private static final Path WINDOWS_ICON = Path.of("src/packaging/windows/javafx-gallery.ico");
    private static final Path LINUX_ICON = Path.of("src/packaging/linux/javafx-gallery.png");
    private static final Path MACOS_ICON = Path.of("src/packaging/macos/javafx-gallery.icns");

    private static final int[] WINDOW_SIZES = {16, 20, 24, 32, 40, 48, 64, 128, 256};
    private static final int[] ICO_SIZES = {16, 20, 24, 32, 40, 48, 64, 256};
    private static final int LINUX_SIZE = 256;
    private static final int[] ICNS_SIZES = {16, 32, 64, 128, 256, 512, 1024};
    private static final String[] ICNS_TYPES = {"icp4", "icp5", "icp6", "ic07", "ic08", "ic09", "ic10"};

    private static final Color BACKGROUND_TOP = new Color(0x4BA3F0);
    private static final Color BACKGROUND_BOTTOM = new Color(0x1E5FAE);
    private static final Color TILE = new Color(0xEFF5FB);
    private static final Color HIGHLIGHT = new Color(0xFFD36B);

    private IconGenerator() {
    }

    /// Writes all icon files.
    ///
    /// @param args not used
    /// @throws IOException if a file cannot be written
    public static void main(final String[] args) throws IOException {
        Files.createDirectories(WINDOW_ICONS);
        for (final var size : WINDOW_SIZES) {
            writePng(WINDOW_ICONS.resolve("app-" + size + ".png"), size);
        }
        writeIco(WINDOWS_ICON, ICO_SIZES);
        writePng(LINUX_ICON, LINUX_SIZE);
        writeIcns(MACOS_ICON);
    }

    /// Draws the motif: a rounded square with a diagonal blue gradient and four rounded tiles. The tile grid is
    /// aligned to whole pixels so that the small sizes stay sharp.
    ///
    /// @param g the graphics to draw on, with a transparent background
    /// @param size the width and height of the icon in pixels
    private static void draw(final Graphics2D g, final int size) {
        g.setPaint(new GradientPaint(0, 0, BACKGROUND_TOP, size, size, BACKGROUND_BOTTOM));
        final var corner = size * 0.35;
        g.fill(new RoundRectangle2D.Double(0, 0, size, size, corner, corner));

        final var tile = Math.round(size * 0.258);
        var gap = Math.max(1, Math.round(size * 0.082));
        if ((size - 2 * tile - gap) % 2 != 0) {
            gap++;
        }
        final var origin = (size - 2 * tile - gap) / 2;
        final var tileCorner = Math.max(1.5, tile * 0.24);
        for (var row = 0; row < 2; row++) {
            for (var column = 0; column < 2; column++) {
                g.setColor(row == 0 && column == 0 ? HIGHLIGHT : TILE);
                g.fill(new RoundRectangle2D.Double(origin + column * (tile + gap), origin + row * (tile + gap), tile,
                        tile, tileCorner, tileCorner));
            }
        }
    }

    private static byte[] render(final int size) throws IOException {
        final var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        final var g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            draw(g, size);
        } finally {
            g.dispose();
        }
        final var bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        return bytes.toByteArray();
    }

    private static void writePng(final Path file, final int size) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.write(file, render(size));
    }

    /// Writes a Windows ICO file whose entries are PNG images (supported since Windows Vista).
    private static void writeIco(final Path file, final int... sizes) throws IOException {
        final var pngs = new byte[sizes.length][];
        var total = 6 + 16 * sizes.length;
        for (var i = 0; i < sizes.length; i++) {
            pngs[i] = render(sizes[i]);
            total += pngs[i].length;
        }
        final var buffer = ByteBuffer.allocate(total).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort((short) 0).putShort((short) 1).putShort((short) sizes.length);
        var offset = 6 + 16 * sizes.length;
        for (var i = 0; i < sizes.length; i++) {
            final var dimension = (byte) (sizes[i] >= 256 ? 0 : sizes[i]);
            buffer.put(dimension).put(dimension).put((byte) 0).put((byte) 0);
            buffer.putShort((short) 1).putShort((short) 32);
            buffer.putInt(pngs[i].length).putInt(offset);
            offset += pngs[i].length;
        }
        for (final var png : pngs) {
            buffer.put(png);
        }
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.write(file, buffer.array());
    }

    /// Writes a macOS ICNS file whose entries are PNG images.
    private static void writeIcns(final Path file) throws IOException {
        final var entries = new ByteArrayOutputStream();
        for (var i = 0; i < ICNS_SIZES.length; i++) {
            final var png = render(ICNS_SIZES[i]);
            entries.write(ICNS_TYPES[i].getBytes(StandardCharsets.US_ASCII));
            entries.write(ByteBuffer.allocate(4).putInt(8 + png.length).array());
            entries.write(png);
        }
        final var icns = new ByteArrayOutputStream();
        icns.write("icns".getBytes(StandardCharsets.US_ASCII));
        icns.write(ByteBuffer.allocate(4).putInt(8 + entries.size()).array());
        entries.writeTo(icns);
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.write(file, icns.toByteArray());
    }
}
