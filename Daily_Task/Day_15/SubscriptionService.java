import java.time.LocalDate;
import java.time.Period;
import java.util.Map;
import java.util.Optional;

public class SubscriptionService {

    private final Map<String, Subscription> store;

    public SubscriptionService() {
        LocalDate today = LocalDate.now();
        this.store = Map.of(
                "SUB-101", new Subscription("SUB-101", "Aarav", "Pro Monthly",
                        today.minusDays(20), Period.ofMonths(1), 7, "save20"),
                "SUB-102", new Subscription("SUB-102", "Meera", "Annual Enterprise",
                        today.minusMonths(11), Period.ofYears(1), 15, null),
                "SUB-103", new Subscription("SUB-103", "Rohan", "Basic Monthly",
                        today.minusDays(33), Period.ofMonths(1), 5, "welcome10")
        );
    }

    // Refactored from null-returning lookup -> Optional return type
    public Optional<Subscription> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(id.trim().toUpperCase()));
    }

    // Uses orElseThrow with a custom exception when missing
    public Subscription getByIdOrThrow(String id) {
        return findById(id)
                .orElseThrow(() -> new SubscriptionNotFoundException("Subscription not found: " + id));
    }
}
