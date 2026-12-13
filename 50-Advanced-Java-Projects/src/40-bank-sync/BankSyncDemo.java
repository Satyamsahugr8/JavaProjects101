public class BankSyncDemo {

    static class Account {
        private long balance = 0;
        synchronized void deposit(long amount) {   // one thread at a time
            balance += amount;
        }
        long getBalance() { return balance; }
    }

    public static void main(String[] args) throws InterruptedException {
        Account account = new Account();
        int threads = 8, depositsEach = 10000;

        Thread[] pool = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            pool[i] = new Thread(() -> {
                for (int k = 0; k < depositsEach; k++) account.deposit(1);
            });
            pool[i].start();
        }
        for (Thread t : pool) t.join();

        long expected = (long) threads * depositsEach;
        System.out.println("Expected balance: " + expected);
        System.out.println("Actual balance  : " + account.getBalance());
        System.out.println("Correct? " + (account.getBalance() == expected));
    }
}
