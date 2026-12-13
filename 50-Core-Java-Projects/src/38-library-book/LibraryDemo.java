import java.util.*;

class Book {
    final String title;
    boolean borrowed = false;
    Book(String title) { this.title = title; }
}

class Library {
    private final List<Book> books = new ArrayList<>();

    void add(String title) { books.add(new Book(title)); }

    boolean borrow(String title) {
        for (Book b : books) {
            if (b.title.equals(title) && !b.borrowed) {
                b.borrowed = true;
                return true;
            }
        }
        return false;
    }

    void giveBack(String title) {
        for (Book b : books) if (b.title.equals(title)) b.borrowed = false;
    }

    void listAvailable() {
        System.out.println("Available:");
        for (Book b : books) if (!b.borrowed) System.out.println("  - " + b.title);
    }
}

public class LibraryDemo {
    public static void main(String[] args) {
        Library lib = new Library();
        lib.add("Effective Java");
        lib.add("Clean Code");
        lib.add("The Pragmatic Programmer");

        System.out.println("Borrowed Clean Code: " + lib.borrow("Clean Code"));
        lib.listAvailable();
        lib.giveBack("Clean Code");
        System.out.println("After returning it:");
        lib.listAvailable();
    }
}
