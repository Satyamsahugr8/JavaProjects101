import java.time.LocalDate;

/**
 * One month's pay for one employee. Nothing here is typed in by hand:
 * every figure is worked out from the basic salary by compute() below.
 */
public record Payslip(int id, int employeeId, String month, double basic, double hra, double da,
                      double pf, double tax, double netPay, LocalDate generatedOn,
                      String empCode, String empName, String departmentName) {

    private static final double HRA_RATE = 0.20;   // house rent allowance
    private static final double DA_RATE = 0.10;    // dearness allowance
    private static final double PF_RATE = 0.12;    // provident fund, a deduction

    public double gross() { return basic + hra + da; }

    public double deductions() { return pf + tax; }

    /** Builds a payslip from a basic salary, applying every allowance and deduction. */
    public static Payslip compute(int employeeId, String month, double basic) {
        double hra = round(basic * HRA_RATE);
        double da = round(basic * DA_RATE);
        double pf = round(basic * PF_RATE);
        double gross = basic + hra + da;
        double tax = round(monthlyTax(gross));
        double net = round(gross - pf - tax);
        return new Payslip(0, employeeId, month, round(basic), hra, da, pf, tax, net,
                LocalDate.now(), null, null, null);
    }

    /**
     * Income tax worked out on the yearly figure and then spread over twelve months,
     * which is how deduction at source actually behaves.
     */
    public static double monthlyTax(double monthlyGross) {
        double annual = monthlyGross * 12;
        double tax;
        if (annual <= 250000) tax = 0;
        else if (annual <= 500000) tax = (annual - 250000) * 0.05;
        else if (annual <= 1000000) tax = 12500 + (annual - 500000) * 0.20;
        else tax = 112500 + (annual - 1000000) * 0.30;
        return tax / 12;
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
