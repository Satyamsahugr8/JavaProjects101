import java.io.IOException;
import java.nio.file.*;
import java.util.*;

class Contact {
    final String name, phone, email;
    Contact(String name, String phone, String email) {
        this.name = name; this.phone = phone; this.email = email;
    }
    String toLine() { return name + "|" + phone + "|" + email; }
    static Contact fromLine(String line) {
        String[] p = line.split("\\|");
        return new Contact(p[0], p[1], p[2]);
    }
}

public class ContactManager {
    private final Map<String, Contact> contacts = new LinkedHashMap<>();
    private final Path file = Path.of("contacts.txt");

    void add(String name, String phone, String email) {
        if (!phone.matches("[0-9-]{7,15}")) {          // validate before storing
            System.out.println("  Rejected " + name + ": bad phone '" + phone + "'");
            return;
        }
        contacts.put(name, new Contact(name, phone, email));
        System.out.println("  Added " + name);
    }

    void find(String name) {
        Contact c = contacts.get(name);
        System.out.println(c == null ? "  " + name + " not found"
                                     : "  " + name + " -> " + c.phone + ", " + c.email);
    }

    void save() throws IOException {
        List<String> lines = new ArrayList<>();
        contacts.values().forEach(c -> lines.add(c.toLine()));
        Files.write(file, lines);
        System.out.println("  Saved " + lines.size() + " contacts");
    }

    void load() throws IOException {
        contacts.clear();
        for (String line : Files.readAllLines(file)) {
            Contact c = Contact.fromLine(line);
            contacts.put(c.name, c);
        }
        System.out.println("  Loaded " + contacts.size() + " contacts");
    }

    public static void main(String[] args) throws IOException {
        ContactManager cm = new ContactManager();
        System.out.println("Adding contacts:");
        cm.add("Aditi", "98100-11111", "aditi@mail.com");
        cm.add("Karan", "12", "karan@mail.com");           // rejected
        cm.add("Meghali", "98100-33333", "meg@mail.com");

        System.out.println("Saving and reloading:");
        cm.save();
        cm.load();

        System.out.println("Searching:");
        cm.find("Aditi");
        cm.find("Rahul");

        Files.deleteIfExists(cm.file);
    }
}
