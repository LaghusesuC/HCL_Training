import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;

// Note: Do NOT use Optional for fields or constructor parameters; store nullable internally and expose Optional via getter.
public record Subscription(
        String id,
        String userName,
        String plan,
        LocalDate startDate,
        Period billingPeriod,
        int graceDays,
        String couponCode
) {
    public LocalDate expiryDate() {
        return startDate.plus(billingPeriod);
    }

    public LocalDate graceEndDate() {
        return expiryDate().plusDays(graceDays);
    }

    public Optional<String> findCouponCode() {
        return Optional.ofNullable(couponCode);
    }
}
