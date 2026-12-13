import java.util.*;

public class BST {
    private static class Node {
        int value; Node left, right;
        Node(int value) { this.value = value; }
    }

    private Node root;

    void insert(int value) { root = insert(root, value); }
    private Node insert(Node node, int value) {
        if (node == null) return new Node(value);
        if (value < node.value) node.left = insert(node.left, value);
        else if (value > node.value) node.right = insert(node.right, value);
        return node;
    }

    boolean contains(int value) {
        Node cur = root;
        while (cur != null) {
            if (value == cur.value) return true;
            cur = value < cur.value ? cur.left : cur.right;   // one direction only
        }
        return false;
    }

    List<Integer> inOrder() {
        List<Integer> out = new ArrayList<>();
        inOrder(root, out);
        return out;
    }
    private void inOrder(Node node, List<Integer> out) {
        if (node == null) return;
        inOrder(node.left, out);       // everything smaller, first
        out.add(node.value);           // then this node
        inOrder(node.right, out);      // then everything larger
    }

    public static void main(String[] args) {
        BST tree = new BST();
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80}) tree.insert(v);
        System.out.println("In-order (sorted): " + tree.inOrder());
        System.out.println("Contains 40? " + tree.contains(40));
        System.out.println("Contains 45? " + tree.contains(45));
    }
}
