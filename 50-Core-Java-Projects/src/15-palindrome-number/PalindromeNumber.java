public class PalindromeNumber {

    static boolean isPalindrome(int n) {
        if (n < 0) return false;
        int original = n, reversed = 0;
        while (n != 0) {
            reversed = reversed * 10 + n % 10;
            n /= 10;
        }
        return original == reversed;
    }

    public static void main(String[] args) {
        int[] tests = {121, 123, 1331, 12321, 100};
        for (int n : tests) {
            System.out.println(n + " -> " + (isPalindrome(n) ? "palindrome" : "not"));
        }
    }
}
