import java.awt.Color;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;

/** Headless tests for {@link BrushStroke}. */
public final class BrushStrokeTest {
    private BrushStrokeTest() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static int run() {
        return testConstructorValidation()
            + testGetters()
            + testPointsUpdateCurrentPathPosition()
            + testStrokesAreIndependent();
    }

    private static int testConstructorValidation() {
        try {
            new BrushStroke(0, 0, 0, Color.RED);
        } catch (IllegalArgumentException expected) {
            // good
        } catch (Throwable other) {
            throw new AssertionError("expected IllegalArgumentException", other);
        }
        try {
            new BrushStroke(0, 0, -3, Color.RED);
            throw new AssertionError("negative radius should be rejected");
        } catch (IllegalArgumentException expected) {
            // good
        }
        try {
            new BrushStroke(0, 0, 2, null);
            throw new AssertionError("null colour should be rejected");
        } catch (NullPointerException expected) {
            // good
        }
        return 3;
    }

    private static int testGetters() {
        BrushStroke stroke = new BrushStroke(4, 5, 7, Color.BLUE);
        check(stroke.getStartX() == 4, "startX");
        check(stroke.getStartY() == 5, "startY");
        check(stroke.getRadius() == 7, "radius");
        check(Color.BLUE.equals(stroke.getColor()), "colour");
        check(stroke.getPointCount() == 1, "initial point count");
        return 5;
    }

    private static int testPointsUpdateCurrentPathPosition() {
        BrushStroke stroke = new BrushStroke(1, 2, 3, Color.RED);
        stroke.addPoint(10, 20);
        stroke.addPoint(30, 40);
        check(stroke.getPointCount() == 3, "point count after two points");
        Point2D current = stroke.getPath().getCurrentPoint();
        check(current != null && current.getX() == 30 && current.getY() == 40, "current point");
        PathIterator iterator = stroke.getPath().getPathIterator(null);
        double[] coords = new double[6];
        int segments = 0;
        while (!iterator.isDone()) {
            iterator.next();
            iterator.currentSegment(coords);
            segments++;
        }
        check(segments == 3, "path has moveTo plus two lineTo segments");
        return 3;
    }

    private static int testStrokesAreIndependent() {
        BrushStroke first = new BrushStroke(0, 0, 1, Color.RED);
        BrushStroke second = new BrushStroke(5, 5, 1, Color.GREEN);
        first.addPoint(1, 1);
        check(first.getPointCount() == 2, "first stroke has two points");
        check(second.getPointCount() == 1, "second stroke keeps its own count");
        check(second.getStartX() == 5 && second.getStartY() == 5, "second start point");
        return 3;
    }

    public static void main(String[] args) {
        int passed = run();
        System.out.println("BrushStrokeTest: " + passed + " checks passed");
    }
}
