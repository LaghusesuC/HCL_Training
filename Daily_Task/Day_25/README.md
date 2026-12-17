# 📝 Day 25 Notes: Spring Core Concepts (`Notification Lab`)

A simple, easily revisable guide covering **IoC & `ApplicationContext`**, **Constructor Injection**, **`@Primary` & `@Qualifier`**, **Bean Scopes (`singleton` vs `prototype`)**, and **Bean Lifecycle (`@PostConstruct` / `@PreDestroy`)**.

---

## 📁 Files
- [pom.xml](pom.xml) — Maven project (`spring-context:6.1.14`, `jakarta.annotation-api:2.1.1`, Java 17)
- [NotificationSender.java](src/main/java/com/hcl/day25/NotificationSender.java) — Interface
- [EmailNotificationSender.java](src/main/java/com/hcl/day25/EmailNotificationSender.java) — `@Service("emailSender")`, `@Primary`, `@PostConstruct`/`@PreDestroy`
- [SmsNotificationSender.java](src/main/java/com/hcl/day25/SmsNotificationSender.java) — `@Service("smsSender")`, `@PostConstruct`/`@PreDestroy`
- [NotificationConfig.java](src/main/java/com/hcl/day25/NotificationConfig.java) — `@Configuration`, `@ComponentScan`, `@Bean` (`singleton` vs `prototype`)
- [NotificationService.java](src/main/java/com/hcl/day25/NotificationService.java) — Constructor injection with `@Primary` and `@Qualifier("smsSender")`
- [Day25App.java](src/main/java/com/hcl/day25/Day25App.java) — `AnnotationConfigApplicationContext` runner

---

## ⚡ Quick Cheat Sheet

| Concept | Key Point |
| :--- | :--- |
| **IoC & `ApplicationContext`** | Spring's `ApplicationContext` creates, wires, and manages bean lifecycles. |
| **Constructor vs Setter vs Field Injection** | **Constructor injection** is preferred: allows `final` immutable fields, guarantees required dependencies, and is easy to unit test without Spring. |
| **`@Component` / `@Service` / `@Repository`** | Stereotype annotations for auto-detected beans (`@Service` = business logic, `@Repository` = data access + exception translation). |
| **`@Bean` in `@Configuration`** | Explicit Java-based bean definition (useful for third-party classes or custom scopes). |
| **`@Primary` vs `@Qualifier`** | `@Primary` sets the default bean when multiple implementations exist; `@Qualifier("smsSender")` picks a specific bean by name. |
| **`singleton` vs `prototype`** | `singleton` (default): 1 shared instance per container (`s1 == s2` is `true`). `prototype`: new instance on every `getBean()` (`p1 == p2` is `false`). |
| **`@PostConstruct` / `@PreDestroy`** | Lifecycle hooks called after dependency injection and before container shutdown (`context.close()`). |

---

## ▶️ How to Run

```powershell
mvn compile exec:java "-Dexec.mainClass=com.hcl.day25.Day25App"
```
