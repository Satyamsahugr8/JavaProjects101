import javax.swing.*;
import java.awt.*;

public class SwingTicTacToe extends JFrame {
    private final JButton[] cells = new JButton[9];
    private char turn = 'X';

    public SwingTicTacToe() {
        setTitle("ByteMart Tic-Tac-Toe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(320, 340);
        setLayout(new GridLayout(3, 3, 3, 3));

        for (int i = 0; i < 9; i++) {
            JButton b = new JButton("");
            b.setFont(new Font("SansSerif", Font.BOLD, 48));
            final int idx = i;
            b.addActionListener(e -> play(idx));
            cells[i] = b;
            add(b);
        }
    }

    private void play(int i) {
        if (!cells[i].getText().isEmpty()) return;
        cells[i].setText(String.valueOf(turn));
        if (hasWon(turn)) {
            JOptionPane.showMessageDialog(this, turn + " wins!");
            reset();
        } else if (isFull()) {
            JOptionPane.showMessageDialog(this, "It's a draw.");
            reset();
        } else {
            turn = (turn == 'X') ? 'O' : 'X';
        }
    }

    private boolean hasWon(char p) {
        int[][] lines = {{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
        for (int[] l : lines) {
            if (mark(l[0]) == p && mark(l[1]) == p && mark(l[2]) == p) return true;
        }
        return false;
    }

    private char mark(int i) { String t = cells[i].getText(); return t.isEmpty() ? ' ' : t.charAt(0); }
    private boolean isFull() {
        for (JButton b : cells) if (b.getText().isEmpty()) return false;
        return true;
    }
    private void reset() { for (JButton b : cells) b.setText(""); turn = 'X'; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingTicTacToe().setVisible(true));
    }
}
