import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class PayrollService {

    private static final BigDecimal WORKING_DAYS = new BigDecimal("30");
    private static final BigDecimal PF_RATE = new BigDecimal("0.12");
    private static final BigDecimal PROFESSIONAL_TAX = new BigDecimal("200.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final Map<String, Employee> employees = new LinkedHashMap<>();
    private final Map<String, PayrollRun> payrollRuns = new LinkedHashMap<>();
    private final TaxStrategy taxStrategy;

    public PayrollService(TaxStrategy taxStrategy) {
        this.taxStrategy = Objects.requireNonNull(taxStrategy, "TaxStrategy is required");
        seedSampleData();
    }

    private void seedSampleData() {
        addEmployee(new Employee("EMP01", "Aarav Sharma", "Engineering",
                new BigDecimal("45000"), new BigDecimal("40"), new BigDecimal("5000")));
        addEmployee(new Employee("EMP02", "Meera Nair", "Engineering",
                new BigDecimal("60000"), new BigDecimal("40"), new BigDecimal("8000")));
        addEmployee(new Employee("EMP03", "Rohan Verma", "HR",
                new BigDecimal("30000"), new BigDecimal("35"), new BigDecimal("3000")));
    }

    // Flow 1: Employee & Salary Structure Management
    public void addEmployee(Employee employee) {
        Objects.requireNonNull(employee, "Employee must not be null.");
        if (employees.containsKey(employee.getId())) {
            throw new InvalidInputException("Employee ID already exists: " + employee.getId());
        }
        employees.put(employee.getId(), employee);
    }

    public void updateAttendance(String employeeId, int lopDays) {
        Employee emp = findEmployee(employeeId);
        emp.setLopDays(lopDays);
    }

    public Employee findEmployee(String employeeId) {
        if (employeeId == null || employeeId.isBlank()) {
            throw new InvalidInputException("Employee ID is required.");
        }
        Employee emp = employees.get(employeeId.trim().toUpperCase());
        if (emp == null) {
            throw new ResourceNotFoundException("Employee not found: " + employeeId);
        }
        return emp;
    }

    public List<Employee> getAllEmployees() {
        return List.copyOf(employees.values());
    }

    // Flow 2: Monthly Payroll Run, Locking & Department Report
    public PayrollRun executePayroll(String month) {
        String validMonth = validateMonth(month);
        if (employees.isEmpty()) {
            throw new InvalidInputException("No employees registered to process payroll.");
        }

        PayrollRun existing = payrollRuns.get(validMonth);
        if (existing != null && existing.getStatus() == PayrollRun.Status.LOCKED) {
            throw new PayrollLockedException("Payroll for " + validMonth + " is LOCKED and cannot be recalculated.");
        }

        List<PayrollEntry> entries = new ArrayList<>();
        for (Employee emp : employees.values()) {
            entries.add(calculateEntry(emp));
        }

        if (existing != null) {
            existing.recalculate(entries);
            return existing;
        }
        PayrollRun run = new PayrollRun(validMonth, entries);
        payrollRuns.put(validMonth, run);
        return run;
    }

    public PayrollRun lockPayroll(String month) {
        PayrollRun run = getPayrollRun(month);
        run.lock();
        return run;
    }

    public PayrollRun getPayrollRun(String month) {
        String validMonth = validateMonth(month);
        PayrollRun run = payrollRuns.get(validMonth);
        if (run == null) {
            throw new ResourceNotFoundException("No payroll run found for month: " + validMonth);
        }
        return run;
    }

    public Map<String, BigDecimal> getDepartmentCostReport(String month) {
        PayrollRun run = getPayrollRun(month);
        return run.getEntries().stream()
                .collect(Collectors.groupingBy(
                        PayrollEntry::getDepartment,
                        LinkedHashMap::new,
                        Collectors.mapping(PayrollEntry::getNetSalary,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ));
    }

    private PayrollEntry calculateEntry(Employee emp) {
        BigDecimal basic = emp.getBasicSalary();
        BigDecimal hra = basic.multiply(emp.getHraPercent()).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal gross = basic.add(hra).add(emp.getAllowance()).setScale(2, RoundingMode.HALF_UP);

        BigDecimal perDay = basic.divide(WORKING_DAYS, 2, RoundingMode.HALF_UP);
        BigDecimal lopDeduction = perDay.multiply(BigDecimal.valueOf(emp.getLopDays()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal pf = basic.multiply(PF_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal pt = PROFESSIONAL_TAX;
        BigDecimal tds = taxStrategy.calculateTds(gross);

        BigDecimal totalDeductions = pf.add(pt).add(tds).setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = gross.subtract(totalDeductions).subtract(lopDeduction)
                .setScale(2, RoundingMode.HALF_UP);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            net = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return new PayrollEntry(
                emp.getId(), emp.getName(), emp.getDepartment(), emp.getLopDays(),
                gross, lopDeduction, pf, pt, tds, totalDeductions, net
        );
    }

    private String validateMonth(String month) {
        if (month == null || !month.trim().matches("\\d{4}-\\d{2}")) {
            throw new InvalidInputException("Month must be in YYYY-MM format (e.g., 2026-12).");
        }
        return month.trim();
    }
}
