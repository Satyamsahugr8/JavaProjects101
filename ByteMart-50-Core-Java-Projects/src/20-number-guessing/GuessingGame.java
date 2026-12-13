import java.util.Random;
import java.util.Scanner;

public class GuessingGame {
    public static void main(String[] args) {
        int secret = new Random().nextInt(100) + 1;   // 1..100
        Scanner sc = new Scanner(System.in);
        int attempts = 0;

        System.out.println("I'm thinking of a number between 1 and 100.");
        while (true) {
            System.out.print("Your guess: ");
            if (!sc.hasNextInt()) break;      // no more input — stop cleanly
            int guess = sc.nextInt();
            attempts++;

            if (guess < secret) System.out.println("Higher!");
            else if (guess > secret) System.out.println("Lower!");
            else {
                System.out.println("Correct in " + attempts + " attempts! (it was " + secret + ")");
                break;
            }
        }
        sc.close();
    }
}
