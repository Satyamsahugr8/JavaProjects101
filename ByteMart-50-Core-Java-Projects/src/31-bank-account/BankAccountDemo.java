class BankAccount {
    private final String owner;
    private double balance;          // private: the whole point of this exercise

    BankAccount(String owner, double opening) {
        this.owner = owner;
        this.balance = Math.max(0, opening);
    }

    void deposit(double amount) {
        if (amount <= 0) { System.out.println("Deposit must be positive."); return; }
        balance += amount;
        System.out.printf("Deposited %.2f, balance %.2f%n", amount, balance);
    }

    void withdraw(double amount) {
        if (amount <= 0) { System.out.println("Withdrawal must be positive."); return; }
        if (amount > balance) { System.out.println("Insufficient funds."); return; }
        balance -= amount;
        System.out.printf("Withdrew %.2f, balance %.2f%n", amount, balance);
    }

    double getBalance() { return balance; }   // read-only access from outside
}

public class BankAccountDemo {
    public static void main(String[] args) {
        BankAccount acc = new BankAccount("Prakhar", 1000);
        acc.deposit(500);
        acc.withdraw(2000);      // refused
        acc.withdraw(300);
        System.out.printf("Final balance for owner: %.2f%n", acc.getBalance());
    }
}
