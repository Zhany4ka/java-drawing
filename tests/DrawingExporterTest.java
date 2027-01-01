import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.imageio.ImageIO;

/** Headless tests for {@link DrawingExporter}. */
public final class DrawingExporterTest {
    private DrawingExporterTest() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectThrows(
        Class<? extends Throwable> expected, Runnable action, String message
    ) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (expected.isInstance(thrown)) {
                return;
            }
            throw new AssertionError(message + " (got " + thrown + ")", thrown);
        }
        throw new AssertionError(message + " (no exception thrown)");
    }

    public static int run() {
        return testInvalidArguments()
            + testBlankImage()
            + testStrokeRendering()
            + testCustomBackground()
            + testLaterStrokePaintsOnTop()
            + testOutOfBoundsStrokeIsSafe()
            + testWritesPng()
            + testPngExtension();
    }

    private static int testInvalidArguments() {
        DrawingModel model = new DrawingModel();
        expectThrows(
            IllegalArgumentException.class,
            () -> DrawingExporter.render(model, 0, 10),
            "zero width rejected"
        );
        expectThrows(
            IllegalArgumentException.class,
            () -> DrawingExporter.render(model, 10, -1),
            "negative height rejected"
        );
        expectThrows(
            NullPointerException.class,
            () -> DrawingExporter.render(null, 10, 10),
            "null model rejected"
        );
        expectThrows(
            NullPointerException.class,
            () -> DrawingExporter.render(model, 10, 10, null),
            "null background rejected"
        );
        return 4;
    }

    private static int testBlankImage() {
        DrawingModel model = new DrawingModel();
        BufferedImage image = DrawingExporter.render(model, 40, 30);
        check(image.getWidth() == 40 && image.getHeight() == 30, "image size matches request");
        Color pixel = new Color(image.getRGB(10, 10));
        check(pixel.getRed() > 240 && pixel.getBlue() > 240, "blank image has white background");
        return 2;
    }

    private static int testStrokeRendering() {
        DrawingModel model = new DrawingModel();
        model.setBrushColor(Color.RED);
        model.setBrushRadius(6);
        model.beginStroke(20, 20);
        model.extendStroke(30, 20);
        model.endStroke();

        BufferedImage image = DrawingExporter.render(model, 50, 50);
        Color center = new Color(image.getRGB(20, 20));
        check(center.getRed() > 200 && center.getGreen() < 60, "stroke start is red");
        Color far = new Color(image.getRGB(45, 45));
        check(far.getRed() > 240 && far.getGreen() > 240, "far corner stays white");
        return 2;
    }

    private static int testCustomBackground() {
        DrawingModel model = new DrawingModel();
        BufferedImage image = DrawingExporter.render(model, 20, 20, Color.BLACK);
        Color pixel = new Color(image.getRGB(5, 5));
        check(pixel.getRed() < 10 && pixel.getGreen() < 10 && pixel.getBlue() < 10, "black background");
        return 1;
    }

    private static int testLaterStrokePaintsOnTop() {
        DrawingModel model = new DrawingModel();
        model.setBrushRadius(8);
        model.setBrushColor(Color.RED);
        model.beginStroke(25, 25);
        model.endStroke();
        model.setBrushColor(Color.BLUE);
        model.beginStroke(25, 25);
        model.endStroke();

        BufferedImage image = DrawingExporter.render(model, 50, 50);
        Color center = new Color(image.getRGB(25, 25));
        check(center.getBlue() > 200 && center.getRed() < 60, "last stroke is visible on top");
        return 1;
    }

    private static int testOutOfBoundsStrokeIsSafe() {
        DrawingModel model = new DrawingModel();
        model.beginStroke(500, 500);
        model.extendStroke(600, 600);
        model.endStroke();
        BufferedImage image = DrawingExporter.render(model, 20, 20);
        Color pixel = new Color(image.getRGB(10, 10));
        check(pixel.getRed() > 240 && pixel.getGreen() > 240, "off-canvas strokes do not corrupt image");
        return 1;
    }

    private static int testWritesPng() {
        DrawingModel model = new DrawingModel();
        model.setBrushColor(Color.GREEN);
        model.beginStroke(10, 10);
        model.endStroke();
        File file;
        try {
            file = Files.createTempFile("drawing-export-", ".png").toFile();
            file.deleteOnExit();
            DrawingExporter.writePng(model, file, 32, 32);
            byte[] header = Files.readAllBytes(file.toPath());
            check(header.length > 8, "png file is not empty");
            check(
                (header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47,
                "png signature"
            );
            BufferedImage loaded = ImageIO.read(file);
            check(loaded != null && loaded.getWidth() == 32 && loaded.getHeight() == 32, "reload dimensions");
            Color center = new Color(loaded.getRGB(10, 10));
            check(center.getGreen() > 150 && center.getRed() < 80, "reloaded stroke is green");
        } catch (IOException error) {
            throw new AssertionError("Could not write or read test PNG", error);
        } finally {
            // temp file removed on exit; nothing else to clean
        }
        return 5;
    }

    private static int testPngExtension() {
        File kept = DrawingExporter.withPngExtension(new File("drawing.png"));
        check(kept.getName().equals("drawing.png"), "existing png suffix kept");
        File upper = DrawingExporter.withPngExtension(new File("drawing.PNG"));
        check(upper.getName().equals("drawing.PNG"), "case-insensitive suffix kept");
        File added = DrawingExporter.withPngExtension(new File("drawing"));
        check(added.getName().equals("drawing.png"), "missing suffix added");
        return 3;
    }

    public static void main(String[] args) {
        int passed = run();
        System.out.println("DrawingExporterTest: " + passed + " checks passed");
    }
}
