public class OverloadDemo {

    static int add(int a, int b) { return a + b; }
    static int add(int a, int b, int c) { return a + b + c; }
    static double add(double a, double b) { return a + b; }

    static int add(int... nums) {           // varargs: any number of ints
        int sum = 0;
        for (int n : nums) sum += n;
        return sum;
    }

    public static void main(String[] args) {
        System.out.println(add(3, 4));           // two ints
        System.out.println(add(1, 2, 3));        // three ints
        System.out.println(add(2.5, 4.5));       // two doubles
        System.out.println(add(1, 2, 3, 4, 5));  // varargs
    }
}
