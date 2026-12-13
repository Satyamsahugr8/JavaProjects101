import java.util.concurrent.atomic.AtomicInteger;

public class ThreadsDemo {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger total = new AtomicInteger(0);   // safe for concurrent updates
        Thread[] workers = new Thread[4];

        for (int i = 0; i < workers.length; i++) {
            int id = i;
            workers[i] = new Thread(() -> {
                int sum = 0;
                for (int n = id * 25 + 1; n <= (id + 1) * 25; n++) sum += n;
                total.addAndGet(sum);
                System.out.println("Worker " + id + " summed its slice: " + sum);
            });
            workers[i].start();          // runs concurrently with the others
        }

        for (Thread w : workers) w.join();   // wait for every worker
        System.out.println("Total 1..100 across 4 threads = " + total.get());
    }
}
