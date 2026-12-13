import java.sql.Connection;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * The payroll rules: who may be paid, how much, and the guarantee that a
 * month's run either produces every payslip or none at all.
 */
public class PayrollService {

    private final DepartmentDao departments = new DepartmentDao();
    private final EmployeeDao employees = new EmployeeDao();
    private final PayslipDao payslips = new PayslipDao();

    public static class RuleException extends Exception {
        public RuleException(String message) { super(message); }
    }

    // --- departments ------------------------------------------------------

    public List<Department> allDepartments() throws SQLException { return departments.findAll(); }

    public void addDepartment(Department d) throws SQLException, RuleException {
        if (d.name() == null || d.name().isBlank())
            throw new RuleException("A department needs a name.");
        try {
            departments.insert(d);
        } catch (SQLException e) {
            throw new RuleException("There is already a department called " + d.name() + ".");
        }
    }

    public void updateDepartment(Department d) throws SQLException, RuleException {
        if (d.name() == null || d.name().isBlank())
            throw new RuleException("A department needs a name.");
        departments.update(d);
    }

    public void removeDepartment(int id) throws SQLException, RuleException {
        if (!departments.delete(id))
            throw new RuleException("Staff are still assigned to this department.");
    }

    // --- employees --------------------------------------------------------

    public List<Employee> allEmployees() throws SQLException { return employees.findAll(); }

    public List<Employee> searchEmployees(String term) throws SQLException {
        return (term == null || term.isBlank()) ? employees.findAll() : employees.search(term);
    }

    public void hire(Employee e) throws SQLException, RuleException {
        validate(e);
        try {
            employees.insert(e);
        } catch (SQLException ex) {
            throw new RuleException("Employee code " + e.code() + " is already in use.");
        }
    }

    public void updateEmployee(Employee e) throws SQLException, RuleException {
        validate(e);
        employees.update(e);
    }

    public void removeEmployee(int id) throws SQLException { employees.delete(id); }

    private void validate(Employee e) throws RuleException {
        if (e.code() == null || e.code().isBlank())
            throw new RuleException("An employee needs a code.");
        if (e.name() == null || e.name().isBlank())
            throw new RuleException("An employee needs a name.");
        if (e.basicSalary() <= 0)
            throw new RuleException("The basic salary must be more than zero.");
    }

    // --- payroll ----------------------------------------------------------

    public List<Payslip> payslipsFor(String month) throws SQLException {
        return payslips.findByMonth(month);
    }

    public List<Payslip> historyOf(int employeeId) throws SQLException {
        return payslips.findByEmployee(employeeId);
    }

    /** Works out the figures for one employee without saving anything. */
    public Payslip preview(int employeeId, String month) throws SQLException, RuleException {
        Employee e = employees.findById(employeeId);
        if (e == null) throw new RuleException("That employee no longer exists.");
        return Payslip.compute(employeeId, month, e.basicSalary());
    }

    /** Generates and saves one payslip, refusing to pay the same month twice. */
    public Payslip generate(int employeeId, String month) throws SQLException, RuleException {
        checkMonth(month);
        if (payslips.exists(employeeId, month))
            throw new RuleException("A payslip for " + month + " has already been generated " +
                    "for this employee.");
        Payslip slip = preview(employeeId, month);
        payslips.insert(slip);
        return slip;
    }

    /**
     * The monthly run: everybody who has not been paid yet for that month, in one
     * transaction. If a single payslip fails, the whole run is rolled back, so
     * the month is never left half paid.
     */
    public int runPayroll(String month) throws SQLException, RuleException {
        checkMonth(month);
        List<Employee> staff = employees.findAll();
        int generated = 0;
        try (Connection c = Db.connect()) {
            c.setAutoCommit(false);
            try {
                for (Employee e : staff) {
                    if (payslips.exists(e.id(), month)) continue;   // already paid
                    payslips.insert(c, Payslip.compute(e.id(), month, e.basicSalary()));
                    generated++;
                }
                c.commit();
                return generated;
            } catch (SQLException ex) {
                c.rollback();
                throw new RuleException("Payroll run rolled back, nobody was paid: "
                        + ex.getMessage());
            }
        }
    }

    public void deletePayslip(int id) throws SQLException { payslips.delete(id); }

    private void checkMonth(String month) throws RuleException {
        try {
            YearMonth parsed = YearMonth.parse(month);
            if (parsed.isAfter(YearMonth.now()))
                throw new RuleException("A future month cannot be paid yet.");
        } catch (java.time.format.DateTimeParseException e) {
            throw new RuleException("Enter the month as yyyy-mm, for example " + YearMonth.now() + ".");
        }
    }

    // --- reports ----------------------------------------------------------

    public int headcount() throws SQLException { return employees.count(); }

    public int departmentCount() throws SQLException { return departments.count(); }

    public double monthlyCost(String month) throws SQLException {
        return payslips.totalNetFor(month);
    }

    public Map<String, Double> costByDepartment(String month) throws SQLException {
        return payslips.costByDepartment(month);
    }

    public Map<String, Double> taxByMonth() throws SQLException { return payslips.taxByMonth(); }

    public int paidCount(String month) throws SQLException {
        return payslips.findByMonth(month).size();
    }
}
