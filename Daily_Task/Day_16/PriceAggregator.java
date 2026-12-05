package Daily_Task.Day_16;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PriceAggregator {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Day 16: Price Aggregator (Concurrency Essentials) ===\n");

        // 1. Sequential
        long t1 = System.currentTimeMillis();
        double seqTotal = fetchPrice("Supplier-A", 1000, 120.0, false)
                + fetchPrice("Supplier-B", 1500, 135.0, false)
                + fetchPrice("Supplier-C", 2000, 110.0, false);
        long seqMs = System.currentTimeMillis() - t1;
        System.out.printf("1. Sequential Total        : $%.2f | Time: %d ms%n", seqTotal, seqMs);

        // 2. ExecutorService + Callable + Future.get()
        long t2 = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<Callable<Double>> tasks = List.of(
                    () -> fetchPrice("Supplier-A", 1000, 120.0, false),
                    () -> fetchPrice("Supplier-B", 1500, 135.0, false),
                    () -> fetchPrice("Supplier-C", 2000, 110.0, false));
            List<Future<Double>> futures = executor.invokeAll(tasks);
            double execTotal = 0;
            for (Future<Double> f : futures) {
                execTotal += f.get(); // blocks until each Future completes
            }
            long execMs = System.currentTimeMillis() - t2;
            System.out.printf("2. ExecutorService Total   : $%.2f | Time: %d ms%n", execTotal, execMs);
        } finally {
            executor.shutdown();
        }

        // 3. CompletableFuture.allOf + thenApply + thenCombine + exceptionally
        long t3 = System.currentTimeMillis();
        CompletableFuture<Double> f1 = CompletableFuture
                .supplyAsync(() -> fetchPrice("Supplier-A", 1000, 120.0, false))
                .thenApply(p -> p * 0.90); // 10% discount

        CompletableFuture<Double> f2 = CompletableFuture
                .supplyAsync(() -> fetchPrice("Supplier-B", 1500, 135.0, false));

        CompletableFuture<Double> f3 = CompletableFuture
                .supplyAsync(() -> fetchPrice("Supplier-C", 2000, 110.0, true)) // fails!
                .exceptionally(ex -> {
                    System.out.println("   [Fallback] Supplier-C failed: " + ex.getCause().getMessage());
                    return 0.0;
                });

        // thenCombine example: combine f1 and f2
        CompletableFuture<Double> combinedAB = f1.thenCombine(f2, Double::sum);

        CompletableFuture.allOf(combinedAB, f3).join();
        double cfTotal = combinedAB.get() + f3.get();
        long cfMs = System.currentTimeMillis() - t3;
        System.out.printf("3. CompletableFuture Total : $%.2f | Time: %d ms%n", cfTotal, cfMs);
    }

    private static double fetchPrice(String supplier, long delayMs, double price, boolean shouldFail) {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        if (shouldFail) {
            throw new RuntimeException(supplier + " timeout!");
        }
        return price;
    }
}
