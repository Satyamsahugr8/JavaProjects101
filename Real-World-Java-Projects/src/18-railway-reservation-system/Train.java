/** One service on the timetable. */
public record Train(int id, String number, String name, String source, String destination,
                    String departsAt, int totalSeats, double fare) {
    @Override
    public String toString() {
        return number + " " + name + " (" + source + " to " + destination + ")";
    }
}
