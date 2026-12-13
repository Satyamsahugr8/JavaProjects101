public class FizzBuzz {
    public static void main(String[] args) {
        for (int i = 1; i <= 100; i++) {
            String out = "";
            if (i % 3 == 0) out += "Fizz";
            if (i % 5 == 0) out += "Buzz";
            // If neither rule matched, the number itself is the output.
            System.out.println(out.isEmpty() ? Integer.toString(i) : out);
        }
    }
}
