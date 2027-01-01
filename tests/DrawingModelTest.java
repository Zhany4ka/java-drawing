import java.awt.Color;

/** Plain-JVM tests for {@link DrawingModel}; no JUnit or display required. */
public final class DrawingModelTest {
    private static int checks;

    private DrawingModelTest() {
    }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }

    public static void expectThrows(
        Class<? extends Throwable> expected,
        Runnable action,
        String message
    ) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (expected.isInstance(thrown)) {
                checks++;
                return;
            }
            throw new AssertionError(message + " (got " + thrown + ")", thrown);
        }
        throw new AssertionError(message + " (no exception thrown)");
    }

    public static int run() {
        checks = 0;
        testDefaults();
        testRadiusValidation();
        testColorValidation();
        testStrokeLifecycle();
        testSettingsAreCapturedAtStrokeStart();
        testUndo();
        testUndoActiveStroke();
        testRedo();
        testNewStrokeClearsRedo();
        testClearClearsRedo();
        testClear();
        testStrokeListIsUnmodifiable();
        return checks;
    }

    private static void testDefaults() {
        DrawingModel model = new DrawingModel();
        check(model.getBrushRadius() == DrawingModel.DEFAULT_RADIUS, "default radius");
        check(Color.RED.equals(model.getBrushColor()), "default colour");
        check(model.getStrokeCount() == 0, "starts empty");
        check(!model.isDrawing(), "not drawing initially");
        check(!model.canUndo(), "cannot undo initially");
        check(!model.canRedo(), "cannot redo initially");
    }

    private static void testRadiusValidation() {
        DrawingModel model = new DrawingModel();
        model.setBrushRadius(DrawingModel.MIN_RADIUS);
        check(model.getBrushRadius() == DrawingModel.MIN_RADIUS, "accepts min radius");
        model.setBrushRadius(DrawingModel.MAX_RADIUS);
        check(model.getBrushRadius() == DrawingModel.MAX_RADIUS, "accepts max radius");
        expectThrows(IllegalArgumentException.class, () -> model.setBrushRadius(0), "rejects 0");
        expectThrows(
            IllegalArgumentException.class,
            () -> model.setBrushRadius(DrawingModel.MAX_RADIUS + 1),
            "rejects too large radius"
        );
    }

    private static void testColorValidation() {
        DrawingModel model = new DrawingModel();
        model.setBrushColor(Color.BLUE);
        check(Color.BLUE.equals(model.getBrushColor()), "colour is updated");
        expectThrows(
            NullPointerException.class,
            () -> model.setBrushColor(null),
            "rejects null colour"
        );
    }

    private static void testStrokeLifecycle() {
        DrawingModel model = new DrawingModel();
        model.setBrushRadius(8);
        model.setBrushColor(Color.GREEN);
        BrushStroke stroke = model.beginStroke(10, 20);
        check(model.isDrawing(), "drawing after begin");
        check(model.getStrokeCount() == 1, "stroke added");
        check(stroke.getStartX() == 10 && stroke.getStartY() == 20, "start point");
        check(stroke.getRadius() == 8 && Color.GREEN.equals(stroke.getColor()), "brush applied");
        check(stroke.getPointCount() == 1, "one point after begin");
        model.extendStroke(15, 25);
        model.extendStroke(20, 30);
        check(stroke.getPointCount() == 3, "points appended");
        model.endStroke();
        check(!model.isDrawing(), "stopped after end");
        model.extendStroke(99, 99);
        check(stroke.getPointCount() == 3, "extend after end is ignored");
    }

    private static void testSettingsAreCapturedAtStrokeStart() {
        DrawingModel model = new DrawingModel();
        model.setBrushRadius(3);
        model.setBrushColor(Color.RED);
        BrushStroke first = model.beginStroke(0, 0);
        model.endStroke();
        model.setBrushRadius(9);
        model.setBrushColor(Color.BLUE);
        BrushStroke second = model.beginStroke(5, 5);
        check(first.getRadius() == 3, "existing stroke keeps radius");
        check(Color.RED.equals(first.getColor()), "existing stroke keeps colour");
        check(second.getRadius() == 9, "new stroke uses new radius");
        check(Color.BLUE.equals(second.getColor()), "new stroke uses new colour");
    }

    private static void testUndo() {
        DrawingModel model = new DrawingModel();
        check(!model.undo(), "undo on empty returns false");
        model.beginStroke(1, 1);
        model.endStroke();
        model.beginStroke(2, 2);
        model.endStroke();
        check(model.canUndo(), "can undo with strokes");
        check(model.undo(), "first undo succeeds");
        check(model.getStrokeCount() == 1, "one stroke remains");
        check(model.canRedo(), "undo made a stroke available for redo");
        check(model.undo(), "second undo succeeds");
        check(model.getStrokeCount() == 0, "empty after undoing all");
        check(!model.canUndo(), "nothing left to undo");
    }

    private static void testUndoActiveStroke() {
        DrawingModel model = new DrawingModel();
        model.beginStroke(1, 1);
        check(model.isDrawing(), "active before undo");
        model.undo();
        check(!model.isDrawing(), "undo clears active stroke");
        model.extendStroke(5, 5);
        check(model.getStrokeCount() == 0, "no stroke resurrected");
    }

    private static void testRedo() {
        DrawingModel model = new DrawingModel();
        check(!model.redo(), "redo on empty returns false");
        BrushStroke first = model.beginStroke(1, 1);
        model.endStroke();
        BrushStroke second = model.beginStroke(2, 2);
        model.endStroke();

        model.undo();
        model.undo();
        check(model.getStrokeCount() == 0, "both strokes undone");
        check(model.canRedo(), "redo stack has two strokes");
        check(model.redo(), "first redo succeeds");
        check(model.getStrokeCount() == 1, "one stroke restored");
        check(model.getStrokes().get(0) == first, "original order restored");
        check(model.redo(), "second redo succeeds");
        check(model.getStrokeCount() == 2, "both strokes restored");
        check(model.getStrokes().get(1) == second, "second stroke restored in order");
        check(!model.canRedo(), "redo stack is empty");
        check(!model.redo(), "extra redo returns false");
    }

    private static void testNewStrokeClearsRedo() {
        DrawingModel model = new DrawingModel();
        model.beginStroke(1, 1);
        model.endStroke();
        model.undo();
        check(model.canRedo(), "redo available after undo");
        model.beginStroke(5, 5);
        check(!model.canRedo(), "new stroke discards redo history");
        check(!model.redo(), "redo is a no-op after a new stroke");
        check(model.getStrokeCount() == 1, "only the new stroke remains");
    }

    private static void testClearClearsRedo() {
        DrawingModel model = new DrawingModel();
        model.beginStroke(1, 1);
        model.endStroke();
        model.undo();
        model.clear();
        check(!model.canRedo(), "clear discards redo history");
        check(!model.redo(), "redo after clear is a no-op");
    }

    private static void testClear() {
        DrawingModel model = new DrawingModel();
        model.beginStroke(1, 1);
        model.extendStroke(2, 2);
        model.beginStroke(3, 3); // implicitly ends the previous stroke
        model.clear();
        check(model.getStrokeCount() == 0, "clear removes strokes");
        check(!model.isDrawing(), "clear ends active stroke");
        check(!model.canUndo(), "nothing to undo after clear");
    }

    private static void testStrokeListIsUnmodifiable() {
        DrawingModel model = new DrawingModel();
        model.beginStroke(1, 1);
        expectThrows(
            UnsupportedOperationException.class,
            () -> model.getStrokes().clear(),
            "stroke list is read-only"
        );
    }

    public static void main(String[] args) {
        int passed = run();
        System.out.println("DrawingModelTest: " + passed + " checks passed");
    }
}
