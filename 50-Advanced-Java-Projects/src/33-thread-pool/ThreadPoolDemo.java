import java.util.*;
import java.util.concurrent.*;

public class ThreadPoolDemo {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<Integer>> futures = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            int n = i;
            futures.add(pool.submit(() -> {          // a Callable<Integer>
                int factorial = 1;
                for (int k = 2; k <= n; k++) factorial *= k;
                return factorial;
            }));
        }

        int sum = 0;
        for (int i = 0; i < futures.size(); i++) {
            int result = futures.get(i).get();       // blocks until this task is done
            System.out.println((i + 1) + "! = " + result);
            sum += result;
        }
        System.out.println("Sum of factorials = " + sum);

        pool.shutdown();                             // release the threads
    }
}
