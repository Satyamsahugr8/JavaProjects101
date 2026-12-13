import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** The ledger: record goods in and goods out, and watch the running stock change. */
public class StockPanel extends JPanel implements Refreshable {

    private final InventoryService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Date", "Type", "Quantity", "SKU", "Product", "Note"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JComboBox<Product> productBox = new JComboBox<>();
    private final JTextField quantityField = new JTextField(6);
    private final JTextField noteField = new JTextField(20);
    private final JLabel stockLabel = new JLabel(" ");

    public StockPanel(InventoryService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);

        productBox.addActionListener(e -> showStock());
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Record a movement"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Product"), g);
        g.gridx = 1; form.add(productBox, g);
        g.gridx = 2; form.add(stockLabel, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Quantity"), g);
        g.gridx = 1; form.add(quantityField, g);
        g.gridx = 2; form.add(new JLabel("Note"), g);
        g.gridx = 3; form.add(noteField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton in = new JButton("Goods in");
        in.addActionListener(e -> move(true));
        JButton out = new JButton("Goods out");
        out.addActionListener(e -> move(false));
        JButton reload = new JButton("Reload");
        reload.addActionListener(e -> refresh());
        buttons.add(in);
        buttons.add(out);
        buttons.add(reload);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4;
        form.add(buttons, g);
        return form;
    }

    private void move(boolean incoming) {
        Product p = (Product) productBox.getSelectedItem();
        if (p == null) { warn("Pick a product first."); return; }
        try {
            int qty = Integer.parseInt(quantityField.getText().trim());
            if (incoming) service.receive(p.id(), qty, noteField.getText().trim());
            else service.issue(p.id(), qty, noteField.getText().trim());
            quantityField.setText("");
            noteField.setText("");
            refresh();
        } catch (NumberFormatException e) {
            warn("Quantity must be a whole number.");
        } catch (InventoryService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void showStock() {
        Product p = (Product) productBox.getSelectedItem();
        stockLabel.setText(p == null ? " " : "In stock now: " + p.quantity());
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Not allowed", JOptionPane.WARNING_MESSAGE);
    }

    private void error(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void refresh() {
        try {
            Product previous = (Product) productBox.getSelectedItem();
            productBox.removeAllItems();
            for (Product p : service.allProducts()) productBox.addItem(p);
            if (previous != null)
                for (int i = 0; i < productBox.getItemCount(); i++)
                    if (productBox.getItemAt(i).id() == previous.id()) productBox.setSelectedIndex(i);
            showStock();

            model.setRowCount(0);
            for (StockMovement m : service.recentMovements(50))
                model.addRow(new Object[]{m.movedOn(), m.type(), m.quantity(),
                        m.sku(), m.productName(), m.note()});
        } catch (SQLException e) {
            error(e);
        }
    }
}
