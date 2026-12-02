import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Employee {

    private final String id;
    private final String name;
    private final String department;
    private BigDecimal basicSalary;
    private BigDecimal hraPercent;
    private BigDecimal allowance;
    private int lopDays;

    public Employee(String id, String name, String department,
                    BigDecimal basicSalary, BigDecimal hraPercent, BigDecimal allowance) {
        if (id == null || id.isBlank()) throw new InvalidInputException("Employee ID is required.");
        if (name == null || name.isBlank()) throw new InvalidInputException("Employee name is required.");
        if (department == null || department.isBlank()) throw new InvalidInputException("Department is required.");

        this.id = id.trim().toUpperCase();
        this.name = name.trim();
        this.department = department.trim();
        updateSalaryStructure(basicSalary, hraPercent, allowance);
        this.lopDays = 0;
    }

    public void updateSalaryStructure(BigDecimal basicSalary, BigDecimal hraPercent, BigDecimal allowance) {
        if (basicSalary == null || basicSalary.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("Basic salary must be greater than 0.");
        }
        if (hraPercent == null || hraPercent.compareTo(BigDecimal.ZERO) < 0
                || hraPercent.compareTo(new BigDecimal("100")) > 0) {
            throw new InvalidInputException("HRA % must be between 0 and 100.");
        }
        if (allowance == null || allowance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInputException("Allowance cannot be negative.");
        }
        this.basicSalary = basicSalary.setScale(2, RoundingMode.HALF_UP);
        this.hraPercent = hraPercent.setScale(2, RoundingMode.HALF_UP);
        this.allowance = allowance.setScale(2, RoundingMode.HALF_UP);
    }

    public void setLopDays(int lopDays) {
        if (lopDays < 0 || lopDays > 30) {
            throw new InvalidInputException("LOP days must be between 0 and 30.");
        }
        this.lopDays = lopDays;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public BigDecimal getBasicSalary() { return basicSalary; }
    public BigDecimal getHraPercent() { return hraPercent; }
    public BigDecimal getAllowance() { return allowance; }
    public int getLopDays() { return lopDays; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-16s | %-12s | Basic: %9s | HRA: %5s%% | Allow: %8s | LOP: %2d",
                id, name, department, basicSalary, hraPercent, allowance, lopDays);
    }
}
