# 📝 Day 16 Notes: Concurrency Essentials (`PriceAggregator.java`)

A simple, easily revisable guide covering **Threads vs Executors**, **`Callable` vs `Runnable`**, **`Future.get()`**, and **`CompletableFuture`** via a **Price Aggregator** demo.

---

## 📁 Files
- [PriceAggregator.java](PriceAggregator.java) — Sequential vs `ExecutorService` (`Callable` + `Future`) vs `CompletableFuture.allOf` + `exceptionally`

---

## ⚡ Quick Cheat Sheet

| Concept | Key Point |
| :--- | :--- |
| **Threads vs Executors** | `new Thread(...)` creates raw OS threads; `ExecutorService` reuses a managed thread pool (`Executors.newFixedThreadPool(3)`). Always `shutdown()`. |
| **`Runnable` vs `Callable<T>`** | `Runnable.run()` returns `void` and cannot throw checked exceptions; `Callable.call()` returns `T` and can throw checked exceptions. |
| **`Future.get()`** | **Blocks** the calling thread until the async task finishes. |
| **`CompletableFuture.supplyAsync`** | Runs a `Supplier<T>` asynchronously (defaults to `ForkJoinPool.commonPool()`). |
| **`thenApply`** | Transforms a result (`T -> R`) without blocking. |
| **`thenCombine`** | Combines two independent `CompletableFuture` results once both complete. |
| **`allOf`** | Waits for multiple `CompletableFuture`s to finish (`CompletableFuture.allOf(...).join()`). |
| **`exceptionally`** | Recovers from an async failure by returning a fallback value. |

### When Async Helps vs Doesn't
- **Helps:** I/O-bound work (HTTP calls, DB queries, file reads) where threads spend most of their time waiting.
- **Doesn't help:** Trivial in-memory work (thread scheduling overhead > work) or CPU-bound work when all cores are already saturated.

---

## ▶️ How to Compile & Run

```bash
javac PriceAggregator.java
java PriceAggregator
```

### Verified Output & Timing Comparison
```text
=== Day 16: Price Aggregator (Concurrency Essentials) ===

1. Sequential Total        : $365.00 | Time: 4524 ms
2. ExecutorService Total   : $365.00 | Time: 2013 ms
   [Fallback] Supplier-C failed: Supplier-C timeout!
3. CompletableFuture Total : $243.00 | Time: 2013 ms
```
- **Sequential (`4524 ms`):** `1000 + 1500 + 2000 ms` summed one after another.
- **Concurrent (`2013 ms`):** Runs all 3 suppliers in parallel, finishing in ~the slowest supplier's time (`2000 ms`), **~2.25x faster**.
