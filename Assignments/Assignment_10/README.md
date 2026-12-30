# Assignment 10: SOLID and Design Patterns

Simple plain-Java refactoring demonstrating **Single Responsibility Principle (SRP)**, **Dependency Inversion Principle (DIP)** via **constructor injection**, the **Strategy pattern**, and a concise pattern design rationale.

---

## 1. SRP Violation & Refactoring

**Before (Violation):** A single `StudentManager` class handled validation, database persistence, *and* email sending — giving it **3 reasons to change**.

**After (Refactored):**
- [StudentValidator.java](StudentValidator.java) — Validation rules only
- [StudentRepository.java](StudentRepository.java) / [InMemoryStudentRepository.java](InMemoryStudentRepository.java) — Persistence abstraction + implementation
- [EmailNotifier.java](EmailNotifier.java) / [ConsoleEmailNotifier.java](ConsoleEmailNotifier.java) — Notification abstraction + implementation
- [DiscountStrategy.java](DiscountStrategy.java) / [RegularDiscountStrategy.java](RegularDiscountStrategy.java) / [FestivalDiscountStrategy.java](FestivalDiscountStrategy.java) — Interchangeable pricing strategies
- [StudentService.java](StudentService.java) — Coordinates registration via **constructor injection** (depends on abstractions, not concrete classes)
- [Main.java](Main.java) — Runs both discount strategies

---

## 2. Class Diagram

```mermaid
classDiagram
    class StudentService {
        -StudentValidator validator
        -StudentRepository repository
        -EmailNotifier notifier
        -DiscountStrategy discountStrategy
        +register(Student) double
    }
    class StudentRepository {
        <<interface>>
        +save(Student)
    }
    class EmailNotifier {
        <<interface>>
        +sendWelcomeEmail(Student, double)
    }
    class DiscountStrategy {
        <<interface>>
        +apply(double) double
    }

    StudentService --> StudentValidator
    StudentService --> StudentRepository
    StudentService --> EmailNotifier
    StudentService --> DiscountStrategy
    StudentRepository <|.. InMemoryStudentRepository
    EmailNotifier <|.. ConsoleEmailNotifier
    DiscountStrategy <|.. RegularDiscountStrategy
    DiscountStrategy <|.. FestivalDiscountStrategy
```

---

## 3. When to Use Other Patterns

| Pattern | Appropriate Use Case |
| :--- | :--- |
| **Factory** | Creating the right `SalaryComponentCalculator` (`FIXED` vs `PERCENTAGE`) from a config enum without scattering `if/else` + `new`. |
| **Adapter** | Wrapping a legacy/third-party SMS or payment SDK to match your app's `EmailNotifier` / `PaymentGateway` interface. |
| **Repository** | Abstracting SQL/JPA persistence behind `StudentRepository` so services stay testable with mocks. |
| **Builder** | Constructing complex immutable objects with many optional fields (e.g., PDF payslip or HTTP report request). |

---

## 4. Why Unnecessary Patterns Hurt Maintainability

Adding a design pattern without a real design need causes **over-engineering**:
- Extra interfaces, factories, and wrapper classes make simple code harder to read and trace.
- More indirection increases onboarding time and debugging effort.
- **Rule of thumb:** Follow **YAGNI / KISS** — start with clean, simple code and introduce a pattern when change or duplication justifies it.

---

## ▶️ How to Compile & Run

```powershell
cd e:\HCL_Training\Assignments\Assignment_10
javac *.java
java Main
```

### Verified Output
```text
=== Strategy 1: Regular (0% off) ===
[DB] Saved student: S101 (Aarav)
[EMAIL] To: aarav@college.edu | Enrolled! Final Fee: $1000.00

=== Strategy 2: Festival (15% off) ===
[DB] Saved student: S101 (Aarav)
[EMAIL] To: aarav@college.edu | Enrolled! Final Fee: $850.00
```
