import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Who we buy from. */
public class SuppliersPanel extends JPanel implements Refreshable {

    private final InventoryService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Phone", "City"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField nameField = new JTextField(18);
    private final JTextField phoneField = new JTextField(13);
    private final JTextField cityField = new JTextField(13);

    public SuppliersPanel(InventoryService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Supplier details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Name"), g);
        g.gridx = 1; form.add(nameField, g);
        g.gridx = 2; form.add(new JLabel("Phone"), g);
        g.gridx = 3; form.add(phoneField, g);
        g.gridx = 4; form.add(new JLabel("City"), g);
        g.gridx = 5; form.add(cityField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Add supplier");
        add.addActionListener(e -> addSupplier());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updateSupplier());
        JButton delete = new JButton("Delete selected");
        delete.addActionListener(e -> deleteSupplier());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 6;
        form.add(buttons, g);
        return form;
    }

    private void addSupplier() {
        try {
            service.addSupplier(new Supplier(0, nameField.getText().trim(),
                    phoneField.getText().trim(), cityField.getText().trim()));
            clearForm();
            refresh();
        } catch (InventoryService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updateSupplier() {
        int id = selectedId();
        if (id < 0) { warn("Select a supplier in the table first."); return; }
        try {
            service.updateSupplier(new Supplier(id, nameField.getText().trim(),
                    phoneField.getText().trim(), cityField.getText().trim()));
            refresh();
        } catch (InventoryService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void deleteSupplier() {
        int id = selectedId();
        if (id < 0) { warn("Select a supplier in the table first."); return; }
        try {
            service.deleteSupplier(id);
            clearForm();
            refresh();
        } catch (InventoryService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) model.getValueAt(row, 0);
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        phoneField.setText(String.valueOf(model.getValueAt(row, 2)));
        cityField.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        cityField.setText("");
        table.clearSelection();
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
            model.setRowCount(0);
            for (Supplier s : service.allSuppliers())
                model.addRow(new Object[]{s.id(), s.name(), s.phone(), s.city()});
        } catch (SQLException e) {
            error(e);
        }
    }
}
