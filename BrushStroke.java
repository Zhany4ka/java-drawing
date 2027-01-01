import java.awt.Color;
import java.awt.geom.Path2D;
import java.util.Objects;

/**
 * One continuous brush stroke: a start point, a colour, a radius and the path
 * traced while the pointer was dragged.
 */
public final class BrushStroke {
    private final int startX;
    private final int startY;
    private final int radius;
    private final Color color;
    private final Path2D.Double path = new Path2D.Double();
    private int pointCount = 1;

    public BrushStroke(int startX, int startY, int radius, Color color) {
        if (radius < 1) {
            throw new IllegalArgumentException("Brush radius must be positive");
        }
        this.startX = startX;
        this.startY = startY;
        this.radius = radius;
        this.color = Objects.requireNonNull(color, "color");
        path.moveTo(startX, startY);
    }

    /** Extends the stroke to another pointer position. */
    public void addPoint(int x, int y) {
        path.lineTo(x, y);
        pointCount++;
    }

    public int getStartX() {
        return startX;
    }

    public int getStartY() {
        return startY;
    }

    public int getRadius() {
        return radius;
    }

    public Color getColor() {
        return color;
    }

    public Path2D getPath() {
        return path;
    }

    /** Number of points in the path, including the initial press point. */
    public int getPointCount() {
        return pointCount;
    }
}
