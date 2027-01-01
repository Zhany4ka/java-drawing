import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import javax.imageio.ImageIO;

/** Renders a {@link DrawingModel} into an image or PNG file. */
public final class DrawingExporter {
    public static final Color DEFAULT_BACKGROUND = Color.WHITE;

    private DrawingExporter() {
    }

    public static BufferedImage render(DrawingModel model, int width, int height) {
        return render(model, width, height, DEFAULT_BACKGROUND);
    }

    public static BufferedImage render(
        DrawingModel model, int width, int height, Color background
    ) {
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(background, "background");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Image dimensions must be positive");
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D canvas = image.createGraphics();
        try {
            canvas.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON
            );
            canvas.setColor(background);
            canvas.fillRect(0, 0, width, height);
            StrokeRenderer.paint(canvas, model);
        } finally {
            canvas.dispose();
        }
        return image;
    }

    /** Writes the drawing as a PNG file; throws if the file cannot be written. */
    public static void writePng(DrawingModel model, File file, int width, int height)
        throws IOException {
        Objects.requireNonNull(file, "file");
        BufferedImage image = render(model, width, height);
        if (!ImageIO.write(image, "png", file)) {
            throw new IOException("No PNG image writer is available");
        }
    }

    /** Returns the file unchanged when it already ends with .png, otherwise adds the suffix. */
    public static File withPngExtension(File file) {
        Objects.requireNonNull(file, "file");
        String name = file.getName();
        if (name.toLowerCase(Locale.ROOT).endsWith(".png")) {
            return file;
        }
        return new File(file.getParentFile(), name + ".png");
    }
}
