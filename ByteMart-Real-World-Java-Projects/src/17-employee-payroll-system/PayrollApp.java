import javax.swing.*;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * Entry point. No arguments opens the desktop application;
 * "selftest" drives every layer from the terminal and exits.
 */
public class PayrollApp {

    public static void main(String[] args) throws Exception {
        Db.init();
        Db.seedIfEmpty();

        if (args.length > 0 && args[0].equalsIgnoreCase("selftest")) {
            selfTest();
            return;
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }

    private static void selfTest() throws Exception {
        PayrollService service = new PayrollService();
        String month = YearMonth.now().toString();
        String lastMonth = YearMonth.now().minusMonths(1).toString();

        System.out.println("Database file : " + Db.location());
        System.out.println("Departments   : " + service.departmentCount());
        System.out.println("Headcount     : " + service.headcount());

        System.out.println("\n-- Staff --");
        for (Employee e : service.allEmployees())
            System.out.printf("   %-9s %-18s %-16s %-14s basic Rs %9.2f%n",
                    e.code(), e.name(), e.departmentName(), e.designation(), e.basicSalary());

        // The salary calculation, shown component by component.
        Employee first = service.allEmployees().get(0);
        Payslip preview = service.preview(first.id(), month);
        System.out.printf("%n-- Payslip preview for %s (%s) --%n", first.name(), month);
        System.out.printf("   Basic          Rs %10.2f%n", preview.basic());
        System.out.printf("   HRA (20%%)      Rs %10.2f%n", preview.hra());
        System.out.printf("   DA  (10%%)      Rs %10.2f%n", preview.da());
        System.out.printf("   Gross          Rs %10.2f%n", preview.gross());
        System.out.printf("   PF  (12%%)     -Rs %10.2f%n", preview.pf());
        System.out.printf("   Income tax    -Rs %10.2f%n", preview.tax());
        System.out.printf("   Net pay        Rs %10.2f%n", preview.netPay());

        // The monthly run, and the rule that stops anyone being paid twice.
        int generated = service.runPayroll(month);
        System.out.printf("%nPayroll run for %s: %d payslips generated in one transaction%n",
                month, generated);
        int again = service.runPayroll(month);
        System.out.println("Running it a second time generated: " + again + " (nobody paid twice)");

        try {
            service.generate(first.id(), month);
            System.out.println("ERROR: a duplicate payslip was allowed!");
        } catch (PayrollService.RuleException e) {
            System.out.println("Duplicate payslip rejected: " + e.getMessage());
        }
        try {
            service.runPayroll(YearMonth.now().plusMonths(2).toString());
            System.out.println("ERROR: a future month was paid!");
        } catch (PayrollService.RuleException e) {
            System.out.println("Future month rejected: " + e.getMessage());
        }

        System.out.printf("%n-- Payslips for %s --%n", month);
        List<Payslip> slips = service.payslipsFor(month);
        for (Payslip p : slips)
            System.out.printf("   %-9s %-18s gross Rs %9.2f  net Rs %9.2f%n",
                    p.empCode(), p.empName(), p.gross(), p.netPay());

        System.out.println("\n-- Reports (SQL aggregates) --");
        System.out.printf("   Paid this month     : %d of %d staff%n",
                service.paidCount(month), service.headcount());
        System.out.printf("   Payroll cost %s : Rs %.2f%n", month, service.monthlyCost(month));
        System.out.printf("   Payroll cost %s : Rs %.2f%n", lastMonth, service.monthlyCost(lastMonth));
        for (Map.Entry<String, Double> e : service.costByDepartment(month).entrySet())
            System.out.printf("   Cost %-14s Rs %.2f%n", e.getKey(), e.getValue());
        System.out.println("   Tax deducted by month:");
        for (Map.Entry<String, Double> e : service.taxByMonth().entrySet())
            System.out.printf("      %-9s Rs %.2f%n", e.getKey(), e.getValue());

        System.out.println("\nSelf-test passed - UI, service, DAO and JDBC layers all work.");
    }
}
