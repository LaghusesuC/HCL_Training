import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class SalesAnalytics {

    public static void main(String[] args) {
        List<Order> orders = generateOrders(1000);

        // 1. Revenue by category (groupingBy + summingDouble)
        Map<String, Double> revenueByCategory = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::category,
                        Collectors.summingDouble(Order::amount)
                ));

        // 2. Top 3 customers by total spend (groupingBy + sorted + limit + toMap)
        Map<String, Double> top3Customers = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::customer,
                        Collectors.summingDouble(Order::amount)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        // 3. Orders partitioned by completion status (partitioningBy + counting)
        Map<Boolean, Long> byStatus = orders.stream()
                .collect(Collectors.partitioningBy(Order::completed, Collectors.counting()));

        // 4. Average basket size & summary stats (summarizingDouble)
        DoubleSummaryStatistics basketStats = orders.stream()
                .collect(Collectors.summarizingDouble(Order::amount));

        // Extra terminal ops: reduce & anyMatch
        double totalCompletedRevenue = orders.stream()
                .filter(Order::completed)
                .map(Order::amount)
                .reduce(0.0, Double::sum);
        boolean hasHighValueOrder = orders.stream().anyMatch(o -> o.amount() > 900.0);

        // 5. Comma-joined unique product list (flatMap + distinct + sorted + joining)
        String uniqueProducts = orders.stream()
                .flatMap(o -> o.products().stream())
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        System.out.println("=== Sales Analytics (1,000 Orders) ===");
        System.out.println("\n1. Revenue by Category:");
        revenueByCategory.forEach((cat, rev) -> System.out.printf("   %-12s : $%.2f%n", cat, rev));

        System.out.println("\n2. Top 3 Customers:");
        top3Customers.forEach((cust, total) -> System.out.printf("   %-12s : $%.2f%n", cust, total));

        System.out.println("\n3. Orders Partitioned by Status:");
        System.out.printf("   Completed : %d | Pending : %d%n", byStatus.get(true), byStatus.get(false));

        System.out.println("\n4. Basket Summary:");
        System.out.printf("   Orders: %d | Avg Basket: $%.2f | Min: $%.2f | Max: $%.2f%n",
                basketStats.getCount(), basketStats.getAverage(),
                basketStats.getMin(), basketStats.getMax());
        System.out.printf("   Completed Revenue (reduce): $%.2f | Any > $900: %s%n",
                totalCompletedRevenue, hasHighValueOrder);

        System.out.println("\n5. Distinct Products (flatMap + joining):");
        System.out.println("   " + uniqueProducts);

        // 6. Laziness demo: peek only runs when a terminal operation triggers the pipeline
        System.out.println("\n6. Laziness Check:");
        var lazyStream = orders.stream()
                .filter(Order::completed)
                .peek(o -> System.out.println("   Evaluated lazily: " + o.id()));
        System.out.println("   Stream created (nothing printed yet). Triggering findFirst()...");
        lazyStream.findFirst();

        // 7. Sequential vs Parallel timing for CPU-heavy map
        benchmarkSequentialVsParallel(orders);
    }

    private static void benchmarkSequentialVsParallel(List<Order> orders) {
        // Quick warmup
        orders.stream().limit(100).mapToDouble(o -> heavyMath(o.amount())).sum();

        long t1 = System.nanoTime();
        double seqSum = orders.stream()
                .mapToDouble(o -> heavyMath(o.amount()))
                .sum();
        long seqMs = (System.nanoTime() - t1) / 1_000_000;

        long t2 = System.nanoTime();
        double parSum = orders.parallelStream()
                .mapToDouble(o -> heavyMath(o.amount()))
                .sum();
        long parMs = (System.nanoTime() - t2) / 1_000_000;

        System.out.println("\n7. CPU-Heavy Map Benchmark (1,000 orders):");
        System.out.printf("   Sequential : %d ms (checksum=%.2f)%n", seqMs, seqSum);
        System.out.printf("   Parallel   : %d ms (checksum=%.2f)%n", parMs, parSum);
    }

    private static double heavyMath(double amount) {
        double val = amount;
        for (int i = 0; i < 20_000; i++) {
            val = Math.sqrt(val + 1.0) * Math.sin(i + 1) + amount;
        }
        return val;
    }

    private static List<Order> generateOrders(int count) {
        Random rnd = new Random(42);
        String[] categories = {"Electronics", "Clothing", "Home", "Books"};
        String[] customers = {"Aarav", "Diya", "Rohan", "Meera", "Kabir", "Sneha", "Vikram", "Ananya"};
        Map<String, List<String>> catalog = Map.of(
                "Electronics", List.of("Mouse", "Keyboard", "Headphones", "Webcam"),
                "Clothing", List.of("Jacket", "T-Shirt", "Sneakers"),
                "Home", List.of("Lamp", "Coffee Maker", "Desk Mat"),
                "Books", List.of("Clean Code", "Effective Java", "Java Concurrency")
        );

        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> {
                    String cat = categories[rnd.nextInt(categories.length)];
                    List<String> pool = catalog.get(cat);
                    String p1 = pool.get(rnd.nextInt(pool.size()));
                    String p2 = pool.get(rnd.nextInt(pool.size()));
                    List<String> items = p1.equals(p2) ? List.of(p1) : List.of(p1, p2);
                    double amount = Math.round((25.0 + rnd.nextDouble() * 950.0) * 100.0) / 100.0;
                    boolean completed = rnd.nextDouble() < 0.8;
                    return new Order(
                            String.format("ORD-%04d", i),
                            customers[rnd.nextInt(customers.length)],
                            cat,
                            items,
                            amount,
                            completed
                    );
                })
                .toList();
    }
}
