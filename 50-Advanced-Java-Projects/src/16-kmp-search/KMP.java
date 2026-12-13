import java.util.*;

public class KMP {

    static int[] buildTable(String pattern) {
        int[] table = new int[pattern.length()];
        int len = 0;
        for (int i = 1; i < pattern.length(); ) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                table[i++] = ++len;
            } else if (len > 0) {
                len = table[len - 1];      // fall back, without moving i
            } else {
                table[i++] = 0;
            }
        }
        return table;
    }

    static List<Integer> search(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        int[] table = buildTable(pattern);
        int i = 0, j = 0;
        while (i < text.length()) {
            if (text.charAt(i) == pattern.charAt(j)) {
                i++; j++;
                if (j == pattern.length()) { matches.add(i - j); j = table[j - 1]; }
            } else if (j > 0) {
                j = table[j - 1];          // jump, do not rescan the text
            } else {
                i++;
            }
        }
        return matches;
    }

    public static void main(String[] args) {
        String text = "abxabcabcaby";
        String pattern = "abcaby";
        System.out.println("Pattern found at indices: " + search(text, pattern));
    }
}
