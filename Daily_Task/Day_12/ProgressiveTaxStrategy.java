import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProgressiveTaxStrategy implements TaxStrategy {

    private static final BigDecimal SLAB_1 = new BigDecimal("25000.00");
    private static final BigDecimal SLAB_2 = new BigDecimal("50000.00");
    private static final BigDecimal SLAB_3 = new BigDecimal("100000.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    public BigDecimal calculateTds(BigDecimal gross) {
        if (gross == null || gross.compareTo(SLAB_1) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (gross.compareTo(SLAB_2) <= 0) {
            return pct(gross.subtract(SLAB_1), "5");
        }
        if (gross.compareTo(SLAB_3) <= 0) {
            BigDecimal s2 = pct(SLAB_2.subtract(SLAB_1), "5");
            BigDecimal s3 = pct(gross.subtract(SLAB_2), "10");
            return s2.add(s3);
        }
        BigDecimal s2 = pct(SLAB_2.subtract(SLAB_1), "5");
        BigDecimal s3 = pct(SLAB_3.subtract(SLAB_2), "10");
        BigDecimal s4 = pct(gross.subtract(SLAB_3), "15");
        return s2.add(s3).add(s4);
    }

    private BigDecimal pct(BigDecimal amount, String rate) {
        return amount.multiply(new BigDecimal(rate))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
