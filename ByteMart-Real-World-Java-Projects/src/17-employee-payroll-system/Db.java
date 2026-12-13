import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;

/** Owns the database: connection settings, the schema, and the starting staff list. */
public final class Db {

    private static final String URL = "jdbc:h2:./data/payroll;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private Db() { }

    public static Connection connect() throws SQLException {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (Exception e) {
            throw new SQLException("Could not create the data folder", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String location() {
        return Path.of("data", "payroll.mv.db").toAbsolutePath().toString();
    }

    public static void init() throws SQLException {
        String department =
            "CREATE TABLE IF NOT EXISTS department (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  name VARCHAR(60) NOT NULL UNIQUE" +
            ")";

        String employee =
            "CREATE TABLE IF NOT EXISTS employee (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  emp_code VARCHAR(16) NOT NULL UNIQUE," +
            "  name VARCHAR(80) NOT NULL," +
            "  department_id INT NOT NULL," +
            "  designation VARCHAR(60)," +
            "  basic_salary DECIMAL(12,2) NOT NULL," +
            "  joined_on DATE NOT NULL," +
            "  CONSTRAINT fk_emp_dept FOREIGN KEY (department_id) REFERENCES department(id)" +
            ")";

        // One payslip per employee per month, enforced by the schema itself.
        String payslip =
            "CREATE TABLE IF NOT EXISTS payslip (" +
            "  id INT AUTO_INCREMENT PRIMARY KEY," +
            "  employee_id INT NOT NULL," +
            "  pay_month VARCHAR(7) NOT NULL," +
            "  basic DECIMAL(12,2) NOT NULL," +
            "  hra DECIMAL(12,2) NOT NULL," +
            "  da DECIMAL(12,2) NOT NULL," +
            "  pf DECIMAL(12,2) NOT NULL," +
            "  tax DECIMAL(12,2) NOT NULL," +
            "  net_pay DECIMAL(12,2) NOT NULL," +
            "  generated_on DATE NOT NULL," +
            "  CONSTRAINT uq_payslip UNIQUE (employee_id, pay_month)," +
            "  CONSTRAINT fk_slip_emp FOREIGN KEY (employee_id)" +
            "      REFERENCES employee(id) ON DELETE CASCADE" +
            ")";

        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute(department);
            s.execute(employee);
            s.execute(payslip);
        }
    }

    /** Fills a brand-new database with departments, staff and last month's payslips. */
    public static void seedIfEmpty() throws SQLException {
        try (Connection c = connect()) {
            if (count(c, "department") > 0) return;

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO department(name) VALUES (?)")) {
                for (String d : new String[]{"Engineering", "Sales", "Operations"}) {
                    ps.setString(1, d);
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO employee(emp_code, name, department_id, designation," +
                    " basic_salary, joined_on) VALUES (?,?,?,?,?,?)")) {
                addEmployee(ps, "BM-1001", "Arjun Saxena", 1, "Senior Engineer", 78000, 4);
                addEmployee(ps, "BM-1002", "Divya Raghavan", 1, "Engineer", 52000, 2);
                addEmployee(ps, "BM-1003", "Nikhil Bose", 1, "QA Engineer", 41000, 1);
                addEmployee(ps, "BM-2001", "Sana Merchant", 2, "Sales Manager", 64000, 3);
                addEmployee(ps, "BM-2002", "Vikas Chauhan", 2, "Executive", 31000, 1);
                addEmployee(ps, "BM-3001", "Leena Thomas", 3, "Operations Lead", 57000, 5);
            }

            // Last month is already paid, so the reports have something to show.
            String lastMonth = YearMonth.now().minusMonths(1).toString();
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO payslip(employee_id, pay_month, basic, hra, da, pf, tax," +
                    " net_pay, generated_on) VALUES (?,?,?,?,?,?,?,?,?)")) {
                for (int empId = 1; empId <= 6; empId++) {
                    double basic = basicFor(c, empId);
                    Payslip slip = Payslip.compute(empId, lastMonth, basic);
                    ps.setInt(1, empId);
                    ps.setString(2, lastMonth);
                    ps.setDouble(3, slip.basic());
                    ps.setDouble(4, slip.hra());
                    ps.setDouble(5, slip.da());
                    ps.setDouble(6, slip.pf());
                    ps.setDouble(7, slip.tax());
                    ps.setDouble(8, slip.netPay());
                    ps.setDate(9, Date.valueOf(LocalDate.now().withDayOfMonth(1).minusDays(1)));
                    ps.executeUpdate();
                }
            }
        }
    }

    private static void addEmployee(PreparedStatement ps, String code, String name, int deptId,
                                    String designation, double basic, int yearsAgo)
            throws SQLException {
        ps.setString(1, code);
        ps.setString(2, name);
        ps.setInt(3, deptId);
        ps.setString(4, designation);
        ps.setDouble(5, basic);
        ps.setDate(6, Date.valueOf(LocalDate.now().minusYears(yearsAgo)));
        ps.executeUpdate();
    }

    private static double basicFor(Connection c, int employeeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT basic_salary FROM employee WHERE id = ?")) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
