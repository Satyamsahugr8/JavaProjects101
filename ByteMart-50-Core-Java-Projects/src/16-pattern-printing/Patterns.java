public class Patterns {

    static void pyramid(int rows) {
        for (int r = 1; r <= rows; r++) {
            for (int s = 0; s < rows - r; s++) System.out.print(" ");   // padding
            for (int star = 0; star < 2 * r - 1; star++) System.out.print("*");
            System.out.println();
        }
    }

    static void numberTriangle(int rows) {
        for (int r = 1; r <= rows; r++) {
            for (int c = 1; c <= r; c++) System.out.print(c + " ");
            System.out.println();
        }
    }

    public static void main(String[] args) {
        System.out.println("Pyramid:");
        pyramid(5);
        System.out.println("\nNumber triangle:");
        numberTriangle(5);
    }
}
