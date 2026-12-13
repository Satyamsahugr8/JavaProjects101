import javax.swing.*;
import java.awt.*;

public class SwingCalculator extends JFrame {
    private final JTextField display = new JTextField("0");
    private double accumulator = 0;
    private String pendingOp = null;
    private boolean freshEntry = true;

    public SwingCalculator() {
        setTitle("ByteMart Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(280, 360);
        setLayout(new BorderLayout(4, 4));

        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setFont(new Font("Monospaced", Font.BOLD, 28));
        add(display, BorderLayout.NORTH);

        JPanel pad = new JPanel(new GridLayout(4, 4, 4, 4));
        String[] keys = {"7","8","9","/","4","5","6","*","1","2","3","-","0","C","=","+"};
        for (String k : keys) {
            JButton b = new JButton(k);
            b.setFont(new Font("SansSerif", Font.PLAIN, 20));
            b.addActionListener(e -> onKey(k));
            pad.add(b);
        }
        add(pad, BorderLayout.CENTER);
    }

    private void onKey(String k) {
        if ("0123456789".contains(k)) {
            display.setText(freshEntry ? k : display.getText() + k);
            freshEntry = false;
        } else if (k.equals("C")) {
            accumulator = 0; pendingOp = null; freshEntry = true; display.setText("0");
        } else if (k.equals("=")) {
            compute(); pendingOp = null; freshEntry = true;
        } else {
            compute(); pendingOp = k; freshEntry = true;
        }
    }

    private void compute() {
        double current = Double.parseDouble(display.getText());
        if (pendingOp == null) { accumulator = current; return; }
        accumulator = switch (pendingOp) {
            case "+" -> accumulator + current;
            case "-" -> accumulator - current;
            case "*" -> accumulator * current;
            case "/" -> current == 0 ? 0 : accumulator / current;
            default -> current;
        };
        display.setText(accumulator == (long) accumulator
            ? Long.toString((long) accumulator) : Double.toString(accumulator));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingCalculator().setVisible(true));
    }
}
