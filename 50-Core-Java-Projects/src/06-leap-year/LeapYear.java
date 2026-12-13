public class LeapYear {

    static boolean isLeap(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    public static void main(String[] args) {
        int[] years = {2000, 1900, 2024, 2023, 2100};
        for (int y : years) {
            System.out.println(y + " -> " + (isLeap(y) ? "leap year" : "not a leap year"));
        }
    }
}
