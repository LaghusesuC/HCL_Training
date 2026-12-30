# 📝 Day 33 Notes: Spring Data JPA — Part 2

Simple Spring Boot `3.2.5` + H2 library demo covering **`Author` ↔ `Book` relationships**, **N+1 fix with `JOIN FETCH`**, **pagination & sorting (`Pageable`/`Sort`)**, **`@Transactional` rollback**, and **`@Version` optimistic locking**.

---

## 📁 Files
- [pom.xml](pom.xml) — `spring-boot-starter-web`, `data-jpa`, `h2`
- [application.yml](src/main/resources/application.yml) — In-memory H2, `open-in-view: false`, `show-sql: true`
- [Author.java](src/main/java/com/hcl/day33/entity/Author.java) & [Book.java](src/main/java/com/hcl/day33/entity/Book.java) — `@OneToMany` / `@ManyToOne` (`LAZY`), owning side `Book.author`, and `@Version`
- [AuthorRepository.java](src/main/java/com/hcl/day33/repository/AuthorRepository.java) — `JOIN FETCH` query fixing N+1
- [BookRepository.java](src/main/java/com/hcl/day33/repository/BookRepository.java) — Inherits `Pageable` / `Sort`
- [LibraryService.java](src/main/java/com/hcl/day33/service/LibraryService.java) — `@Transactional` borrow with rollback on `RuntimeException`
- [LibraryController.java](src/main/java/com/hcl/day33/controller/LibraryController.java) — REST endpoints
- [Day33Application.java](src/main/java/com/hcl/day33/Day33Application.java) — Seeds data & demos `@Version` `ObjectOptimisticLockingFailureException`

---

## ⚡ Quick Cheat Sheet

| Concept | Key Point |
| :--- | :--- |
| **Owning side (`@ManyToOne`)** | Holds the FK (`author_id`). Inverse side uses `mappedBy = "author"`. |
| **N+1 Problem** | Fetching `N` authors + lazy-loading each author's books fires `1 + N` queries. Fixed with `JOIN FETCH`. |
| **Pagination & Sorting** | `PageRequest.of(page, size, Sort.by("title").ascending())` returns `Page<Book>`. |
| **`@Transactional` Rollback** | Rolls back by default on unchecked (`RuntimeException`) exceptions. |
| **Optimistic Locking (`@Version`)** | Checks `WHERE id = ? AND version = ?` on update; throws `ObjectOptimisticLockingFailureException` if stale. |

---

## ▶️ Run & Test

```powershell
cd e:\HCL_Training\Daily_Task\Day_33
mvn spring-boot:run
```
- **Authors (JOIN FETCH, no N+1):** `GET http://localhost:8080/api/v1/authors`
- **Paged & sorted books:** `GET http://localhost:8080/api/v1/books?page=0&size=2&sortBy=title`
- **Borrow (commits):** `POST http://localhost:8080/api/v1/books/1/borrow`
- **Borrow (rolls back):** `POST http://localhost:8080/api/v1/books/1/borrow?fail=true`
