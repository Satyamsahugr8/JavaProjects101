import java.util.Arrays;

public class Search {

    static int linear(int[] a, int target) {
        for (int i = 0; i < a.length; i++) {
            if (a[i] == target) return i;
        }
        return -1;
    }

    static int binary(int[] sorted, int target) {
        int lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;          // midpoint, overflow-safe
            if (sorted[mid] == target) return mid;
            if (sorted[mid] < target) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 9, 1, 7, 3, 8};
        System.out.println("Linear, find 7 -> index " + linear(a, 7));

        int[] sorted = a.clone();
        Arrays.sort(sorted);                    // binary search NEEDS this
        System.out.println("Sorted: " + Arrays.toString(sorted));
        System.out.println("Binary, find 7 -> index " + binary(sorted, 7));
    }
}
