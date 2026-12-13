import java.util.*;

public class DijkstraDemo {

    record Edge(int to, int weight) {}

    static int[] shortestPaths(Map<Integer, List<Edge>> graph, int source, int n) {
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[source] = 0;

        // Priority queue ordered by current distance — always expand the nearest.
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{source, 0});

        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int node = top[0], d = top[1];
            if (d > dist[node]) continue;              // a stale, longer entry

            for (Edge e : graph.getOrDefault(node, List.of())) {
                int nd = d + e.weight();
                if (nd < dist[e.to()]) {               // relax
                    dist[e.to()] = nd;
                    pq.offer(new int[]{e.to(), nd});
                }
            }
        }
        return dist;
    }

    public static void main(String[] args) {
        Map<Integer, List<Edge>> graph = new HashMap<>();
        graph.put(0, List.of(new Edge(1, 4), new Edge(2, 1)));
        graph.put(1, List.of(new Edge(3, 1)));
        graph.put(2, List.of(new Edge(1, 2), new Edge(3, 5)));
        graph.put(3, List.of());

        int[] dist = shortestPaths(graph, 0, 4);
        for (int i = 0; i < dist.length; i++) {
            System.out.println("0 -> " + i + " : distance " + dist[i]);
        }
    }
}
