public class StringReversal {

    static String withBuilder(String s) {
        return new StringBuilder(s).reverse().toString();
    }

    static String withLoop(String s) {
        char[] c = s.toCharArray();
        int i = 0, j = c.length - 1;
        while (i < j) {                     // two pointers, moving inward
            char t = c[i]; c[i] = c[j]; c[j] = t;
            i++; j--;
        }
        return new String(c);
    }

    static String withRecursion(String s) {
        if (s.length() <= 1) return s;
        return withRecursion(s.substring(1)) + s.charAt(0);
    }

    public static void main(String[] args) {
        String s = "ByteMart";
        System.out.println("Builder   : " + withBuilder(s));
        System.out.println("Loop      : " + withLoop(s));
        System.out.println("Recursion : " + withRecursion(s));
    }
}
