# 📝 Day 13 Notes: Functional Programming (Java)

A simple, easily revisable guide covering **lambdas**, **effectively-final capture**, **built-in functional interfaces & composition**, **all 4 kinds of method references**, and a custom **`@FunctionalInterface`** via the **Product Filter Engine**.

---

## 📁 Files
- [Product.java](Product.java) — `record Product(...)` + `static Product defaultProduct()`
- [DiscountRule.java](DiscountRule.java) — Custom `@FunctionalInterface` (`double apply(double price)`)
- [ProductFilterEngine.java](ProductFilterEngine.java) — Product Filter Engine demo using composed predicates, function chains, consumer printing, supplier defaults, and method references

---

## ⚡ Quick Cheat Sheet

| Topic | Syntax / Example | Key Rule |
| :--- | :--- | :--- |
| **Lambda syntax** | `p -> p.price() <= maxPrice` | Implements an interface with **one** abstract method (SAM). |
| **Effectively-final** | `double maxPrice = 500.0;` used in lambda | Local variables used inside a lambda cannot be reassigned. |
| **`Predicate<T>`** | `.and()`, `.or()`, `.negate()` | Returns `boolean` (used in `.filter(...)`). |
| **`Function<T, R>`** | `f.andThen(g)` (`f` then `g`), `f.compose(g)` (`g` then `f`) | Transforms `T -> R` (used in `.map(...)`). |
| **`Consumer<T>`** | `c1.andThen(c2)` | Takes `T`, returns `void` (used in `.forEach(...)`). |
| **`Supplier<T>`** | `Product::defaultProduct`, `ArrayList::new` | Takes nothing, returns `T` (used for lazy defaults in `.orElseGet(...)`). |
| **`@FunctionalInterface`** | `@FunctionalInterface interface DiscountRule` | Compiler enforces **exactly 1** abstract method. |

---

## 🔗 4 Kinds of Method References (All Used in `ProductFilterEngine`)

| # | Kind | Syntax | Example in Code | Equivalent Lambda |
| :--- | :--- | :--- | :--- | :--- |
| **1** | **Static method** | `Class::staticMethod` | `Product::defaultProduct` | `() -> Product.defaultProduct()` |
| **2** | **Bound instance method** | `instance::method` | `System.out::println`, `tenPercentOff::apply` | `s -> System.out.println(s)` |
| **3** | **Unbound instance method** | `Class::instanceMethod` | `Product::inStock`, `Product::name`, `String::toUpperCase` | `p -> p.inStock()` |
| **4** | **Constructor reference** | `Class::new` | `ArrayList::new` | `() -> new ArrayList<>()` |

---

## ▶️ How to Compile & Run

```bash
javac *.java
java ProductFilterEngine
```

### Verified Output
```text
=== Eligible: In-Stock Electronics <= $500 ===
-> P101 | [PROMO] WIRELESS MOUSE -> $31.85 (was $29.99)
-> P102 | [PROMO] MECHANICAL KEYBOARD -> $127.44 (was $120.00)

=== Out-of-Stock OR Home Products (negate + or) ===
USB-C Hub
Desk Lamp

=== Default Supplier Fallback (Category: Gaming) ===
Product[id=P000, name=Default Item, category=General, price=0.0, inStock=false]
```

---

## 🎯 Quick Self-Check / Interview Q&A

1. **Why must captured local variables in a lambda be effectively final?**  
   Lambdas capture a *copy* of the local variable value (since stack frames disappear), so mutating it would cause inconsistent state.
2. **What is the difference between `f.andThen(g)` and `f.compose(g)`?**  
   `f.andThen(g)` runs `f` first and passes the result to `g`; `f.compose(g)` runs `g` first and passes the result to `f`.
3. **Why use `.orElseGet(Supplier)` instead of `.orElse(value)` for defaults?**  
   `.orElseGet(Product::defaultProduct)` is **lazy** — it creates the default object only if the `Optional` is empty.
4. **What does `@FunctionalInterface` guarantee?**  
   Compile-time protection ensuring the interface has only one abstract method (though `default` and `static` methods are allowed).
