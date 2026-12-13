public class PerfectNumber {

    static boolean isPerfect(int n) {
        if (n < 2) return false;
        int sum = 1;                         // 1 divides everything
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) {
                sum += i;
                if (i != n / i) sum += n / i;   // add the paired divisor too
            }
        }
        return sum == n;
    }

    public static void main(String[] args) {
        System.out.print("Perfect numbers under 10000: ");
        for (int i = 2; i < 10000; i++) {
            if (isPerfect(i)) System.out.print(i + " ");
        }
        System.out.println();
    }
}
