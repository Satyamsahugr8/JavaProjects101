import java.util.*;

public class Graph {
    private final Map<Integer, List<Integer>> adj = new HashMap<>();

    void addEdge(int a, int b) {
        adj.computeIfAbsent(a, k -> new ArrayList<>()).add(b);
        adj.computeIfAbsent(b, k -> new ArrayList<>()).add(a);   // undirected
    }

    List<Integer> bfs(int start) {
        List<Integer> order = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(start); seen.add(start);
        while (!queue.isEmpty()) {
            int node = queue.poll();
            order.add(node);
            for (int next : adj.getOrDefault(node, List.of())) {
                if (seen.add(next)) queue.offer(next);   // add returns false if already there
            }
        }
        return order;
    }

    List<Integer> dfs(int start) {
        List<Integer> order = new ArrayList<>();
        dfs(start, new HashSet<>(), order);
        return order;
    }
    private void dfs(int node, Set<Integer> seen, List<Integer> order) {
        if (!seen.add(node)) return;
        order.add(node);
        for (int next : adj.getOrDefault(node, List.of())) dfs(next, seen, order);
    }

    public static void main(String[] args) {
        Graph g = new Graph();
        g.addEdge(1, 2); g.addEdge(1, 3); g.addEdge(2, 4);
        g.addEdge(3, 4); g.addEdge(4, 5);
        System.out.println("BFS from 1: " + g.bfs(1));
        System.out.println("DFS from 1: " + g.dfs(1));
    }
}
