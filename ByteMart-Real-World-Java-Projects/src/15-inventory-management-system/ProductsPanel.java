import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** The catalogue. Stock is deliberately read-only here - only movements change it. */
public class ProductsPanel extends JPanel implements Refreshable {

    private final InventoryService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "SKU", "Product", "Supplier", "Price", "In stock", "Re-order at"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(14);
    private final JTextField skuField = new JTextField(10);
    private final JTextField nameField = new JTextField(18);
    private final JComboBox<Supplier> supplierBox = new JComboBox<>();
    private final JTextField priceField = new JTextField(8);
    private final JTextField reorderField = new JTextField(6);

    public ProductsPanel(InventoryService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("Search SKU or name:"));
        bar.add(searchField);
        JButton search = new JButton("Search");
        search.addActionListener(e -> load(searchField.getText()));
        JButton showAll = new JButton("Show all");
        showAll.addActionListener(e -> { searchField.setText(""); load(""); });
        JButton lowOnly = new JButton("Show only low stock");
        lowOnly.addActionListener(e -> loadLow());
        JButton history = new JButton("History of selected");
        history.addActionListener(e -> showHistory());
        bar.add(search);
        bar.add(showAll);
        bar.add(lowOnly);
        bar.add(history);
        add(bar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Product details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("SKU"), g);
        g.gridx = 1; form.add(skuField, g);
        g.gridx = 2; form.add(new JLabel("Name"), g);
        g.gridx = 3; form.add(nameField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Supplier"), g);
        g.gridx = 1; form.add(supplierBox, g);
        g.gridx = 2; form.add(new JLabel("Price"), g);
        g.gridx = 3; form.add(priceField, g);

        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Re-order level"), g);
        g.gridx = 1; form.add(reorderField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Add product");
        add.addActionListener(e -> addProduct());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updateProduct());
        JButton delete = new JButton("Delete selected");
        delete.addActionListener(e -> deleteProduct());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 2; g.gridy = 2; g.gridwidth = 2;
        form.add(buttons, g);
        return form;
    }

    private void addProduct() {
        Supplier s = (Supplier) supplierBox.getSelectedItem();
        if (s == null) { warn("Add a supplier first."); return; }
        try {
            service.addProduct(new Product(0, skuField.getText().trim(), nameField.getText().trim(),
                    s.id(), parseDouble(priceField, "price"), 0,
                    parseInt(reorderField, "re-order level"), null));
            clearForm();
            refresh();
        } catch (InventoryService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updateProduct() {
        int id = selectedId();
        if (id < 0) { warn("Select a product in the table first."); return; }
        Supplier s = (Supplier) supplierBox.getSelectedItem();
        if (s == null) { warn("Pick a supplier."); return; }
        try {
            service.updateProduct(new Product(id, skuField.getText().trim(), nameField.getText().trim(),
                    s.id(), parseDouble(priceField, "price"), 0,
                    parseInt(reorderField, "re-order level"), null));
            refresh();
        } catch (InventoryService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void deleteProduct() {
        int id = selectedId();
        if (id < 0) { warn("Select a product in the table first."); return; }
        try {
            service.deleteProduct(id);
            clearForm();
            refresh();
        } catch (InventoryService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void showHistory() {
        int id = selectedId();
        if (id < 0) { warn("Select a product in the table first."); return; }
        try {
            StringBuilder sb = new StringBuilder();
            for (StockMovement m : service.historyOf(id))
                sb.append(String.format("%s  %-3s %5d   %s%n",
                        m.movedOn(), m.type(), m.quantity(), m.note() == null ? "" : m.note()));
            if (sb.length() == 0) sb.append("No movements recorded yet.");
            JOptionPane.showMessageDialog(this, sb.toString(), "Stock history",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            error(e);
        }
    }

    private double parseDouble(JTextField f, String what) throws InventoryService.RuleException {
        try {
            return Double.parseDouble(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new InventoryService.RuleException("The " + what + " must be a number.");
        }
    }

    private int parseInt(JTextField f, String what) throws InventoryService.RuleException {
        try {
            return Integer.parseInt(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new InventoryService.RuleException("The " + what + " must be a whole number.");
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) model.getValueAt(row, 0);
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        skuField.setText(String.valueOf(model.getValueAt(row, 1)));
        nameField.setText(String.valueOf(model.getValueAt(row, 2)));
        String supplierName = String.valueOf(model.getValueAt(row, 3));
        for (int i = 0; i < supplierBox.getItemCount(); i++)
            if (supplierBox.getItemAt(i).name().equals(supplierName)) supplierBox.setSelectedIndex(i);
        priceField.setText(String.valueOf(model.getValueAt(row, 4)));
        reorderField.setText(String.valueOf(model.getValueAt(row, 6)));
    }

    private void clearForm() {
        skuField.setText("");
        nameField.setText("");
        priceField.setText("");
        reorderField.setText("");
        table.clearSelection();
    }

    private void load(String term) {
        try {
            model.setRowCount(0);
            for (Product p : service.searchProducts(term)) addRow(p);
        } catch (SQLException e) {
            error(e);
        }
    }

    private void loadLow() {
        try {
            model.setRowCount(0);
            for (Product p : service.lowStock()) addRow(p);
        } catch (SQLException e) {
            error(e);
        }
    }

    private void addRow(Product p) {
        model.addRow(new Object[]{p.id(), p.sku(), p.name(), p.supplierName(),
                p.price(), p.quantity(), p.reorderLevel()});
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
            supplierBox.removeAllItems();
            for (Supplier s : service.allSuppliers()) supplierBox.addItem(s);
        } catch (SQLException e) {
            error(e);
        }
        load(searchField.getText());
    }
}
