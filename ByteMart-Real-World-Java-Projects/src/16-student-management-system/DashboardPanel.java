import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.Map;

/** How the class is doing: ranking, subject averages and the grade spread. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final CollegeService service;
    private final JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
    private final DefaultTableModel rankModel = new DefaultTableModel(
            new Object[]{"Student", "Average marks"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel subjectModel = new DefaultTableModel(
            new Object[]{"Course", "Class average"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DashboardPanel(CollegeService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(cards, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 14, 0));
        tables.add(titled("Class ranking", new JScrollPane(new JTable(rankModel))));
        tables.add(titled("Subject averages", new JScrollPane(new JTable(subjectModel))));
        add(tables, BorderLayout.CENTER);

        JButton reload = new JButton("Reload from database");
        reload.addActionListener(e -> refresh());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(reload);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel titled(String title, JComponent inner) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    private JPanel card(String label, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 226, 235)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel v = new JLabel(value);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 24f));
        JLabel l = new JLabel(label);
        l.setForeground(new Color(110, 110, 120));
        p.add(v, BorderLayout.CENTER);
        p.add(l, BorderLayout.SOUTH);
        return p;
    }

    @Override
    public void refresh() {
        try {
            Map<String, Integer> spread = service.gradeSpread();
            int distinctions = spread.getOrDefault("A+", 0) + spread.getOrDefault("A", 0);

            cards.removeAll();
            cards.add(card("Students", String.valueOf(service.studentCount())));
            cards.add(card("Courses", String.valueOf(service.courseCount())));
            cards.add(card("A and A+ grades", String.valueOf(distinctions)));
            cards.add(card("Papers unmarked", String.valueOf(service.pendingMarks())));
            cards.revalidate();
            cards.repaint();

            rankModel.setRowCount(0);
            for (Map.Entry<String, Double> e : service.classRanking().entrySet())
                rankModel.addRow(new Object[]{e.getKey(), String.format("%.1f", e.getValue())});

            subjectModel.setRowCount(0);
            for (Map.Entry<String, Double> e : service.subjectAverages().entrySet())
                subjectModel.addRow(new Object[]{e.getKey(), String.format("%.1f", e.getValue())});

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load the overview: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
