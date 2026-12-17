
package Daily_Task.Day_23;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StreamValidationLab {

        public record Order(String id, String category, String product, double amount, boolean completed) {
        }

        public static void main(String[] args) {
                // Known test dataset (5 orders)
                List<Order> orders = List.of(
                                new Order("O1", "Electronics", "Mouse", 50.0, true),
                                new Order("O2", "Electronics", "Keyboard", 100.0, true),
                                new Order("O3", "Electronics", "Mouse", 50.0, false), // not completed
                                new Order("O4", "Books", "Java 17", 40.0, true),
                                new Order("O5", "Books", "SQL", 60.0, true));

                // 1. Revenue by category (Fixed: replaced side-effect forEach(map.merge) with
                // groupingBy + summingDouble)
                Map<String, Double> revenueByCategory = orders.stream()
                                .collect(Collectors.groupingBy(Order::category,
                                                Collectors.summingDouble(Order::amount)));

                // 2. Unique sorted product names (Fixed: added distinct() + sorted() instead of
                // plain toList())
                List<String> uniqueProducts = orders.stream()
                                .map(Order::product)
                                .distinct()
                                .sorted()
                                .toList();

                // 3. Total completed revenue (Fixed: added filter(Order::completed) before
                // summing)
                double completedRevenue = orders.stream()
                                .filter(Order::completed)
                                .mapToDouble(Order::amount)
                                .sum();

                System.out.println("=== Day 23: Validated Stream Pipelines ===");
                System.out.println("1. Revenue by Category (expected Electronics=200.0, Books=100.0): "
                                + revenueByCategory);
                System.out.println("2. Unique Sorted Products (expected [Java 17, Keyboard, Mouse, SQL]): "
                                + uniqueProducts);
                System.out.println("3. Completed Revenue (expected 250.0): " + completedRevenue);
        }
}
