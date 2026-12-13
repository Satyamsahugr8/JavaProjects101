public class MultiplicationTable {
    public static void main(String[] args) {
        int n = 10;

        System.out.print("    ");
        for (int c = 1; c <= n; c++) System.out.printf("%4d", c);
        System.out.println();

        for (int r = 1; r <= n; r++) {          // outer loop: rows
            System.out.printf("%3d:", r);
            for (int c = 1; c <= n; c++) {      // inner loop: columns
                System.out.printf("%4d", r * c);
            }
            System.out.println();               // end of a row
        }
    }
}
