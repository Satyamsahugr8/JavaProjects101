import java.util.*;

public class Trie {
    private static class Node {
        Map<Character, Node> children = new HashMap<>();
        boolean isWord;
    }

    private final Node root = new Node();

    void insert(String word) {
        Node cur = root;
        for (char c : word.toCharArray()) {
            cur = cur.children.computeIfAbsent(c, k -> new Node());
        }
        cur.isWord = true;
    }

    boolean search(String word) {
        Node node = walk(word);
        return node != null && node.isWord;
    }

    boolean startsWith(String prefix) { return walk(prefix) != null; }

    private Node walk(String s) {
        Node cur = root;
        for (char c : s.toCharArray()) {
            cur = cur.children.get(c);
            if (cur == null) return null;
        }
        return cur;
    }

    List<String> withPrefix(String prefix) {
        List<String> out = new ArrayList<>();
        Node start = walk(prefix);
        if (start != null) collect(start, prefix, out);
        return out;
    }
    private void collect(Node node, String path, List<String> out) {
        if (node.isWord) out.add(path);
        node.children.forEach((c, child) -> collect(child, path + c, out));
    }

    public static void main(String[] args) {
        Trie trie = new Trie();
        for (String w : new String[]{"car", "card", "care", "cat", "dog"}) trie.insert(w);
        System.out.println("search('card')     : " + trie.search("card"));
        System.out.println("search('ca')       : " + trie.search("ca"));
        System.out.println("startsWith('ca')   : " + trie.startsWith("ca"));
        System.out.println("words with 'car'   : " + trie.withPrefix("car"));
    }
}
