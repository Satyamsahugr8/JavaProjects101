import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.Map;

/** This month at a glance: who is paid, what it costs, and where the cost sits. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final PayrollService service;
    private final JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
    private final DefaultTableModel deptModel = new DefaultTableModel(
            new Object[]{"Department", "Cost this month"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel taxModel = new DefaultTableModel(
            new Object[]{"Month", "Tax deducted"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DashboardPanel(PayrollService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(cards, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 14, 0));
        tables.add(titled("Payroll cost by department", new JScrollPane(new JTable(deptModel))));
        tables.add(titled("Tax deducted by month", new JScrollPane(new JTable(taxModel))));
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
            String month = YearMonth.now().toString();

            cards.removeAll();
            cards.add(card("Employees", String.valueOf(service.headcount())));
            cards.add(card("Departments", String.valueOf(service.departmentCount())));
            cards.add(card("Paid in " + month, service.paidCount(month) + " of " + service.headcount()));
            cards.add(card("Cost this month", String.format("Rs %.0f", service.monthlyCost(month))));
            cards.revalidate();
            cards.repaint();

            deptModel.setRowCount(0);
            for (Map.Entry<String, Double> e : service.costByDepartment(month).entrySet())
                deptModel.addRow(new Object[]{e.getKey(), String.format("Rs %.2f", e.getValue())});

            taxModel.setRowCount(0);
            for (Map.Entry<String, Double> e : service.taxByMonth().entrySet())
                taxModel.addRow(new Object[]{e.getKey(), String.format("Rs %.2f", e.getValue())});

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load the overview: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
