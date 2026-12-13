public class PalindromeString {

    static boolean isPalindrome(String s) {
        // Keep only letters and digits, lowercase them.
        String clean = s.toLowerCase().replaceAll("[^a-z0-9]", "");
        int i = 0, j = clean.length() - 1;
        while (i < j) {
            if (clean.charAt(i) != clean.charAt(j)) return false;
            i++; j--;
        }
        return true;
    }

    public static void main(String[] args) {
        String[] tests = {"racecar", "A man, a plan, a canal: Panama", "hello", "Was it a car or a cat I saw?"};
        for (String s : tests) {
            System.out.println(isPalindrome(s) + "  <- \"" + s + "\"");
        }
    }
}
