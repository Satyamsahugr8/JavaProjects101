/** Somebody we buy from. */
public record Supplier(int id, String name, String phone, String city) {
    @Override
    public String toString() {
        return name + (city == null || city.isBlank() ? "" : " - " + city);
    }
}
