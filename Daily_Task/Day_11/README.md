# 📝 Day 11 Notes: AI Integration (Core Java)

A simple, easily revisable guide on **prompting AI for Java boilerplate** and **critically reviewing AI-generated OOP code**.

---

## ⚡ AI Code Review Checklist (6-Point Quick Scan)

| Check | What Goes Wrong in AI Code | What to Fix |
| :--- | :--- | :--- |
| **1. Encapsulation** | `public` fields or missing validation in constructors/setters | Make fields `private`; validate inputs (`IllegalArgumentException`) |
| **2. Returned internal lists** | `return this.courses;` lets callers do `.clear()` or `.add()` | Copy in constructor (`new ArrayList<>(c)`); return `Collections.unmodifiableList(...)` or `List.copyOf(...)` |
| **3. `equals` & `hashCode`** | Omitted or uses mutable/all fields instead of business ID | Implement both using unique `id` (`Objects.equals` / `Objects.hash`) |
| **4. Null handling** | No `null`/blank checks -> delayed `NullPointerException` | Fail fast with `Objects.requireNonNull(...)` and `isBlank()` |
| **5. Collection choice** | Uses `List` + linear scan (`O(n)`) for ID lookups | Use `Map<String, Student>` (`LinkedHashMap` / `HashMap`) for `O(1)` lookup |
| **6. Swallowed exceptions** | Empty `catch (Exception e) {}` or returning `null` silently | Handle explicitly or throw meaningful exception (`NoSuchElementException`) |

---

## 🧪 Drill 1: Vague vs Specific Prompt (`Student` POJO)

### A. Vague Prompt
> `"Write a Student class in Java with id, name, gpa, and courses."`

**Typical AI Output (Flawed):**
```java
public class Student {
    public String id;
    public String name;
    public double gpa;
    public List<String> courses; // raw public fields, no validation, no equals/hashCode
}
```

### B. Specific Prompt
> `"Write an encapsulated Java 17 Student POJO with private fields (final id, name, gpa, courses), constructor/setter validation (non-blank id/name, gpa 0.0–10.0), defensive copy and unmodifiable return for courses, and equals/hashCode based only on id."`

**Result:** Clean, safe [Student.java](Student.java) with `private` fields, fail-fast validation, defensive copying, unmodifiable `getCourses()`, and `id`-based `equals`/`hashCode`.

### Quick Comparison

| Aspect | Vague Prompt Result | Specific Prompt Result |
| :--- | :--- | :--- |
| **Field visibility** | Often `public` or mutable `id` | `private final String id`, `private` fields |
| **Validation** | None (allows `null` name or `gpa = -5`) | Validates non-blank strings and GPA `0.0..10.0` |
| **Courses list** | Exposes internal `List` reference | Defensive copy on input + `unmodifiableList` getter |
| **Identity (`Set`/`Map`)** | Missing `equals`/`hashCode` (object identity only) | Consistent `equals` + `hashCode` using `id` |

---

## 🔍 Drill 2: `StudentService` Review & Issue Log (6 Issues Found & Fixed)

### Typical Unreviewed AI Draft (`StudentService`)
```java
public class StudentService {
    public List<Student> students = new ArrayList<>(); // Issue 1 & 2

    public void addStudent(Student s) {
        students.add(s); // Issue 3 & 5: accepts null and duplicate IDs
    }

    public Student findById(String id) {
        try {
            for (Student s : students) { // Issue 2: O(n) loop
                if (s.getId() == id) return s; // Issue 5: == instead of equals
            }
        } catch (Exception e) { } // Issue 6: swallowed exception!
        return null;
    }

    public List<Student> getAllStudents() {
        return students; // Issue 4: leaks internal mutable list
    }
}
```

### Issues Logged & Fixed (in [StudentService.java](StudentService.java) & [Student.java](Student.java))

| # | Category | Issue Found in AI Draft | Fix Applied |
| :--- | :--- | :--- | :--- |
| **1** | **Encapsulation** | `students` list was `public`, allowing direct external modification. | Made storage `private final` inside `StudentService`. |
| **2** | **Collection choice** | Used `ArrayList` with `for` loop (`O(n)`) for `findById()`. | Switched to `Map<String, Student>` (`LinkedHashMap`) for `O(1)` lookup by ID while keeping insertion order. |
| **3** | **Null / blank checks** | `addStudent(null)` or `findById(null)` caused silent bugs or `NPE`. | Added `Objects.requireNonNull(...)` and `id.isBlank()` checks throwing `IllegalArgumentException`. |
| **4** | **Returned internal lists** | `getAllStudents()` and `Student.getCourses()` returned internal lists directly. | Returned `List.copyOf(studentsById.values())` and `Collections.unmodifiableList(courses)` + defensive copy in `Student` constructor. |
| **5** | **Equality & duplicates** | Used `s.getId() == id` (reference check), no duplicate check, and missing `equals`/`hashCode` on `Student`. | Used `Map` key lookup (`.equals()`), rejected duplicate IDs in `addStudent()`, and implemented `equals`/`hashCode` on `Student.id`. |
| **6** | **Swallowed exceptions** | Empty `catch (Exception e) {}` hid errors and returned `null` when missing. | Removed empty `catch`; `findById()` throws `NoSuchElementException` explicitly when ID is missing. |

---

## ▶️ How to Compile & Run

```bash
javac Student.java StudentService.java Main.java
java Main
```

### Verified Output
```text
s1 courses (protected from caller mutation): [Core Java, SQL]
Getter returned unmodifiable list: UnsupportedOperationException caught
Found S102: Student{id='S102', name='Meera', gpa=9.3, courses=[Spring Boot, Git]}
Average GPA: 9.00
Service getAllStudents() is unmodifiable: UnsupportedOperationException caught
Set size for same-ID students: 1
Duplicate rejected: Duplicate student ID: S101
Missing ID throws explicitly: Student not found with ID: S999
```

---

## 🎯 Quick Self-Check / Interview Q&A

1. **Why make a defensive copy of a `List` passed to a constructor?**  
   If you store the caller's list directly (`this.courses = courses`), the caller can still mutate it outside your class.
2. **Why is `==` dangerous for comparing `String` IDs?**  
   `==` compares memory addresses, not text; two distinct `String` objects with `"S101"` can return `false`. Always use `.equals()`.
3. **Why is `LinkedHashMap<String, Student>` better than `ArrayList<Student>` here?**  
   `Map` gives `O(1)` lookup and prevents duplicate keys by `id`, whereas `List` requires an `O(n)` scan.
4. **Why should you never write an empty `catch (Exception e) {}`?**  
   Swallowing exceptions hides real bugs, makes debugging impossible, and leaves callers with `null` or corrupt state.
