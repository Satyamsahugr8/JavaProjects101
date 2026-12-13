class InvalidAgeException extends Exception {
    InvalidAgeException(String message) { super(message); }
}

public class ExceptionDemo {

    static void register(String name, int age) throws InvalidAgeException {
        if (age < 18) throw new InvalidAgeException(name + " is under 18 (" + age + ")");
        System.out.println(name + " registered, age " + age);
    }

    public static void main(String[] args) {
        String[] names = {"Aditi", "Karan"};
        int[] ages = {25, 16};

        for (int i = 0; i < names.length; i++) {
            try {
                register(names[i], ages[i]);
            } catch (InvalidAgeException e) {
                System.out.println("Rejected: " + e.getMessage());
            } finally {
                System.out.println("  (processed " + names[i] + ")");   // always runs
            }
        }
    }
}
