import java.util.concurrent.*;

public class ProducerConsumer {

    private static final int POISON = -1;   // the "stop" sentinel

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(5);   // bounded

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 10; i++) {
                    queue.put(i);                        // blocks if the queue is full
                    System.out.println("Produced " + i);
                }
                queue.put(POISON);
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });

        Thread consumer = new Thread(() -> {
            try {
                int item;
                while ((item = queue.take()) != POISON) { // blocks if the queue is empty
                    System.out.println("           consumed " + item);
                    Thread.sleep(20);
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("Done.");
    }
}
