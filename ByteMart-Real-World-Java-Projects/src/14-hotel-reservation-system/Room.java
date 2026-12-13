/** One room on the floor plan. A record: the data never changes once loaded. */
public record Room(int id, String number, String type, double rate, int capacity) {
    @Override
    public String toString() {
        return "Room " + number + " - " + type;
    }
}
