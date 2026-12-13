import javax.swing.*;
import java.awt.*;

public class SwingStopwatch extends JFrame {
    private long elapsedMillis = 0;
    private final JLabel display = new JLabel("00:00.0", SwingConstants.CENTER);
    private final Timer timer;

    public SwingStopwatch() {
        setTitle("ByteMart Stopwatch");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(320, 200);
        setLayout(new BorderLayout());

        display.setFont(new Font("Monospaced", Font.BOLD, 40));
        add(display, BorderLayout.CENTER);

        // A Swing Timer fires on the event dispatch thread - safe to touch the UI.
        timer = new Timer(100, e -> {
            elapsedMillis += 100;
            display.setText(format(elapsedMillis));
        });

        JPanel controls = new JPanel();
        JButton start = new JButton("Start");
        start.addActionListener(e -> timer.start());
        JButton stop = new JButton("Stop");
        stop.addActionListener(e -> timer.stop());
        JButton reset = new JButton("Reset");
        reset.addActionListener(e -> { timer.stop(); elapsedMillis = 0; display.setText(format(0)); });
        controls.add(start); controls.add(stop); controls.add(reset);
        add(controls, BorderLayout.SOUTH);
    }

    private String format(long ms) {
        long tenths = (ms / 100) % 10, seconds = (ms / 1000) % 60, minutes = ms / 60000;
        return String.format("%02d:%02d.%d", minutes, seconds, tenths);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingStopwatch().setVisible(true));
    }
}
