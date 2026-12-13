import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** The syllabus. Credits set here are what the GPA calculation weighs by. */
public class CoursesPanel extends JPanel implements Refreshable {

    private final CollegeService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Code", "Title", "Credits"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField codeField = new JTextField(8);
    private final JTextField titleField = new JTextField(24);
    private final JTextField creditsField = new JTextField(4);

    public CoursesPanel(CollegeService service) {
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
        form.setBorder(BorderFactory.createTitledBorder("Course details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Code"), g);
        g.gridx = 1; form.add(codeField, g);
        g.gridx = 2; form.add(new JLabel("Title"), g);
        g.gridx = 3; form.add(titleField, g);
        g.gridx = 4; form.add(new JLabel("Credits"), g);
        g.gridx = 5; form.add(creditsField, g);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton add = new JButton("Add course");
        add.addActionListener(e -> addCourse());
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> updateCourse());
        JButton delete = new JButton("Remove selected");
        delete.addActionListener(e -> removeCourse());
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        g.gridx = 0; g.gridy = 1; g.gridwidth = 6;
        form.add(buttons, g);
        return form;
    }

    private void addCourse() {
        try {
            service.addCourse(new Course(0, codeField.getText().trim(),
                    titleField.getText().trim(), parseCredits()));
            clearForm();
            refresh();
        } catch (CollegeService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void updateCourse() {
        int id = selectedId();
        if (id < 0) { warn("Select a course in the table first."); return; }
        try {
            service.updateCourse(new Course(id, codeField.getText().trim(),
                    titleField.getText().trim(), parseCredits()));
            refresh();
        } catch (CollegeService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void removeCourse() {
        int id = selectedId();
        if (id < 0) { warn("Select a course in the table first."); return; }
        try {
            service.removeCourse(id);
            clearForm();
            refresh();
        } catch (CollegeService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private int parseCredits() throws CollegeService.RuleException {
        try {
            return Integer.parseInt(creditsField.getText().trim());
        } catch (NumberFormatException e) {
            throw new CollegeService.RuleException("Credits must be a whole number.");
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
        titleField.setText(String.valueOf(model.getValueAt(row, 2)));
        creditsField.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private void clearForm() {
        codeField.setText("");
        titleField.setText("");
        creditsField.setText("");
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
            for (Course c : service.allCourses())
                model.addRow(new Object[]{c.id(), c.code(), c.title(), c.credits()});
        } catch (SQLException e) {
            error(e);
        }
    }
}
