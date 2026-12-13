public class Armstrong {

    static boolean isArmstrong(int n) {
        int digits = String.valueOf(n).length();
        int sum = 0, temp = n;
        while (temp != 0) {
            int d = temp % 10;
            sum += (int) Math.pow(d, digits);
            temp /= 10;
        }
        return sum == n;
    }

    public static void main(String[] args) {
        System.out.println("Is 153 an Armstrong number? " + isArmstrong(153));
        System.out.print("Armstrong numbers under 1000: ");
        for (int i = 1; i < 1000; i++) {
            if (isArmstrong(i)) System.out.print(i + " ");
        }
        System.out.println();
    }
}
