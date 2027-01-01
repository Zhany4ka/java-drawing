import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/** Headless checks for panel wiring and painting. */
public final class DrawPanelTest {
    private DrawPanelTest() {
    }

    public static int run() {
        return testNullModelRejected()
            + testMouseDrawingWiring()
            + testRightButtonIgnored()
            + testPaintDrawsBackgroundAndStroke();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static int testNullModelRejected() {
        try {
            new Draw(null);
        } catch (NullPointerException expected) {
            return 1;
        }
        throw new AssertionError("Draw(null) should be rejected");
    }

    private static MouseEvent mouseEvent(Draw panel, int id, int x, int y, int button) {
        int modifiers;
        if (button == MouseEvent.BUTTON1) {
            modifiers = InputEvent.BUTTON1_DOWN_MASK;
        } else if (button == MouseEvent.BUTTON3) {
            modifiers = InputEvent.BUTTON3_DOWN_MASK;
        } else {
            modifiers = 0;
        }
        return new MouseEvent(panel, id, System.currentTimeMillis(), modifiers, x, y, 1, false, button);
    }

    private static int testMouseDrawingWiring() {
        DrawingModel model = new DrawingModel();
        Draw panel = new Draw(model);
        panel.setSize(200, 200);
        panel.dispatchEvent(mouseEvent(panel, MouseEvent.MOUSE_PRESSED, 10, 10, MouseEvent.BUTTON1));
        panel.dispatchEvent(mouseEvent(panel, MouseEvent.MOUSE_DRAGGED, 20, 25, MouseEvent.BUTTON1));
        panel.dispatchEvent(mouseEvent(panel, MouseEvent.MOUSE_RELEASED, 20, 25, MouseEvent.BUTTON1));
        check(model.getStrokeCount() == 1, "left press creates one stroke");
        check(model.getStrokes().get(0).getPointCount() == 2, "drag adds a point");
        check(!model.isDrawing(), "release ends the stroke");
        return 3;
    }

    private static int testRightButtonIgnored() {
        DrawingModel model = new DrawingModel();
        Draw panel = new Draw(model);
        panel.setSize(200, 200);
        panel.dispatchEvent(mouseEvent(panel, MouseEvent.MOUSE_PRESSED, 10, 10, MouseEvent.BUTTON3));
        panel.dispatchEvent(mouseEvent(panel, MouseEvent.MOUSE_DRAGGED, 20, 25, MouseEvent.BUTTON3));
        check(model.getStrokeCount() == 0, "right button does not draw");
        return 1;
    }

    private static int testPaintDrawsBackgroundAndStroke() {
        DrawingModel model = new DrawingModel();
        model.setBrushColor(Color.RED);
        model.setBrushRadius(5);
        model.beginStroke(50, 50);
        model.endStroke();
        Draw panel = new Draw(model);
        panel.setSize(100, 100);

        BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            panel.paint(graphics);
        } finally {
            graphics.dispose();
        }

        Color background = new Color(image.getRGB(5, 5), true);
        check(background.getRed() > 240 && background.getGreen() > 240, "background is white");
        Color stroke = new Color(image.getRGB(50, 50), true);
        check(stroke.getRed() > 200 && stroke.getGreen() < 60, "stroke is red at its centre");
        return 2;
    }

    public static void main(String[] args) {
        int passed = run();
        System.out.println("DrawPanelTest: " + passed + " checks passed");
    }
}
