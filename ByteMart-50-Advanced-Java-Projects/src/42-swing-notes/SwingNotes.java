import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;

public class SwingNotes extends JFrame {
    private final DefaultListModel<String> titles = new DefaultListModel<>();
    private final Map<String, String> bodies = new HashMap<>();
    private final JList<String> list = new JList<>(titles);
    private final JTextArea editor = new JTextArea();
    private final Path file = Path.of("notes-data.txt");
    private String current = null;

    public SwingNotes() {
        setTitle("ByteMart Notes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);

        list.addListSelectionListener(e -> {
            if (current != null) bodies.put(current, editor.getText());
            current = list.getSelectedValue();
            editor.setText(current == null ? "" : bodies.getOrDefault(current, ""));
        });

        JPanel buttons = new JPanel();
        JButton add = new JButton("New");
        add.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(this, "Note title:");
            if (title != null && !title.isBlank()) { titles.addElement(title); bodies.put(title, ""); }
        });
        JButton del = new JButton("Delete");
        del.addActionListener(e -> {
            String sel = list.getSelectedValue();
            if (sel != null) { titles.removeElement(sel); bodies.remove(sel); editor.setText(""); }
        });
        JButton save = new JButton("Save");
        save.addActionListener(e -> saveAll());
        buttons.add(add); buttons.add(del); buttons.add(save);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            new JScrollPane(list), new JScrollPane(editor));
        split.setDividerLocation(180);
        add(split, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void saveAll() {
        if (current != null) bodies.put(current, editor.getText());
        List<String> lines = new ArrayList<>();
        bodies.forEach((t, b) -> { lines.add("== " + t + " =="); lines.add(b); });
        try { Files.write(file, lines); JOptionPane.showMessageDialog(this, "Saved."); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage()); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingNotes().setVisible(true));
    }
}
