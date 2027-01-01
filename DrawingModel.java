import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Swing-free drawing state: the ordered list of brush strokes plus the current
 * brush settings. Keeping this separate from the panel makes drawing operations
 * testable in a headless JVM.
 */
public final class DrawingModel {
    public static final int MIN_RADIUS = 1;
    public static final int MAX_RADIUS = 50;
    public static final int DEFAULT_RADIUS = 5;

    private final List<BrushStroke> strokes = new ArrayList<>();
    private final List<BrushStroke> redoStack = new ArrayList<>();
    private BrushStroke activeStroke;
    private int brushRadius = DEFAULT_RADIUS;
    private Color brushColor = Color.RED;

    public int getBrushRadius() {
        return brushRadius;
    }

    public void setBrushRadius(int radius) {
        if (radius < MIN_RADIUS || radius > MAX_RADIUS) {
            throw new IllegalArgumentException(
                "Brush radius must be between " + MIN_RADIUS + " and " + MAX_RADIUS
            );
        }
        this.brushRadius = radius;
    }

    public Color getBrushColor() {
        return brushColor;
    }

    public void setBrushColor(Color color) {
        this.brushColor = Objects.requireNonNull(color, "color");
    }

    /** Starts a new stroke at the given point using the current brush settings. */
    public BrushStroke beginStroke(int x, int y) {
        if (activeStroke != null) {
            endStroke();
        }
        redoStack.clear();
        activeStroke = new BrushStroke(x, y, brushRadius, brushColor);
        strokes.add(activeStroke);
        return activeStroke;
    }

    /** Adds a point to the active stroke; does nothing when no stroke is active. */
    public void extendStroke(int x, int y) {
        if (activeStroke != null) {
            activeStroke.addPoint(x, y);
        }
    }

    /** Finishes the current stroke, if any. */
    public void endStroke() {
        activeStroke = null;
    }

    public boolean isDrawing() {
        return activeStroke != null;
    }

    public List<BrushStroke> getStrokes() {
        return Collections.unmodifiableList(strokes);
    }

    public int getStrokeCount() {
        return strokes.size();
    }

    public boolean canUndo() {
        return !strokes.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /** Removes the most recent stroke and returns whether one was removed. */
    public boolean undo() {
        if (strokes.isEmpty()) {
            return false;
        }
        BrushStroke removed = strokes.remove(strokes.size() - 1);
        redoStack.add(removed);
        if (removed == activeStroke) {
            activeStroke = null;
        }
        return true;
    }

    /** Restores the most recently undone stroke and returns whether one was restored. */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        strokes.add(redoStack.remove(redoStack.size() - 1));
        return true;
    }

    /** Removes every stroke and forgets the active one. */
    public void clear() {
        strokes.clear();
        redoStack.clear();
        activeStroke = null;
    }
}
