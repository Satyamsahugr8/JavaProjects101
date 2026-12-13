/** A department. Payroll cost is reported one of these at a time. */
public record Department(int id, String name) {
    @Override
    public String toString() { return name; }
}
