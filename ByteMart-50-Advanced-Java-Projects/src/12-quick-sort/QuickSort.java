import java.util.Arrays;

public class QuickSort {

    static void sort(int[] a, int lo, int hi) {
        if (lo >= hi) return;
        int p = partition(a, lo, hi);
        sort(a, lo, p - 1);
        sort(a, p + 1, hi);
    }

    private static int partition(int[] a, int lo, int hi) {
        int pivot = a[hi];
        int i = lo - 1;                 // boundary of the "smaller" region
        for (int j = lo; j < hi; j++) {
            if (a[j] < pivot) { i++; swap(a, i, j); }
        }
        swap(a, i + 1, hi);             // drop the pivot into place
        return i + 1;
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        int[] a = {10, 7, 8, 9, 1, 5, 3};
        System.out.println("Before: " + Arrays.toString(a));
        sort(a, 0, a.length - 1);
        System.out.println("After : " + Arrays.toString(a));
    }
}
