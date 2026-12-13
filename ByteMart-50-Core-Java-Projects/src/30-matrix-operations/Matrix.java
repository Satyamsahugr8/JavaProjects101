import java.util.Arrays;

public class Matrix {

    static int[][] multiply(int[][] a, int[][] b) {
        int n = a.length, m = b[0].length, k = b.length;
        int[][] r = new int[n][m];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                for (int x = 0; x < k; x++)      // the dot product
                    r[i][j] += a[i][x] * b[x][j];
        return r;
    }

    static int[][] transpose(int[][] a) {
        int[][] t = new int[a[0].length][a.length];
        for (int i = 0; i < a.length; i++)
            for (int j = 0; j < a[0].length; j++)
                t[j][i] = a[i][j];
        return t;
    }

    static void print(String label, int[][] m) {
        System.out.println(label);
        for (int[] row : m) System.out.println("  " + Arrays.toString(row));
    }

    public static void main(String[] args) {
        int[][] a = {{1, 2}, {3, 4}};
        int[][] b = {{5, 6}, {7, 8}};
        print("A x B:", multiply(a, b));
        print("transpose(A):", transpose(a));
    }
}
