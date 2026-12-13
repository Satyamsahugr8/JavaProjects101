import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Departments, which are what the cost reports group by. */
public class DepartmentsPanel extends JPanel implements Refreshable {

    private final PayrollService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Department"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField nameField = new JTextField(22);

    public DepartmentsPanel(PayrollService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Department"));
        form.add(new JLabel("Name"));
        form.add(nameField);
        JButton add = new JButton("Add");
        add.addActionListener(e -> addDepartment());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updateDepartment());
        JButton delete = new JButton("Remove selected");
        delete.addActionListener(e -> removeDepartment());
        form.add(add);
        form.add(update);
        form.add(delete);
        add(form, BorderLayout.SOUTH);

        refresh();
    }

    private void addDepartment() {
        try {
            service.addDepartment(new Department(0, nameField.getText().trim()));
            nameField.setText("");
            refresh();
        } catch (PayrollService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updateDepartment() {
        int id = selectedId();
        if (id < 0) { warn("Select a department in the table first."); return; }
        try {
            service.updateDepartment(new Department(id, nameField.getText().trim()));
            refresh();
        } catch (PayrollService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void removeDepartment() {
        int id = selectedId();
        if (id < 0) { warn("Select a department in the table first."); return; }
        try {
            service.removeDepartment(id);
            nameField.setText("");
            refresh();
        } catch (PayrollService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) model.getValueAt(row, 0);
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
            for (Department d : service.allDepartments())
                model.addRow(new Object[]{d.id(), d.name()});
        } catch (SQLException e) {
            error(e);
        }
    }
}
