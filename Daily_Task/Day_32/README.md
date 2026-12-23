# 📝 Day 32 Notes: Spring Data JPA — Part 1

Simple Spring Boot `3.2.5` Books API connected to **MySQL** using **`JpaRepository`**, **derived query methods**, **JPQL & native `@Query`**, and **Flyway migrations**.

---

## 📁 Files
- [pom.xml](pom.xml) — `spring-boot-starter-data-jpa`, `mysql-connector-j`, `flyway-core`, `flyway-mysql`
- [application.yml](src/main/resources/application.yml) — MySQL datasource + `ddl-auto: validate` + Flyway enabled
- [V1__create_books_table.sql](src/main/resources/db/migration/V1__create_books_table.sql) — Creates `books` table & seeds 3 rows
- [Book.java](src/main/java/com/hcl/day32/entity/Book.java) — `@Entity`, `@Id`, `@GeneratedValue(IDENTITY)`, `@Column`
- [BookRepository.java](src/main/java/com/hcl/day32/repository/BookRepository.java) — `findByAuthorContainingIgnoreCase`, JPQL `@Query`, and native `@Query`
- [BookController.java](src/main/java/com/hcl/day32/controller/BookController.java) — CRUD + query endpoints

---

## ⚡ Quick Cheat Sheet

### `ddl-auto` vs Flyway
| Setting | Use |
| :--- | :--- |
| `ddl-auto: create` / `create-drop` | Quick throwaway tests only (drops data!). |
| `ddl-auto: update` | Convenient in local dev, risky in production. |
| **`ddl-auto: validate` + Flyway** | **Best practice:** Flyway runs versioned SQL (`V1__...sql`); Hibernate verifies entities match the schema. |

### Query Options in `BookRepository`
- **Derived method:** `findByAuthorContainingIgnoreCase(String author)` — zero SQL needed.
- **JPQL `@Query`:** Queries Java entity/field names (`SELECT b FROM Book b WHERE b.price <= :maxPrice`).
- **Native `@Query`:** Uses raw MySQL SQL (`nativeQuery = true`) against table `books`.

---

## ▶️ Run & Test

```powershell
# Make sure MySQL is running (override DB_USERNAME / DB_PASSWORD if needed)
mvn spring-boot:run
```
- `GET http://localhost:8080/api/v1/books`
- `GET http://localhost:8080/api/v1/books/search?author=bloch`
- `GET http://localhost:8080/api/v1/books/max-price?price=550`
- `GET http://localhost:8080/api/v1/books/search-title?q=clean`
