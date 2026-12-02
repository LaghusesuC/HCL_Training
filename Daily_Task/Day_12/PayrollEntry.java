import java.math.BigDecimal;

public class PayrollEntry {

    private final String employeeId;
    private final String employeeName;
    private final String department;
    private final int lopDays;
    private final BigDecimal grossSalary;
    private final BigDecimal lopDeduction;
    private final BigDecimal pf;
    private final BigDecimal pt;
    private final BigDecimal tds;
    private final BigDecimal totalDeductions;
    private final BigDecimal netSalary;

    public PayrollEntry(String employeeId, String employeeName, String department, int lopDays,
                        BigDecimal grossSalary, BigDecimal lopDeduction,
                        BigDecimal pf, BigDecimal pt, BigDecimal tds,
                        BigDecimal totalDeductions, BigDecimal netSalary) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.lopDays = lopDays;
        this.grossSalary = grossSalary;
        this.lopDeduction = lopDeduction;
        this.pf = pf;
        this.pt = pt;
        this.tds = tds;
        this.totalDeductions = totalDeductions;
        this.netSalary = netSalary;
    }

    public String getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public String getDepartment() { return department; }
    public int getLopDays() { return lopDays; }
    public BigDecimal getGrossSalary() { return grossSalary; }
    public BigDecimal getLopDeduction() { return lopDeduction; }
    public BigDecimal getPf() { return pf; }
    public BigDecimal getPt() { return pt; }
    public BigDecimal getTds() { return tds; }
    public BigDecimal getTotalDeductions() { return totalDeductions; }
    public BigDecimal getNetSalary() { return netSalary; }

    @Override
    public String toString() {
        return String.format("%-6s | %-14s | %-11s | Gross: %9s | Ded+LOP: %9s | Net: %9s",
                employeeId, employeeName, department,
                grossSalary, totalDeductions.add(lopDeduction), netSalary);
    }
}
