import java.util.Arrays;

public class AnagramChecker {

    static boolean areAnagrams(String a, String b) {
        char[] x = clean(a), y = clean(b);
        if (x.length != y.length) return false;
        Arrays.sort(x);
        Arrays.sort(y);
        return Arrays.equals(x, y);
    }

    static char[] clean(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9]", "").toCharArray();
    }

    public static void main(String[] args) {
        System.out.println(areAnagrams("listen", "silent"));            // true
        System.out.println(areAnagrams("Dormitory", "Dirty room"));     // true
        System.out.println(areAnagrams("hello", "world"));              // false
    }
}
