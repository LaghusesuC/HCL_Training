import java.math.BigDecimal;
import java.util.Map;
import java.util.Scanner;

public class PayrollConsoleApp {

    public static void main(String[] args) {
        PayrollService service = new PayrollService(new ProgressiveTaxStrategy());

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> listEmployees(service);
                        case "2" -> addEmployee(scanner, service);
                        case "3" -> updateLop(scanner, service);
                        case "4" -> runPayroll(scanner, service);
                        case "5" -> lockPayroll(scanner, service);
                        case "6" -> departmentReport(scanner, service);
                        case "0" -> {
                            System.out.println("Exiting Payroll Console App.");
                            running = false;
                        }
                        default -> System.out.println("Invalid option. Choose 0-6.");
                    }
                } catch (InvalidInputException | ResourceNotFoundException | PayrollLockedException e) {
                    System.out.println("[Error] " + e.getMessage());
                } catch (NumberFormatException e) {
                    System.out.println("[Error] Invalid numeric input.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== PAYROLL MANAGEMENT CONSOLE (A1) ===");
        System.out.println("1. View Employees & Salary Structures (Flow 1)");
        System.out.println("2. Add Employee & Assign Salary Structure (Flow 1)");
        System.out.println("3. Record Employee LOP Days (Flow 1)");
        System.out.println("4. Run / Recalculate Monthly Payroll (Flow 2)");
        System.out.println("5. Lock Monthly Payroll Run (Flow 2)");
        System.out.println("6. View Department Cost Report (Flow 2)");
        System.out.println("0. Exit");
        System.out.print("Select option: ");
    }

    private static void listEmployees(PayrollService service) {
        System.out.println("\n--- Active Employees ---");
        service.getAllEmployees().forEach(System.out::println);
    }

    private static void addEmployee(Scanner sc, PayrollService service) {
        System.out.print("Employee ID (e.g. EMP04): ");
        String id = sc.nextLine();
        System.out.print("Full Name: ");
        String name = sc.nextLine();
        System.out.print("Department: ");
        String dept = sc.nextLine();
        System.out.print("Basic Salary: ");
        BigDecimal basic = new BigDecimal(sc.nextLine().trim());
        System.out.print("HRA % (e.g. 40): ");
        BigDecimal hra = new BigDecimal(sc.nextLine().trim());
        System.out.print("Allowance: ");
        BigDecimal allowance = new BigDecimal(sc.nextLine().trim());

        Employee emp = new Employee(id, name, dept, basic, hra, allowance);
        service.addEmployee(emp);
        System.out.println("Added employee: " + emp.getId());
    }

    private static void updateLop(Scanner sc, PayrollService service) {
        System.out.print("Employee ID: ");
        String id = sc.nextLine();
        System.out.print("LOP Days (0-30): ");
        int lop = Integer.parseInt(sc.nextLine().trim());

        service.updateAttendance(id, lop);
        System.out.println("Updated LOP days for " + id.trim().toUpperCase() + " to " + lop);
    }

    private static void runPayroll(Scanner sc, PayrollService service) {
        System.out.print("Payroll Month (YYYY-MM): ");
        String month = sc.nextLine();
        PayrollRun run = service.executePayroll(month);

        System.out.println("\n--- Payroll Run: " + run.getMonth() + " [" + run.getStatus() + "] ---");
        run.getEntries().forEach(System.out::println);
        System.out.printf("Totals -> Gross: %s | Net: %s%n", run.getTotalGross(), run.getTotalNet());
    }

    private static void lockPayroll(Scanner sc, PayrollService service) {
        System.out.print("Payroll Month to Lock (YYYY-MM): ");
        String month = sc.nextLine();
        PayrollRun run = service.lockPayroll(month);
        System.out.println("Payroll run " + run.getMonth() + " is now " + run.getStatus() + ".");
    }

    private static void departmentReport(Scanner sc, PayrollService service) {
        System.out.print("Payroll Month (YYYY-MM): ");
        String month = sc.nextLine();
        Map<String, BigDecimal> report = service.getDepartmentCostReport(month);
        System.out.println("\n--- Department Net Cost Report (" + month.trim() + ") ---");
        report.forEach((dept, total) -> System.out.printf("%-15s : %s%n", dept, total));
    }
}
