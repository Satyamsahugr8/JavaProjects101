import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

/** The staff list: hire, edit, search, and read anybody's payslip history. */
public class EmployeesPanel extends JPanel implements Refreshable {

    private final PayrollService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Code", "Name", "Department", "Designation", "Basic", "Joined"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(14);
    private final JTextField codeField = new JTextField(10);
    private final JTextField nameField = new JTextField(16);
    private final JComboBox<Department> deptBox = new JComboBox<>();
    private final JTextField designationField = new JTextField(14);
    private final JTextField basicField = new JTextField(10);

    public EmployeesPanel(PayrollService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("Search name or code:"));
        bar.add(searchField);
        JButton search = new JButton("Search");
        search.addActionListener(e -> load(searchField.getText()));
        JButton showAll = new JButton("Show all");
        showAll.addActionListener(e -> { searchField.setText(""); load(""); });
        JButton history = new JButton("Payslip history");
        history.addActionListener(e -> showHistory());
        bar.add(search);
        bar.add(showAll);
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
        form.setBorder(BorderFactory.createTitledBorder("Employee details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Code"), g);
        g.gridx = 1; form.add(codeField, g);
        g.gridx = 2; form.add(new JLabel("Name"), g);
        g.gridx = 3; form.add(nameField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Department"), g);
        g.gridx = 1; form.add(deptBox, g);
        g.gridx = 2; form.add(new JLabel("Designation"), g);
        g.gridx = 3; form.add(designationField, g);

        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Basic salary"), g);
        g.gridx = 1; form.add(basicField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Hire");
        add.addActionListener(e -> hire());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> update());
        JButton delete = new JButton("Remove selected");
        delete.addActionListener(e -> remove());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 2; g.gridy = 2; g.gridwidth = 2;
        form.add(buttons, g);
        return form;
    }

    private void hire() {
        Department d = (Department) deptBox.getSelectedItem();
        if (d == null) { warn("Create a department first."); return; }
        try {
            service.hire(new Employee(0, codeField.getText().trim(), nameField.getText().trim(),
                    d.id(), designationField.getText().trim(), parseBasic(), LocalDate.now(), null));
            clearForm();
            refresh();
        } catch (PayrollService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void update() {
        int id = selectedId();
        if (id < 0) { warn("Select an employee in the table first."); return; }
        Department d = (Department) deptBox.getSelectedItem();
        if (d == null) { warn("Pick a department."); return; }
        try {
            service.updateEmployee(new Employee(id, codeField.getText().trim(),
                    nameField.getText().trim(), d.id(), designationField.getText().trim(),
                    parseBasic(), null, null));
            refresh();
        } catch (PayrollService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void remove() {
        int id = selectedId();
        if (id < 0) { warn("Select an employee in the table first."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Remove this employee and all of their payslips?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            service.removeEmployee(id);
            clearForm();
            refresh();
        } catch (Exception e) {
            error(e);
        }
    }

    private void showHistory() {
        int id = selectedId();
        if (id < 0) { warn("Select an employee in the table first."); return; }
        try {
            StringBuilder sb = new StringBuilder();
            for (Payslip p : service.historyOf(id))
                sb.append(String.format("%s   gross Rs %10.2f   deductions Rs %9.2f   net Rs %10.2f%n",
                        p.month(), p.gross(), p.deductions(), p.netPay()));
            if (sb.length() == 0) sb.append("No payslips generated yet.");
            JOptionPane.showMessageDialog(this, sb.toString(), "Payslip history",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            error(e);
        }
    }

    private double parseBasic() throws PayrollService.RuleException {
        try {
            return Double.parseDouble(basicField.getText().trim());
        } catch (NumberFormatException e) {
            throw new PayrollService.RuleException("The basic salary must be a number.");
        }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) model.getValueAt(row, 0);
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        codeField.setText(String.valueOf(model.getValueAt(row, 1)));
        nameField.setText(String.valueOf(model.getValueAt(row, 2)));
        String dept = String.valueOf(model.getValueAt(row, 3));
        for (int i = 0; i < deptBox.getItemCount(); i++)
            if (deptBox.getItemAt(i).name().equals(dept)) deptBox.setSelectedIndex(i);
        designationField.setText(String.valueOf(model.getValueAt(row, 4)));
        basicField.setText(String.valueOf(model.getValueAt(row, 5)));
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        designationField.setText("");
        basicField.setText("");
        table.clearSelection();
    }

    private void load(String term) {
        try {
            model.setRowCount(0);
            for (Employee e : service.searchEmployees(term))
                model.addRow(new Object[]{e.id(), e.code(), e.name(), e.departmentName(),
                        e.designation(), e.basicSalary(), e.joinedOn()});
        } catch (SQLException e) {
            error(e);
        }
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
            deptBox.removeAllItems();
            for (Department d : service.allDepartments()) deptBox.addItem(d);
        } catch (SQLException e) {
            error(e);
        }
        load(searchField.getText());
    }
}
