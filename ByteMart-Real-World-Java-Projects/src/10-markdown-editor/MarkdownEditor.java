import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.nio.file.*;

public class MarkdownEditor extends JFrame {
    private final JTextArea editor = new JTextArea();
    private final JEditorPane preview = new JEditorPane();

    public MarkdownEditor() {
        setTitle("ByteMart Markdown Editor");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);

        editor.setFont(new Font("Monospaced", Font.PLAIN, 14));
        editor.setText(String.join("\n",
            "# Hello, ByteMart", "", "Type **Markdown** on the left.", "",
            "- Live preview", "- *Updates* as you type", "- Inline `code` too"));

        preview.setEditable(false);
        preview.setContentType("text/html");

        editor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { render(); }
            public void removeUpdate(DocumentEvent e) { render(); }
            public void changedUpdate(DocumentEvent e) { render(); }
        });

        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem open = new JMenuItem("Open...");
        open.addActionListener(e -> openFile());
        JMenuItem save = new JMenuItem("Save...");
        save.addActionListener(e -> saveFile());
        file.add(open); file.add(save);
        bar.add(file);
        setJMenuBar(bar);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(editor), new JScrollPane(preview));
        split.setDividerLocation(440);
        add(split, BorderLayout.CENTER);
        render();
    }

    private void render() {
        preview.setText("<html><body style='font-family:sans-serif;padding:8px'>"
                + convert(editor.getText()) + "</body></html>");
        preview.setCaretPosition(0);
    }

    private void openFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { editor.setText(Files.readString(fc.getSelectedFile().toPath())); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Open failed: " + ex.getMessage()); }
        }
    }

    private void saveFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { Files.writeString(fc.getSelectedFile().toPath(), editor.getText()); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage()); }
        }
    }

    // Compact Markdown -> HTML conversion for the preview.
    static String convert(String md) {
        StringBuilder html = new StringBuilder();
        boolean inList = false;
        for (String line : md.split("\n", -1)) {
            if (line.startsWith("- ")) {
                if (!inList) { html.append("<ul>"); inList = true; }
                html.append("<li>").append(inline(line.substring(2))).append("</li>");
                continue;
            } else if (inList) { html.append("</ul>"); inList = false; }

            if (line.startsWith("#")) {
                int level = 0;
                while (level < line.length() && line.charAt(level) == '#') level++;
                html.append("<h").append(level).append(">")
                    .append(inline(line.substring(level).trim()))
                    .append("</h").append(level).append(">");
            } else if (!line.isBlank()) {
                html.append("<p>").append(inline(line)).append("</p>");
            }
        }
        if (inList) html.append("</ul>");
        return html.toString();
    }

    private static String inline(String s) {
        s = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        s = s.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
        s = s.replaceAll("\\*(.+?)\\*", "<i>$1</i>");
        s = s.replaceAll("`([^`]+)`", "<code>$1</code>");
        return s;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MarkdownEditor().setVisible(true));
    }
}
