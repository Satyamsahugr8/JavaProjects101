import java.io.IOException;
import java.nio.file.*;
import java.util.*;

class Account {
    final int number;
    final String holder;
    double balance;
    Account(int number, String holder, double balance) {
        this.number = number; this.holder = holder; this.balance = balance;
    }
    String toLine() { return number + "|" + holder + "|" + balance; }
    static Account fromLine(String l) {
        String[] p = l.split("\\|");
        return new Account(Integer.parseInt(p[0]), p[1], Double.parseDouble(p[2]));
    }
}

public class BankManagement {
    private final Map<Integer, Account> accounts = new LinkedHashMap<>();
    private final Path file = Path.of("bank-data.txt");
    private int nextNumber = 1001;

    int open(String holder, double opening) {
        Account acc = new Account(nextNumber++, holder, Math.max(0, opening));
        accounts.put(acc.number, acc);
        System.out.printf("Opened #%d for %s with Rs %.2f%n", acc.number, holder, acc.balance);
        return acc.number;
    }

    boolean deposit(int number, double amount) {
        Account acc = accounts.get(number);
        if (acc == null || amount <= 0) return false;
        acc.balance += amount;
        return true;
    }

    boolean withdraw(int number, double amount) {
        Account acc = accounts.get(number);
        if (acc == null || amount <= 0 || amount > acc.balance) return false;
        acc.balance -= amount;
        return true;
    }

    boolean transfer(int from, int to, double amount) {
        if (!withdraw(from, amount)) return false;
        if (!deposit(to, amount)) { deposit(from, amount); return false; }  // roll back
        return true;
    }

    void save() throws IOException {
        List<String> lines = new ArrayList<>();
        accounts.values().forEach(a -> lines.add(a.toLine()));
        Files.write(file, lines);
    }

    void load() throws IOException {
        if (!Files.exists(file)) return;
        accounts.clear();
        for (String l : Files.readAllLines(file)) {
            Account a = Account.fromLine(l);
            accounts.put(a.number, a);
        }
    }

    void printAll() {
        System.out.println("Accounts:");
        accounts.values().forEach(a ->
            System.out.printf("  #%d %-10s Rs %.2f%n", a.number, a.holder, a.balance));
    }

    public static void main(String[] args) throws IOException {
        BankManagement bank = new BankManagement();
        int a = bank.open("Aditi", 5000);
        int b = bank.open("Karan", 2000);

        System.out.println("Deposit 1500 to Aditi : " + bank.deposit(a, 1500));
        System.out.println("Withdraw 9999 Karan   : " + bank.withdraw(b, 9999));  // false
        System.out.println("Transfer 3000 A->B    : " + bank.transfer(a, b, 3000));
        bank.printAll();

        bank.save();
        bank.load();
        System.out.println("After save + reload:");
        bank.printAll();

        Files.deleteIfExists(bank.file);
    }
}
