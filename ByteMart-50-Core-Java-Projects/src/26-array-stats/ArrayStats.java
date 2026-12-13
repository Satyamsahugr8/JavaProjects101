public class ArrayStats {
    public static void main(String[] args) {
        int[] data = {23, 8, 42, 15, 4, 16, 91, 30};

        int min = data[0], max = data[0];
        long sum = 0;
        for (int x : data) {              // ONE pass finds all of it
            if (x < min) min = x;
            if (x > max) max = x;
            sum += x;
        }

        System.out.println("Min     : " + min);
        System.out.println("Max     : " + max);
        System.out.println("Sum     : " + sum);
        System.out.printf ("Average : %.2f%n", (double) sum / data.length);
        System.out.println("Range   : " + (max - min));
    }
}
