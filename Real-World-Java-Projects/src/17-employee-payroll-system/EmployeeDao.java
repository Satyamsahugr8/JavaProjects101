import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** The staff list, joined to their department. */
public class EmployeeDao {

    private static final String SELECT_JOINED =
        "SELECT e.id, e.emp_code, e.name, e.department_id, e.designation, e.basic_salary," +
        "       e.joined_on, d.name AS dept_name" +
        " FROM employee e JOIN department d ON d.id = e.department_id";

    public List<Employee> findAll() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(SELECT_JOINED + " ORDER BY e.emp_code")) {
            List<Employee> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        }
    }

    public List<Employee> search(String term) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(SELECT_JOINED +
                     " WHERE LOWER(e.name) LIKE ? OR LOWER(e.emp_code) LIKE ? ORDER BY e.emp_code")) {
            String like = "%" + term.toLowerCase() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public Employee findById(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(SELECT_JOINED + " WHERE e.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(Employee e) throws SQLException {
        String sql = "INSERT INTO employee(emp_code, name, department_id, designation," +
                     " basic_salary, joined_on) VALUES (?,?,?,?,?,?)";
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.code());
            ps.setString(2, e.name());
            ps.setInt(3, e.departmentId());
            ps.setString(4, e.designation());
            ps.setDouble(5, e.basicSalary());
            ps.setDate(6, Date.valueOf(e.joinedOn() == null
                    ? java.time.LocalDate.now() : e.joinedOn()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(Employee e) throws SQLException {
        String sql = "UPDATE employee SET emp_code=?, name=?, department_id=?, designation=?," +
                     " basic_salary=? WHERE id=?";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.code());
            ps.setString(2, e.name());
            ps.setInt(3, e.departmentId());
            ps.setString(4, e.designation());
            ps.setDouble(5, e.basicSalary());
            ps.setInt(6, e.id());
            ps.executeUpdate();
        }
    }

    /** Removing an employee also removes their payslips (ON DELETE CASCADE). */
    public void delete(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM employee WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM employee")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Employee map(ResultSet rs) throws SQLException {
        return new Employee(rs.getInt("id"), rs.getString("emp_code"), rs.getString("name"),
                rs.getInt("department_id"), rs.getString("designation"),
                rs.getDouble("basic_salary"), rs.getDate("joined_on").toLocalDate(),
                rs.getString("dept_name"));
    }
}
