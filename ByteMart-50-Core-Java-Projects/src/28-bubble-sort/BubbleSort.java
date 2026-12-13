import java.util.Arrays;

public class BubbleSort {

    static void sort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                if (a[j] > a[j + 1]) {
                    int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
                    swapped = true;
                }
            }
            if (!swapped) break;        // a clean pass means we are done
        }
    }

    public static void main(String[] args) {
        int[] a = {64, 34, 25, 12, 22, 11, 90};
        System.out.println("Before: " + Arrays.toString(a));
        sort(a);
        System.out.println("After : " + Arrays.toString(a));
    }
}
