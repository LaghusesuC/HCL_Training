import java.util.List;

public record Order(
        String id,
        String customer,
        String category,
        List<String> products,
        double amount,
        boolean completed
) {
}
