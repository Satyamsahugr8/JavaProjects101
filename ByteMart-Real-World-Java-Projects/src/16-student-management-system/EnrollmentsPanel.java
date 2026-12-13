import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Enrol students in courses, then enter marks - the grade follows automatically. */
public class EnrollmentsPanel extends JPanel implements Refreshable {

    private final CollegeService service;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Roll no", "Student", "Code", "Course", "Credits", "Marks", "Grade"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JComboBox<Student> studentBox = new JComboBox<>();
    private final JComboBox<Course> courseBox = new JComboBox<>();
    private final JTextField marksField = new JTextField(5);

    public EnrollmentsPanel(CollegeService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Enrol a student, or record marks"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Student"), g);
        g.gridx = 1; form.add(studentBox, g);
        g.gridx = 2; form.add(new JLabel("Course"), g);
        g.gridx = 3; form.add(courseBox, g);
        JButton enroll = new JButton("Enrol");
        enroll.addActionListener(e -> enroll());
        g.gridx = 4; form.add(enroll, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Marks for selected row"), g);
        g.gridx = 1; form.add(marksField, g);
        JButton record = new JButton("Record marks");
        record.addActionListener(e -> recordMarks());
        g.gridx = 2; form.add(record, g);
        JButton drop = new JButton("Remove selected enrolment");
        drop.addActionListener(e -> drop());
        g.gridx = 3; form.add(drop, g);
        JButton reload = new JButton("Reload");
        reload.addActionListener(e -> refresh());
        g.gridx = 4; form.add(reload, g);

        return form;
    }

    private void enroll() {
        Student s = (Student) studentBox.getSelectedItem();
        Course c = (Course) courseBox.getSelectedItem();
        if (s == null || c == null) { warn("Pick a student and a course first."); return; }
        try {
            service.enroll(s.id(), c.id());
            refresh();
        } catch (CollegeService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void recordMarks() {
        int id = selectedId();
        if (id < 0) { warn("Select an enrolment row in the table first."); return; }
        try {
            int marks = Integer.parseInt(marksField.getText().trim());
            String grade = service.recordMarks(id, marks);
            marksField.setText("");
            refresh();
            JOptionPane.showMessageDialog(this, "Recorded " + marks + " marks - grade " + grade,
                    "Marks saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            warn("Marks must be a whole number.");
        } catch (CollegeService.RuleException e) {
            warn(e.getMessage());
        } catch (Exception e) {
            error(e);
        }
    }

    private void drop() {
        int id = selectedId();
        if (id < 0) { warn("Select an enrolment row in the table first."); return; }
        try {
            service.unenroll(id);
            refresh();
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
            studentBox.removeAllItems();
            for (Student s : service.allStudents()) studentBox.addItem(s);
            courseBox.removeAllItems();
            for (Course c : service.allCourses()) courseBox.addItem(c);

            model.setRowCount(0);
            for (Enrollment e : service.allEnrollments())
                model.addRow(new Object[]{e.id(), e.rollNo(), e.studentName(), e.courseCode(),
                        e.courseTitle(), e.credits(),
                        e.marks() == null ? "--" : e.marks(),
                        e.grade() == null ? "--" : e.grade()});
        } catch (SQLException e) {
            error(e);
        }
    }
}
