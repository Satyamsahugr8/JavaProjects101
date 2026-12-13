import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Payslips: writing them, finding them, and totalling them up. */
public class PayslipDao {

    private static final String SELECT_JOINED =
        "SELECT p.id, p.employee_id, p.pay_month, p.basic, p.hra, p.da, p.pf, p.tax," +
        "       p.net_pay, p.generated_on, e.emp_code, e.name AS emp_name, d.name AS dept_name" +
        " FROM payslip p" +
        " JOIN employee e ON e.id = p.employee_id" +
        " JOIN department d ON d.id = e.department_id";

    public List<Payslip> findByMonth(String month) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE p.pay_month = ? ORDER BY e.emp_code")) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                List<Payslip> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public List<Payslip> findByEmployee(int employeeId) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_JOINED + " WHERE p.employee_id = ? ORDER BY p.pay_month DESC")) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Payslip> out = new ArrayList<>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        }
    }

    public boolean exists(int employeeId, String month) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM payslip WHERE employee_id = ? AND pay_month = ?")) {
            ps.setInt(1, employeeId);
            ps.setString(2, month);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Payslip p) throws SQLException {
        try (Connection c = Db.connect()) {
            return insert(c, p);
        }
    }

    /** Written on the caller's connection so a whole payroll run is one transaction. */
    public int insert(Connection c, Payslip p) throws SQLException {
        String sql = "INSERT INTO payslip(employee_id, pay_month, basic, hra, da, pf, tax," +
                     " net_pay, generated_on) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.employeeId());
            ps.setString(2, p.month());
            ps.setDouble(3, p.basic());
            ps.setDouble(4, p.hra());
            ps.setDouble(5, p.da());
            ps.setDouble(6, p.pf());
            ps.setDouble(7, p.tax());
            ps.setDouble(8, p.netPay());
            ps.setDate(9, Date.valueOf(p.generatedOn()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM payslip WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public double totalNetFor(String month) throws SQLException {
        try (Connection c = Db.connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COALESCE(SUM(net_pay), 0) FROM payslip WHERE pay_month = ?")) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    /** What each department costs in a given month. */
    public Map<String, Double> costByDepartment(String month) throws SQLException {
        String sql = "SELECT d.name, SUM(p.net_pay) AS cost" +
                     " FROM payslip p" +
                     " JOIN employee e ON e.id = p.employee_id" +
                     " JOIN department d ON d.id = e.department_id" +
                     " WHERE p.pay_month = ?" +
                     " GROUP BY d.name ORDER BY cost DESC";
        try (Connection c = Db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, Double> out = new LinkedHashMap<>();
                while (rs.next()) out.put(rs.getString(1), rs.getDouble(2));
                return out;
            }
        }
    }

    /** Total tax deducted per month, newest month first. */
    public Map<String, Double> taxByMonth() throws SQLException {
        String sql = "SELECT pay_month, SUM(tax) FROM payslip GROUP BY pay_month" +
                     " ORDER BY pay_month DESC";
        try (Connection c = Db.connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            Map<String, Double> out = new LinkedHashMap<>();
            while (rs.next()) out.put(rs.getString(1), rs.getDouble(2));
            return out;
        }
    }

    private Payslip map(ResultSet rs) throws SQLException {
        return new Payslip(rs.getInt("id"), rs.getInt("employee_id"), rs.getString("pay_month"),
                rs.getDouble("basic"), rs.getDouble("hra"), rs.getDouble("da"), rs.getDouble("pf"),
                rs.getDouble("tax"), rs.getDouble("net_pay"),
                rs.getDate("generated_on").toLocalDate(), rs.getString("emp_code"),
                rs.getString("emp_name"), rs.getString("dept_name"));
    }
}
