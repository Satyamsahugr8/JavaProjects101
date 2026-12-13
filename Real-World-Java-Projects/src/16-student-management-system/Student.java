import java.time.LocalDate;

/** One student on the roll. */
public record Student(int id, String rollNo, String name, String email,
                      String phone, LocalDate admittedOn) {
    @Override
    public String toString() {
        return rollNo + " - " + name;
    }
}
