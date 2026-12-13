public class BaseConverter {

    static String toBase(int n, int base) {
        if (n == 0) return "0";
        String digits = "0123456789ABCDEF";
        StringBuilder sb = new StringBuilder();
        while (n != 0) {
            sb.append(digits.charAt(n % base));   // collect the remainder as a digit
            n /= base;
        }
        return sb.reverse().toString();           // remainders came out backwards
    }

    public static void main(String[] args) {
        int n = 156;
        System.out.println(n + " in binary : " + toBase(n, 2));
        System.out.println(n + " in octal  : " + toBase(n, 8));
        System.out.println(n + " in hex    : " + toBase(n, 16));
        System.out.println("Check (hex)  : " + Integer.toHexString(n).toUpperCase());
    }
}
