import java.time.LocalDate;

/** Somebody on the payroll. The department name comes from the DAO's join. */
public record Employee(int id, String code, String name, int departmentId, String designation,
                       double basicSalary, LocalDate joinedOn, String departmentName) {
    @Override
    public String toString() { return code + " - " + name; }
}
