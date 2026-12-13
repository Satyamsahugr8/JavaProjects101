import java.util.*;

public class PhoneBook {
    private final Map<String, String> contacts = new HashMap<>();

    void save(String name, String number) { contacts.put(name, number); }
    String lookup(String name) { return contacts.getOrDefault(name, "not found"); }
    void delete(String name) { contacts.remove(name); }

    void listAll() {
        new TreeMap<>(contacts).forEach((name, num) ->   // TreeMap sorts by key
            System.out.printf("  %-10s %s%n", name, num));
    }

    public static void main(String[] args) {
        PhoneBook pb = new PhoneBook();
        pb.save("Aditi", "98100-11111");
        pb.save("Karan", "98100-22222");
        pb.save("Aditi", "98100-99999");     // same key: updates

        System.out.println("Aditi -> " + pb.lookup("Aditi"));
        System.out.println("Rahul -> " + pb.lookup("Rahul"));
        pb.delete("Karan");
        System.out.println("All contacts:");
        pb.listAll();
    }
}
