import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/** Headless checks for toolbar action keys and keyboard bindings. */
public final class ShortcutTest {
    private ShortcutTest() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static int run() {
        return testUndoRedoActions()
            + testKeyBindings()
            + testSaveActionExists();
    }

    private static int testUndoRedoActions() {
        DrawingModel model = new DrawingModel();
        Draw panel = new Draw(model);
        model.beginStroke(1, 1);
        model.endStroke();
        check(model.getStrokeCount() == 1, "stroke added");

        Action undo = panel.getActionMap().get(Draw.UNDO_ACTION);
        Action redo = panel.getActionMap().get(Draw.REDO_ACTION);
        check(undo != null, "undo action registered");
        check(redo != null, "redo action registered");

        undo.actionPerformed(new ActionEvent(panel, ActionEvent.ACTION_PERFORMED, "undo"));
        check(model.getStrokeCount() == 0, "undo action removes stroke");
        redo.actionPerformed(new ActionEvent(panel, ActionEvent.ACTION_PERFORMED, "redo"));
        check(model.getStrokeCount() == 1, "redo action restores stroke");
        return 4;
    }

    private static int testKeyBindings() {
        Draw panel = new Draw(new DrawingModel());
        KeyStroke ctrlZ = KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK);
        KeyStroke ctrlY = KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK);
        KeyStroke ctrlShiftZ = KeyStroke.getKeyStroke(
            KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK
        );
        KeyStroke ctrlS = KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK);
        check(
            Draw.UNDO_ACTION.equals(
                panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(ctrlZ)
            ),
            "Ctrl+Z maps to undo"
        );
        check(
            Draw.REDO_ACTION.equals(
                panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(ctrlY)
            ),
            "Ctrl+Y maps to redo"
        );
        check(
            Draw.REDO_ACTION.equals(
                panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(ctrlShiftZ)
            ),
            "Ctrl+Shift+Z maps to redo"
        );
        check(
            Draw.SAVE_ACTION.equals(
                panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(ctrlS)
            ),
            "Ctrl+S maps to save"
        );
        return 4;
    }

    private static int testSaveActionExists() {
        Draw panel = new Draw(new DrawingModel());
        check(panel.getActionMap().get(Draw.SAVE_ACTION) != null, "save action registered");
        return 1;
    }

    public static void main(String[] args) {
        int passed = run();
        System.out.println("ShortcutTest: " + passed + " checks passed");
    }
}
