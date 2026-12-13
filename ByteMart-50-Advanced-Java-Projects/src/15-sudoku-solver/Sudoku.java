public class Sudoku {

    static boolean solve(int[][] board) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0) {
                    for (int d = 1; d <= 9; d++) {
                        if (isValid(board, r, c, d)) {
                            board[r][c] = d;                 // try
                            if (solve(board)) return true;   // recurse
                            board[r][c] = 0;                 // undo - backtrack
                        }
                    }
                    return false;   // no digit worked here
                }
            }
        }
        return true;   // no empty cells left
    }

    static boolean isValid(int[][] b, int r, int c, int d) {
        for (int i = 0; i < 9; i++) {
            if (b[r][i] == d || b[i][c] == d) return false;
            if (b[r / 3 * 3 + i / 3][c / 3 * 3 + i % 3] == d) return false;   // 3x3 box
        }
        return true;
    }

    public static void main(String[] args) {
        int[][] board = {
            {5,3,0, 0,7,0, 0,0,0}, {6,0,0, 1,9,5, 0,0,0}, {0,9,8, 0,0,0, 0,6,0},
            {8,0,0, 0,6,0, 0,0,3}, {4,0,0, 8,0,3, 0,0,1}, {7,0,0, 0,2,0, 0,0,6},
            {0,6,0, 0,0,0, 2,8,0}, {0,0,0, 4,1,9, 0,0,5}, {0,0,0, 0,8,0, 0,7,9}
        };
        if (solve(board)) {
            for (int[] row : board) {
                StringBuilder sb = new StringBuilder();
                for (int v : row) sb.append(v).append(' ');
                System.out.println(sb.toString().trim());
            }
        }
    }
}
