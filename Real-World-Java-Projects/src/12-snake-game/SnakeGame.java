import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SnakeGame extends JPanel implements ActionListener {
    private static final int CELL = 20, COLS = 24, ROWS = 20;
    private final LinkedList<Point> snake = new LinkedList<>();
    private Point food;
    private int dx = 1, dy = 0;
    private boolean running = true;
    private int score = 0;
    private final javax.swing.Timer timer = new javax.swing.Timer(110, this);
    private final Random rnd = new Random();

    public SnakeGame() {
        setPreferredSize(new Dimension(COLS * CELL, ROWS * CELL));
        setBackground(new Color(18, 19, 42));
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { onKey(e.getKeyCode()); }
        });
        reset();
        timer.start();
    }

    private void reset() {
        snake.clear();
        snake.add(new Point(COLS / 2, ROWS / 2));
        dx = 1; dy = 0; score = 0; running = true;
        spawnFood();
    }

    private void spawnFood() {
        do { food = new Point(rnd.nextInt(COLS), rnd.nextInt(ROWS)); }
        while (snake.contains(food));
    }

    private void onKey(int code) {
        if (!running && code == KeyEvent.VK_SPACE) { reset(); timer.start(); return; }
        if (code == KeyEvent.VK_LEFT  && dx != 1)  { dx = -1; dy = 0; }
        if (code == KeyEvent.VK_RIGHT && dx != -1) { dx = 1;  dy = 0; }
        if (code == KeyEvent.VK_UP    && dy != 1)  { dx = 0;  dy = -1; }
        if (code == KeyEvent.VK_DOWN  && dy != -1) { dx = 0;  dy = 1; }
    }

    public void actionPerformed(ActionEvent e) {
        if (!running) return;
        Point head = snake.getFirst();
        Point next = new Point(head.x + dx, head.y + dy);

        if (next.x < 0 || next.x >= COLS || next.y < 0 || next.y >= ROWS || snake.contains(next)) {
            running = false;
            timer.stop();
            repaint();
            return;
        }
        snake.addFirst(next);
        if (next.equals(food)) { score++; spawnFood(); }
        else snake.removeLast();                          // move: drop the tail
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(new Color(225, 29, 105));
        g.fillOval(food.x * CELL, food.y * CELL, CELL, CELL);

        g.setColor(new Color(79, 70, 229));
        for (Point p : snake) g.fillRoundRect(p.x * CELL, p.y * CELL, CELL - 1, CELL - 1, 6, 6);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Score: " + score, 8, 18);

        if (!running) {
            g.setFont(new Font("SansSerif", Font.BOLD, 28));
            g.drawString("Game Over", COLS * CELL / 2 - 80, ROWS * CELL / 2 - 10);
            g.setFont(new Font("SansSerif", Font.PLAIN, 16));
            g.drawString("Press SPACE to restart", COLS * CELL / 2 - 90, ROWS * CELL / 2 + 20);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("ByteMart Snake");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(new SnakeGame());
            f.pack();
            f.setResizable(false);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
