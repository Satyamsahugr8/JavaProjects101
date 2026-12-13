import java.util.*;

class Book {
    final int id; final String title; boolean available = true;
    Book(int id, String title) { this.id = id; this.title = title; }
}

public class LibraryManagement {
    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private final Map<String, Integer> members = new LinkedHashMap<>();   // name -> books held
    private final Map<Integer, String> borrowedBy = new HashMap<>();      // bookId -> member
    private int nextBookId = 1;

    void addBook(String title) {
        Book b = new Book(nextBookId++, title);
        books.put(b.id, b);
    }

    void addMember(String name) { members.putIfAbsent(name, 0); }

    boolean issue(int bookId, String member) {
        Book b = books.get(bookId);
        if (b == null || !b.available || !members.containsKey(member)) return false;
        if (members.get(member) >= 3) return false;      // borrowing limit
        b.available = false;
        borrowedBy.put(bookId, member);
        members.merge(member, 1, Integer::sum);
        return true;
    }

    boolean giveBack(int bookId) {
        Book b = books.get(bookId);
        if (b == null || b.available) return false;
        String member = borrowedBy.remove(bookId);
        members.merge(member, -1, Integer::sum);
        b.available = true;
        return true;
    }

    void report() {
        System.out.println("Catalogue:");
        books.values().forEach(b -> System.out.printf("  [%d] %-24s %s%n",
            b.id, b.title, b.available ? "available" : "borrowed by " + borrowedBy.get(b.id)));
    }

    public static void main(String[] args) {
        LibraryManagement lib = new LibraryManagement();
        for (String t : new String[]{"Effective Java", "Clean Code", "Refactoring"}) lib.addBook(t);
        lib.addMember("Aditi");
        lib.addMember("Karan");

        System.out.println("Issue book 1 to Aditi : " + lib.issue(1, "Aditi"));
        System.out.println("Issue book 1 to Karan : " + lib.issue(1, "Karan"));   // false, taken
        System.out.println("Issue book 2 to Karan : " + lib.issue(2, "Karan"));
        lib.report();

        System.out.println("Return book 1         : " + lib.giveBack(1));
        lib.report();
    }
}
