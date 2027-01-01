import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.Objects;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.InputMap;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

public class Draw extends JPanel {
    private static final long serialVersionUID = 1L;
    public static final String UNDO_ACTION = "drawing.undo";
    public static final String REDO_ACTION = "drawing.redo";
    public static final String SAVE_ACTION = "drawing.save";
    private final DrawingModel model;

    public Draw() {
        this(new DrawingModel());
    }

    public Draw(DrawingModel model) {
        this.model = Objects.requireNonNull(model, "model");
        setBackground(Color.WHITE);
        MouseAdapter brush = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (!SwingUtilities.isLeftMouseButton(event)) {
                    return;
                }
                model.beginStroke(event.getX(), event.getY());
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if (model.isDrawing()) {
                    model.extendStroke(event.getX(), event.getY());
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    model.endStroke();
                }
            }
        };
        addMouseListener(brush);
        addMouseMotionListener(brush);
        installShortcuts();
    }

    /** Returns the model backing this canvas, useful for undo/clear/export. */
    public DrawingModel getModel() {
        return model;
    }

    private void installShortcuts() {
        InputMap inputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), UNDO_ACTION);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), REDO_ACTION);
        inputMap.put(
            KeyStroke.getKeyStroke(
                KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK
            ),
            REDO_ACTION
        );
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), SAVE_ACTION);

        actionMap.put(UNDO_ACTION, new AbstractAction("Undo") {
            @Override
            public void actionPerformed(ActionEvent event) {
                model.undo();
                repaint();
            }
        });
        actionMap.put(REDO_ACTION, new AbstractAction("Redo") {
            @Override
            public void actionPerformed(ActionEvent event) {
                model.redo();
                repaint();
            }
        });
        actionMap.put(SAVE_ACTION, new AbstractAction("Save PNG") {
            @Override
            public void actionPerformed(ActionEvent event) {
                exportPng();
            }
        });
    }

    @Override
    public void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            StrokeRenderer.paint(canvas, model);
        } finally {
            canvas.dispose();
        }
    }

    private JButton colorButton(String name, Color color) {
        JButton button = new JButton(name);
        button.addActionListener(event -> model.setBrushColor(color));
        return button;
    }

    private JPanel createTools() {
        JPanel tools = new JPanel();
        tools.add(colorButton("Red", Color.RED));
        tools.add(colorButton("Green", Color.GREEN));
        tools.add(colorButton("Blue", Color.BLUE));
        tools.add(colorButton("Black", Color.BLACK));
        tools.add(colorButton("Orange", Color.ORANGE));

        JSpinner radius = new JSpinner(new SpinnerNumberModel(
            model.getBrushRadius(), DrawingModel.MIN_RADIUS, DrawingModel.MAX_RADIUS, 1
        ));
        radius.addChangeListener(event -> model.setBrushRadius((Integer) radius.getValue()));
        JLabel radiusLabel = new JLabel("Radius");
        radiusLabel.setLabelFor(radius);
        tools.add(radiusLabel);
        tools.add(radius);

        JButton undo = new JButton("Undo");
        undo.setToolTipText("Remove the last stroke (Ctrl+Z)");
        undo.addActionListener(event -> {
            model.undo();
            repaint();
        });
        tools.add(undo);

        JButton redo = new JButton("Redo");
        redo.setToolTipText("Restore the last undone stroke (Ctrl+Y)");
        redo.addActionListener(event -> {
            model.redo();
            repaint();
        });
        tools.add(redo);

        JButton clear = new JButton("Clear");
        clear.setToolTipText("Remove all strokes");
        clear.addActionListener(event -> {
            model.clear();
            repaint();
        });
        tools.add(clear);

        JButton save = new JButton("Save PNG");
        save.setToolTipText("Export the drawing as a PNG image (Ctrl+S)");
        save.addActionListener(event -> exportPng());
        tools.add(save);
        return tools;
    }

    private void exportPng() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save drawing as PNG");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = DrawingExporter.withPngExtension(chooser.getSelectedFile());
        try {
            DrawingExporter.writePng(model, target, Math.max(1, getWidth()), Math.max(1, getHeight()));
        } catch (IOException error) {
            JOptionPane.showMessageDialog(
                this, "Could not save image: " + error.getMessage(),
                "Save failed", JOptionPane.ERROR_MESSAGE
            );
        }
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
