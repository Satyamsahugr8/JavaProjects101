public class DigitOps {

    static int reverse(int n) {
        int result = 0;
        while (n != 0) {
            result = result * 10 + n % 10;   // push the last digit onto the result
            n /= 10;                          // drop it from the source
        }
        return result;
    }

    static int digitSum(int n) {
        int sum = 0;
        n = Math.abs(n);
        while (n != 0) {
            sum += n % 10;
            n /= 10;
        }
        return sum;
    }

    public static void main(String[] args) {
        int n = 481925;
        System.out.println("Number   : " + n);
        System.out.println("Reversed : " + reverse(n));
        System.out.println("Digit sum: " + digitSum(n));
    }
}
