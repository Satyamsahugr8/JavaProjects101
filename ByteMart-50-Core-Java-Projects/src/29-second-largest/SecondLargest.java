public class SecondLargest {

    static Integer secondLargest(int[] a) {
        long first = Long.MIN_VALUE, second = Long.MIN_VALUE;
        for (int x : a) {
            if (x > first) {
                second = first;      // the old champion is dethroned to second
                first = x;
            } else if (x > second && x < first) {
                second = x;
            }
        }
        return second == Long.MIN_VALUE ? null : (int) second;
    }

    public static void main(String[] args) {
        System.out.println(secondLargest(new int[]{12, 35, 1, 10, 34, 1}));  // 34
        System.out.println(secondLargest(new int[]{10, 10, 10}));            // null
        System.out.println(secondLargest(new int[]{5, 8}));                  // 5
    }
}
