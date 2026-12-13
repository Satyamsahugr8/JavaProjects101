public class NQueens {
    private int count = 0;
    private int[] firstSolution;

    void solve(int n) {
        place(new int[n], 0, n);
    }

    private void place(int[] cols, int row, int n) {
        if (row == n) {
            count++;
            if (firstSolution == null) firstSolution = cols.clone();
            return;
        }
        for (int c = 0; c < n; c++) {
            if (isSafe(cols, row, c)) {
                cols[row] = c;             // place
                place(cols, row + 1, n);   // recurse
                // (nothing to undo - the next iteration overwrites cols[row])
            }
        }
    }

    private boolean isSafe(int[] cols, int row, int c) {
        for (int r = 0; r < row; r++) {
            if (cols[r] == c) return false;                        // same column
            if (Math.abs(cols[r] - c) == Math.abs(r - row)) return false;  // diagonal
        }
        return true;
    }

    void printFirst(int n) {
        for (int r = 0; r < n; r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < n; c++) sb.append(firstSolution[r] == c ? "Q " : ". ");
            System.out.println(sb);
        }
    }

    public static void main(String[] args) {
        NQueens q = new NQueens();
        q.solve(8);
        System.out.println("8-Queens has " + q.count + " solutions. One of them:");
        q.printFirst(8);
    }
}
