# 📝 Day 35 Notes: Project Build Day — Service 1 (Module 6 Consolidation)

A simple, ready-to-use **Spring Boot Layered Code Review Guide** and **Pair Code Review Checklist** covering Module 6 (REST APIs, Validation, OpenAPI, Spring Data JPA, Transactions).

---

## 1. Spring Boot Layer Review Guidelines

| Layer | What to Check |
| :--- | :--- |
| **Controller** | Plural nouns (`/api/v1/...`), no verbs in URLs, proper status codes (`200`, `201` + `Location`, `204`, `400`, `404`, `409`), `@Valid` on request bodies, zero business logic. |
| **DTO / Mapper** | Never expose JPA `@Entity` directly; use Java `record` DTOs for request/response with Bean Validation (`@NotBlank`, `@Positive`, `@Email`). |
| **Service** | Constructor injection (`private final`), clear `@Transactional` boundaries (`readOnly = true` on reads), throws meaningful domain exceptions. |
| **Repository** | Extends `JpaRepository`, uses derived queries or JPQL `@Query`, prevents N+1 (`JOIN FETCH`), supports `Pageable` / `Sort` on list endpoints. |
| **Exception Handling** | Centralized `@RestControllerAdvice` returning RFC 7807 `ProblemDetail` (no stack traces leaked to clients). |
| **Config & Docs** | Externalized secrets (`${DB_PASSWORD}`), `spring.jpa.open-in-view=false`, Flyway/`validate` for schema management, OpenAPI (`@Operation`, `@ApiResponse`). |

---

## 2. Pair Code Review Checklist (Concept Mandate Rows 5–6)

Use this table when reviewing your partner's Service 1 repository (and your own `Project/payroll-management/`):

| # | Check Item | Pass / Issue | Notes / File & Line | Action Needed |
| :--- | :--- | :---: | :--- | :--- |
| **1** | Plural REST URLs & proper HTTP methods | [ ] Pass / [ ] Issue | | |
| **2** | Correct HTTP status codes (`201`, `204`, `400`, `404`, `409`) | [ ] Pass / [ ] Issue | | |
| **3** | DTO records used (no JPA entities returned) | [ ] Pass / [ ] Issue | | |
| **4** | `@Valid` + Bean Validation constraints on inputs | [ ] Pass / [ ] Issue | | |
| **5** | `@RestControllerAdvice` returns `ProblemDetail` | [ ] Pass / [ ] Issue | | |
| **6** | OpenAPI / Swagger UI documents endpoints & errors | [ ] Pass / [ ] Issue | | |
| **7** | Constructor injection used (no field `@Autowired`) | [ ] Pass / [ ] Issue | | |
| **8** | Relationships mapped cleanly (`LAZY`, no N+1) | [ ] Pass / [ ] Issue | | |
| **9** | Pagination & sorting (`Pageable`) on list endpoints | [ ] Pass / [ ] Issue | | |
| **10** | `@Transactional` applied cleanly on service layer | [ ] Pass / [ ] Issue | | |

---

## 3. Quick Self-Review Snapshot (`Project/payroll-management/`)

- **Strengths verified from `application.properties`:**
  - `spring.jpa.open-in-view=false` is enabled.
  - Database credentials use env var placeholders (`${DB_URL}`, `${DB_USERNAME}`, `${DB_PASSWORD}`).
  - Actuator limits web exposure to `health,info` with `show-details=never`.
- **Improvement candidates to check during pair review:**
  - Prefer Flyway + `ddl-auto=validate` instead of `ddl-auto=update` before production.
  - Confirm `show-sql=false` in production profile so sensitive queries aren't logged.
  - Verify all 4 controllers (`EmployeeController`, `SalaryComponentController`, `SalaryStructureController`, `SalaryAssignmentController`) use DTOs, `@Valid`, and consistent status codes.

---

## 4. Pair Review Sign-Off
- **Reviewer:** ______________________
- **Partner Repo:** ______________________
- **Top 2 Fixes:**
  1. ________________________________________
  2. ________________________________________
