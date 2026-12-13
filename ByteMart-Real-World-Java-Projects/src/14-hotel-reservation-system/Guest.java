/** Somebody who stays with us. */
public record Guest(int id, String name, String phone, String email, String city) {
    @Override
    public String toString() {
        return name + " (#" + id + ")";
    }
}
