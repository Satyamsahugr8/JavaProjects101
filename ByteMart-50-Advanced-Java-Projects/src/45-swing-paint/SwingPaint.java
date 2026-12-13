import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class SwingPaint extends JFrame {

    static class Stroke { Point a, b; Color color; Stroke(Point a, Point b, Color c) { this.a=a; this.b=b; this.color=c; } }

    private final List<Stroke> strokes = new ArrayList<>();
    private Color current = Color.BLACK;

    class Canvas extends JPanel {
        private Point last;
        Canvas() {
            setBackground(Color.WHITE);
            MouseAdapter m = new MouseAdapter() {
                public void mousePressed(MouseEvent e) { last = e.getPoint(); }
                public void mouseDragged(MouseEvent e) {
                    strokes.add(new Stroke(last, e.getPoint(), current));
                    last = e.getPoint();
                    repaint();
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (Stroke s : strokes) {
                g2.setColor(s.color);
                g2.drawLine(s.a.x, s.a.y, s.b.x, s.b.y);
            }
        }
    }

    public SwingPaint() {
        setTitle("ByteMart Paint");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 460);

        Canvas canvas = new Canvas();
        add(canvas, BorderLayout.CENTER);

        JPanel tools = new JPanel();
        for (Color c : new Color[]{Color.BLACK, Color.RED, Color.BLUE, Color.GREEN}) {
            JButton b = new JButton();
            b.setBackground(c);
            b.setPreferredSize(new Dimension(30, 30));
            b.addActionListener(e -> current = c);
            tools.add(b);
        }
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> { strokes.clear(); canvas.repaint(); });
        tools.add(clear);
        add(tools, BorderLayout.SOUTH);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingPaint().setVisible(true));
    }
}
