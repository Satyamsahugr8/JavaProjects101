import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class JobQueue {

    static final class Job {
        final int id;
        final int failuresBeforeSuccess;   // simulate transient failures
        int attempts = 0;
        Job(int id, int failuresBeforeSuccess) { this.id = id; this.failuresBeforeSuccess = failuresBeforeSuccess; }
        void run() {
            attempts++;
            if (attempts <= failuresBeforeSuccess)
                throw new RuntimeException("transient failure");
        }
    }

    private final BlockingQueue<Job> queue = new LinkedBlockingQueue<>();
    private final int workerCount, maxAttempts;
    private final AtomicInteger completed = new AtomicInteger();
    private final AtomicInteger retried   = new AtomicInteger();
    private final AtomicInteger failed    = new AtomicInteger();
    private volatile boolean running = true;
    private CountDownLatch remaining;
    private final List<Thread> workers = new ArrayList<>();

    JobQueue(int workerCount, int maxAttempts) { this.workerCount = workerCount; this.maxAttempts = maxAttempts; }

    void submit(Job job) { queue.offer(job); }

    void start(int totalJobs) {
        remaining = new CountDownLatch(totalJobs);
        for (int w = 0; w < workerCount; w++) {
            Thread t = new Thread(this::workerLoop, "worker-" + w);
            workers.add(t);
            t.start();
        }
    }

    private void workerLoop() {
        while (running) {
            Job job;
            try { job = queue.poll(150, TimeUnit.MILLISECONDS); }
            catch (InterruptedException e) { return; }
            if (job == null) continue;

            try {
                job.run();
                completed.incrementAndGet();
                System.out.printf("[%s] job %d done on attempt %d%n", Thread.currentThread().getName(), job.id, job.attempts);
                remaining.countDown();
            } catch (RuntimeException ex) {
                if (job.attempts < maxAttempts) {
                    retried.incrementAndGet();
                    queue.offer(job);                    // requeue for another try
                } else {
                    failed.incrementAndGet();
                    System.out.printf("[%s] job %d GAVE UP after %d attempts%n", Thread.currentThread().getName(), job.id, job.attempts);
                    remaining.countDown();
                }
            }
        }
    }

    void awaitAndShutdown() throws InterruptedException {
        remaining.await();                               // block until every job reaches a terminal state
        running = false;                                 // signal workers to stop
        for (Thread t : workers) t.join();               // graceful shutdown
    }

    void printSummary() {
        System.out.printf("%nSummary: %d completed, %d retries, %d failed%n",
                completed.get(), retried.get(), failed.get());
    }

    public static void main(String[] args) throws Exception {
        JobQueue pool = new JobQueue(3, 3);              // 3 workers, up to 3 attempts each

        int[] failurePlan = {0, 1, 0, 2, 0, 1, 0, 3, 0, 0};   // job 8 needs 3 fails -> exceeds limit
        for (int i = 0; i < failurePlan.length; i++) pool.submit(new Job(i + 1, failurePlan[i]));

        System.out.println("Submitting " + failurePlan.length + " jobs to 3 workers...\n");
        pool.start(failurePlan.length);
        pool.awaitAndShutdown();
        pool.printSummary();
    }
}
