import java.math.BigDecimal;
import java.util.List;

public class PayrollRun {

    public enum Status {
        DRAFT, LOCKED
    }

    private final String month;
    private Status status;
    private List<PayrollEntry> entries;

    public PayrollRun(String month, List<PayrollEntry> entries) {
        this.month = month;
        this.status = Status.DRAFT;
        this.entries = List.copyOf(entries);
    }

    public void recalculate(List<PayrollEntry> newEntries) {
        if (status == Status.LOCKED) {
            throw new PayrollLockedException("Payroll for " + month + " is LOCKED and cannot be modified.");
        }
        this.entries = List.copyOf(newEntries);
    }

    public void lock() {
        if (status == Status.LOCKED) {
            throw new PayrollLockedException("Payroll for " + month + " is already LOCKED.");
        }
        this.status = Status.LOCKED;
    }

    public String getMonth() { return month; }
    public Status getStatus() { return status; }
    public List<PayrollEntry> getEntries() { return entries; }

    public BigDecimal getTotalGross() {
        return entries.stream().map(PayrollEntry::getGrossSalary).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalNet() {
        return entries.stream().map(PayrollEntry::getNetSalary).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
