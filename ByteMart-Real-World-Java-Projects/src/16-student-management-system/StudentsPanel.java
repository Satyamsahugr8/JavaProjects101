import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

/** The roll: admit, edit, search students and print a report card. */
public class StudentsPanel extends JPanel implements Refreshable {

    private final CollegeService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Roll no", "Name", "Email", "Phone", "Admitted"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(14);
    private final JTextField rollField = new JTextField(10);
    private final JTextField nameField = new JTextField(16);
    private final JTextField emailField = new JTextField(18);
    private final JTextField phoneField = new JTextField(13);

    public StudentsPanel(CollegeService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(new JLabel("Search name or roll no:"));
        bar.add(searchField);
        JButton search = new JButton("Search");
        search.addActionListener(e -> load(searchField.getText()));
        JButton showAll = new JButton("Show all");
        showAll.addActionListener(e -> { searchField.setText(""); load(""); });
        JButton card = new JButton("Report card for selected");
        card.addActionListener(e -> showReportCard());
        bar.add(search);
        bar.add(showAll);
        bar.add(card);
        add(bar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Roll no"), g);
        g.gridx = 1; form.add(rollField, g);
        g.gridx = 2; form.add(new JLabel("Name"), g);
        g.gridx = 3; form.add(nameField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Email"), g);
        g.gridx = 1; form.add(emailField, g);
        g.gridx = 2; form.add(new JLabel("Phone"), g);
        g.gridx = 3; form.add(phoneField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Admit student");
        add.addActionListener(e -> admit());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> update());
        JButton delete = new JButton("Remove selected");
        delete.addActionListener(e -> remove());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 4;
        form.add(buttons, g);
        return form;
    }

    private void admit() {
        try {
            service.admit(new Student(0, rollField.getText().trim(), nameField.getText().trim(),
                    emailField.getText().trim(), phoneField.getText().trim(), LocalDate.now()));
            clearForm();
            refresh();
        } catch (CollegeService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void update() {
        int id = selectedId();
        if (id < 0) { warn("Select a student in the table first."); return; }
        try {
            service.updateStudent(new Student(id, rollField.getText().trim(),
                    nameField.getText().trim(), emailField.getText().trim(),
                    phoneField.getText().trim(), null));
            refresh();
        } catch (CollegeService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void remove() {
        int id = selectedId();
        if (id < 0) { warn("Select a student in the table first."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Remove this student and all of their enrolments?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            service.removeStudent(id);
            clearForm();
            refresh();
        } catch (Exception e) {
            error(e);
        }
    }

    private void showReportCard() {
        int id = selectedId();
        if (id < 0) { warn("Select a student in the table first."); return; }
        try {
            StringBuilder sb = new StringBuilder();
            for (Enrollment e : service.reportCard(id))
                sb.append(String.format("%-7s %-28s %3s   %-2s%n", e.courseCode(), e.courseTitle(),
                        e.marks() == null ? "--" : e.marks(),
                        e.grade() == null ? "--" : e.grade()));
            if (sb.length() == 0) sb.append("Not enrolled in anything yet.\n");
            sb.append(String.format("%nCredit-weighted GPA: %.2f", service.gpaOf(id)));
            JOptionPane.showMessageDialog(this, sb.toString(), "Report card",
                    JOptionPane.INFORMATION_MESSAGE);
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
        rollField.setText(String.valueOf(model.getValueAt(row, 1)));
        nameField.setText(String.valueOf(model.getValueAt(row, 2)));
        emailField.setText(String.valueOf(model.getValueAt(row, 3)));
        phoneField.setText(String.valueOf(model.getValueAt(row, 4)));
    }

    private void clearForm() {
        rollField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        table.clearSelection();
    }

    private void load(String term) {
        try {
            model.setRowCount(0);
            for (Student s : service.searchStudents(term))
                model.addRow(new Object[]{s.id(), s.rollNo(), s.name(), s.email(),
                        s.phone(), s.admittedOn()});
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
    public void refresh() { load(searchField.getText()); }
}
