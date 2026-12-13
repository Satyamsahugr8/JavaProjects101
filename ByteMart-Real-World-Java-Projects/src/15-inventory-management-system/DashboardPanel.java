import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.Map;

/** What the store room looks like today: value, shortages and recent activity. */
public class DashboardPanel extends JPanel implements Refreshable {

    private final InventoryService service;
    private final JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
    private final DefaultTableModel lowModel = new DefaultTableModel(
            new Object[]{"SKU", "Product", "In stock", "Re-order at"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel valueModel = new DefaultTableModel(
            new Object[]{"Supplier", "Stock value"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public DashboardPanel(InventoryService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(cards, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 14, 0));
        tables.add(titled("Needs re-ordering", new JScrollPane(new JTable(lowModel))));
        tables.add(titled("Stock value by supplier", new JScrollPane(new JTable(valueModel))));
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
            cards.removeAll();
            cards.add(card("Products", String.valueOf(service.productCount())));
            cards.add(card("Suppliers", String.valueOf(service.supplierCount())));
            cards.add(card("Below re-order", String.valueOf(service.lowStockCount())));
            cards.add(card("Stock value", String.format("Rs %.0f", service.stockValue())));
            cards.revalidate();
            cards.repaint();

            lowModel.setRowCount(0);
            for (Product p : service.lowStock())
                lowModel.addRow(new Object[]{p.sku(), p.name(), p.quantity(), p.reorderLevel()});

            valueModel.setRowCount(0);
            for (Map.Entry<String, Double> e : service.valueBySupplier().entrySet())
                valueModel.addRow(new Object[]{e.getKey(), String.format("Rs %.2f", e.getValue())});

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load the overview: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
