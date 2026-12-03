# 📝 Day 15 Notes: `Optional` & `java.time` API

A simple, easily revisable guide covering **`Optional` patterns**, **when NOT to use `Optional`**, and the **`java.time` API** via a **Subscription Calculator**.

---

## 📁 Files
- [SubscriptionNotFoundException.java](SubscriptionNotFoundException.java) — Custom exception thrown via `Optional.orElseThrow`
- [Subscription.java](Subscription.java) — `record Subscription(...)` with `expiryDate()`, `graceEndDate()`, and `findCouponCode()`
- [SubscriptionService.java](SubscriptionService.java) — Refactored null-free lookup returning `Optional<Subscription>`
- [SubscriptionCalculator.java](SubscriptionCalculator.java) — Computes expiry, days remaining, grace periods, IST/UTC conversion, and `Optional` chains

---

## ⚡ Quick Cheat Sheet

### 1. `Optional` Patterns
| Method | Purpose | Note |
| :--- | :--- | :--- |
| `Optional.of(val)` | Wrap a **non-null** value | Throws `NullPointerException` immediately if `val == null`. |
| `Optional.ofNullable(val)` | Wrap a **possibly-null** value | Returns `Optional.empty()` if `val == null`. |
| `Optional.empty()` | Represent no value | Safe replacement for returning `null`. |
| `.map(fn)` / `.flatMap(fn)` | Transform inner value if present | Use `flatMap` when `fn` itself returns an `Optional`. |
| `.orElse(val)` vs `.orElseGet(supplier)` | Provide fallback value | `orElse(val)` **always** evaluates `val`; `orElseGet` is **lazy**. |
| `.orElseThrow(exSupplier)` | Throw custom exception if empty | Replaces `if (obj == null) throw ...`. |

> **When NOT to use `Optional`:**
> - **Class fields / records** (not `Serializable`, adds wrapper overhead) — store `couponCode` as nullable internally and expose `Optional<String> findCouponCode()`.
> - **Method / constructor parameters** (forces callers to wrap arguments).
> - **Collections** (return empty `List.of()` / `Map.of()` instead of `Optional<List<T>>`).

### 2. `java.time` API
| Type | Represents | Key Usage |
| :--- | :--- | :--- |
| **`LocalDate`** | Date only (`2026-12-13`) | `startDate.plus(billingPeriod)`, `ChronoUnit.DAYS.between(...)` |
| **`LocalDateTime`** | Date + time, **no zone** | Combine `LocalDate` + `LocalTime` before applying a zone |
| **`ZonedDateTime`** | Date + time + time zone | `withZoneSameInstant(ZoneId.of("UTC"))` converts IST <-> UTC |
| **`Period`** | Date-based span (`P1M`, `P1Y`) | Months/years/days between `LocalDate`s |
| **`Duration`** | Time-based span (`PT254H`) | Exact hours/minutes/seconds between instants (`ZonedDateTime`) |
| **`DateTimeFormatter`** | Thread-safe formatting/parsing | `DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a z")` |

---

## 🔄 Null-Heavy Lookup Refactoring

**Before (null-prone):**
```java
Subscription sub = store.get(id); // returns null if missing -> risk of NullPointerException
```
**After (safe `Optional` in [SubscriptionService.java](SubscriptionService.java)):**
```java
public Optional<Subscription> findById(String id) {
    if (id == null || id.isBlank()) return Optional.empty();
    return Optional.ofNullable(store.get(id.trim().toUpperCase()));
}

public Subscription getByIdOrThrow(String id) {
    return findById(id)
            .orElseThrow(() -> new SubscriptionNotFoundException("Subscription not found: " + id));
}
```

---

## ▶️ How to Compile & Run

```bash
javac *.java
java SubscriptionCalculator
```

### Verified Output
```text
=== 1. Subscription Expiry, Days Remaining & Grace Period ===
SUB-101 | Pro Monthly       | Start: 2026-11-13 | Expiry: 2026-12-13 | Grace End: 2026-12-20 | 10 day(s) remaining | Coupon: SAVE20
SUB-102 | Annual Enterprise | Start: 2026-01-03 | Expiry: 2027-01-03 | Grace End: 2027-01-18 | 31 day(s) remaining | Coupon: NONE
SUB-103 | Basic Monthly     | Start: 2026-10-31 | Expiry: 2026-11-30 | Grace End: 2026-12-05 | IN GRACE PERIOD (until 2026-12-05) | Coupon: WELCOME10

=== 2. IST <-> UTC Conversion & Duration/Period ===
Billing Term (Period) : P1M
Renewal Time (IST)    : 13 Dec 2026, 11:59 pm IST
Renewal Time (UTC)    : 13 Dec 2026, 06:29 pm UTC
Hours Left (Duration) : 254 hours

=== 3. Optional Patterns & Custom Exception ===
Optional.of plan      : Pro Monthly
orElseGet missing ID  : Guest User (lazy fallback)
orElseThrow caught    : Subscription not found: SUB-999
```

---

## 🎯 Quick Self-Check / Interview Q&A

1. **Why is `orElseGet()` preferred over `orElse()` when building a fallback object?**  
   `orElse()` evaluates its argument eagerly even if the `Optional` has a value; `orElseGet()` runs the `Supplier` only when empty.
2. **How do you convert a timestamp from IST to UTC without changing the instant in time?**  
   Use `zonedIst.withZoneSameInstant(ZoneId.of("UTC"))`.
3. **What is the difference between `Period` and `Duration`?**  
   `Period` measures calendar units (years, months, days) for `LocalDate`; `Duration` measures exact time (seconds/nanoseconds) for `Instant`/`ZonedDateTime`.
4. **Why should `Optional` not be used as a field or parameter?**  
   `Optional` is designed strictly as a return type to signal "possibly absent" results; using it in fields/params adds boilerplate and hurts serialization.
