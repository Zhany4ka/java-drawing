import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.util.Objects;

/** Draws model strokes onto any Graphics2D surface (the panel or an exported image). */
public final class StrokeRenderer {
    private StrokeRenderer() {
    }

    public static void paint(Graphics2D canvas, DrawingModel model) {
        Objects.requireNonNull(canvas, "canvas");
        Objects.requireNonNull(model, "model");
        for (BrushStroke stroke : model.getStrokes()) {
            canvas.setColor(stroke.getColor());
            canvas.setStroke(new BasicStroke(
                stroke.getRadius() * 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND
            ));
            canvas.fill(new Ellipse2D.Double(
                stroke.getStartX() - stroke.getRadius(), stroke.getStartY() - stroke.getRadius(),
                stroke.getRadius() * 2, stroke.getRadius() * 2
            ));
            canvas.draw(stroke.getPath());
        }
    }
}
