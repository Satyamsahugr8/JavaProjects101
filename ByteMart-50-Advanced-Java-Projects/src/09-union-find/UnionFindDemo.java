public class UnionFindDemo {
    private final int[] parent, rank;
    private int groups;

    UnionFindDemo(int n) {
        parent = new int[n];
        rank = new int[n];
        groups = n;
        for (int i = 0; i < n; i++) parent[i] = i;   // each starts alone
    }

    int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);   // path compression
        return parent[x];
    }

    void union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return;
        if (rank[ra] < rank[rb]) { int t = ra; ra = rb; rb = t; }   // taller stays root
        parent[rb] = ra;
        if (rank[ra] == rank[rb]) rank[ra]++;
        groups--;
    }

    boolean connected(int a, int b) { return find(a) == find(b); }
    int groupCount() { return groups; }

    public static void main(String[] args) {
        UnionFindDemo uf = new UnionFindDemo(6);
        uf.union(0, 1); uf.union(1, 2); uf.union(3, 4);
        System.out.println("0 connected to 2? " + uf.connected(0, 2));
        System.out.println("0 connected to 3? " + uf.connected(0, 3));
        System.out.println("Distinct groups : " + uf.groupCount());
        uf.union(2, 3);
        System.out.println("After union(2,3): " + uf.groupCount() + " groups");
    }
}
