import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import javax.swing.tree.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileExplorer extends JFrame {
    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"Name", "Size", "Modified"}, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
    private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public FileExplorer() {
        setTitle("ByteMart File Explorer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 520);

        DefaultMutableTreeNode root = new DefaultMutableTreeNode(new File(System.getProperty("user.home")));
        addChildren(root);
        JTree tree = new JTree(root);

        // Lazily populate a directory's grandchildren just before it expands.
        tree.addTreeWillExpandListener(new TreeWillExpandListener() {
            public void treeWillExpand(TreeExpansionEvent e) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) e.getPath().getLastPathComponent();
                for (int i = 0; i < node.getChildCount(); i++) {
                    addChildren((DefaultMutableTreeNode) node.getChildAt(i));
                }
            }
            public void treeWillCollapse(TreeExpansionEvent e) {}
        });

        tree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
            if (node != null && node.getUserObject() instanceof File dir) showFiles(dir);
        });

        JTable table = new JTable(tableModel);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(tree), new JScrollPane(table));
        split.setDividerLocation(280);
        add(split, BorderLayout.CENTER);
    }

    private void addChildren(DefaultMutableTreeNode node) {
        if (node.getChildCount() > 0) return;                 // already loaded
        File dir = (File) node.getUserObject();
        File[] children = dir.listFiles(File::isDirectory);
        if (children == null) return;
        java.util.Arrays.sort(children);
        for (File child : children) node.add(new DefaultMutableTreeNode(child) {
            public String toString() { return ((File) getUserObject()).getName(); }
        });
    }

    private void showFiles(File dir) {
        tableModel.setRowCount(0);
        File[] files = dir.listFiles();
        if (files == null) return;
        java.util.Arrays.sort(files);
        for (File f : files) {
            tableModel.addRow(new Object[]{
                f.getName(),
                f.isDirectory() ? "<dir>" : f.length() + " B",
                fmt.format(new Date(f.lastModified()))
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FileExplorer().setVisible(true));
    }
}
