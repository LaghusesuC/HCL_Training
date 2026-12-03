import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class SubscriptionCalculator {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    private static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a z");

    public static void main(String[] args) {
        SubscriptionService service = new SubscriptionService();
        LocalDate today = LocalDate.now();

        System.out.println("=== 1. Subscription Expiry, Days Remaining & Grace Period ===");
        for (String id : new String[]{"SUB-101", "SUB-102", "SUB-103"}) {
            Subscription sub = service.getByIdOrThrow(id);
            LocalDate expiry = sub.expiryDate();
            LocalDate graceEnd = sub.graceEndDate();
            long daysRemaining = ChronoUnit.DAYS.between(today, expiry);
            String status = daysRemaining >= 0
                    ? daysRemaining + " day(s) remaining"
                    : (!today.isAfter(graceEnd) ? "IN GRACE PERIOD (until " + graceEnd + ")" : "EXPIRED");

            // Optional.flatMap + map + orElse
            String coupon = service.findById(id)
                    .flatMap(Subscription::findCouponCode)
                    .map(String::toUpperCase)
                    .orElse("NONE");

            System.out.printf("%s | %-17s | Start: %s | Expiry: %s | Grace End: %s | %s | Coupon: %s%n",
                    sub.id(), sub.plan(), sub.startDate(), expiry, graceEnd, status, coupon);
        }

        // 2. Period vs Duration + IST <-> UTC conversion
        System.out.println("\n=== 2. IST <-> UTC Conversion & Duration/Period ===");
        Subscription active = service.getByIdOrThrow("SUB-101");
        LocalDateTime renewalLocal = LocalDateTime.of(active.expiryDate(), LocalTime.of(23, 59));
        ZonedDateTime renewalIst = ZonedDateTime.of(renewalLocal, IST_ZONE);
        ZonedDateTime renewalUtc = renewalIst.withZoneSameInstant(UTC_ZONE);

        ZonedDateTime nowIst = ZonedDateTime.now(IST_ZONE);
        Duration timeLeft = Duration.between(nowIst, renewalIst);
        Period termLength = active.billingPeriod();

        System.out.println("Billing Term (Period) : " + termLength);
        System.out.println("Renewal Time (IST)    : " + renewalIst.format(DISPLAY_FMT));
        System.out.println("Renewal Time (UTC)    : " + renewalUtc.format(DISPLAY_FMT));
        System.out.println("Hours Left (Duration) : " + timeLeft.toHours() + " hours");

        // 3. Optional.of, Optional.empty, orElseGet, and orElseThrow
        System.out.println("\n=== 3. Optional Patterns & Custom Exception ===");
        Optional<String> nonNullPlan = Optional.of(active.plan());
        System.out.println("Optional.of plan      : " + nonNullPlan.orElse("Unknown"));

        String fallbackUser = service.findById("SUB-999")
                .map(Subscription::userName)
                .orElseGet(() -> "Guest User (lazy fallback)");
        System.out.println("orElseGet missing ID  : " + fallbackUser);

        try {
            service.getByIdOrThrow("SUB-999");
        } catch (SubscriptionNotFoundException e) {
            System.out.println("orElseThrow caught    : " + e.getMessage());
        }
    }
}
