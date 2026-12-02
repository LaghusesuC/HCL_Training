import java.math.BigDecimal;

public interface TaxStrategy {
    BigDecimal calculateTds(BigDecimal monthlyGross);
}
