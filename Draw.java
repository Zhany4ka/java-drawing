import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

public class Draw extends JPanel {
    private static final long serialVersionUID = 1L;
    private final List<BrushStroke> strokes = new ArrayList<>();
    private BrushStroke activeStroke;
    private int brushRadius = 5;
    private Color brushColor = Color.RED;

    public Draw() {
        setBackground(Color.WHITE);
        MouseAdapter brush = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (!SwingUtilities.isLeftMouseButton(event)) {
                    return;
                }
                activeStroke = new BrushStroke(event.getX(), event.getY(), brushRadius, brushColor);
                strokes.add(activeStroke);
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if (activeStroke != null) {
                    activeStroke.addPoint(event.getX(), event.getY());
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    activeStroke = null;
                }
            }
        };
        addMouseListener(brush);
        addMouseMotionListener(brush);
    }

    @Override
    public void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (BrushStroke stroke : strokes) {
                canvas.setColor(stroke.getColor());
                canvas.setStroke(new BasicStroke(stroke.getRadius() * 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                canvas.fill(new Ellipse2D.Double(
                    stroke.getStartX() - stroke.getRadius(), stroke.getStartY() - stroke.getRadius(),
                    stroke.getRadius() * 2, stroke.getRadius() * 2
                ));
                canvas.draw(stroke.getPath());
            }
        } finally {
            canvas.dispose();
        }
    }

    private JButton colorButton(String name, Color color) {
        JButton button = new JButton(name);
        button.addActionListener(event -> brushColor = color);
        return button;
    }

    private JPanel createTools() {
        JPanel tools = new JPanel();
        tools.add(colorButton("Red", Color.RED));
        tools.add(colorButton("Green", Color.GREEN));
        tools.add(colorButton("Blue", Color.BLUE));

        JSpinner radius = new JSpinner(new SpinnerNumberModel(brushRadius, 1, 50, 1));
        radius.addChangeListener(event -> brushRadius = (Integer) radius.getValue());
        JLabel radiusLabel = new JLabel("Radius");
        radiusLabel.setLabelFor(radius);
        tools.add(radiusLabel);
        tools.add(radius);
        return tools;
    }

    private static void showWindow() {
        JFrame frame = new JFrame("Smooth Drawing Program");
        Draw canvas = new Draw();
        canvas.setPreferredSize(new Dimension(600, 440));
        frame.add(canvas, BorderLayout.CENTER);
        frame.add(canvas.createTools(), BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Draw::showWindow);
    }
}
