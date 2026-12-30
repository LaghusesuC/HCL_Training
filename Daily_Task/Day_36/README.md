# 📝 Day 36 Notes: Sprint 3 Review — Swagger Demo & Retrospective

A simple, ready-to-use **5-minute Swagger demo script**, **Q&A prep**, and **Sprint 3 retrospective** template.

---

## 1. 5-Minute Swagger Demo Script

| Time | Step | What to Show |
| :--- | :--- | :--- |
| **0:00 – 0:45** | **Overview** | Introduce the **Payroll Management System** (`payroll-management`), tech stack (Spring Boot, JPA, MySQL, Swagger), and open `http://localhost:8080/swagger-ui.html`. |
| **0:45 – 1:45** | **Happy Path (`POST`)** | Create a valid record (e.g., Employee or Salary Component) and highlight **`201 Created`** + `Location` header. |
| **1:45 – 2:45** | **Read & Filter (`GET`)** | Fetch the newly created record (`200 OK`) and show paginated/sorted listing or reporting endpoint. |
| **2:45 – 3:45** | **Validation & Error Handling (`400`/`404`)** | Send an invalid payload (`@Valid` -> `400 ProblemDetail` with field errors) and request a missing ID (`404 Not Found`). |
| **3:45 – 4:30** | **Update / Delete (`PUT`/`PATCH`/`DELETE`)** | Show a partial update (`PATCH`) or delete (`204 No Content`). |
| **4:30 – 5:00** | **Wrap-Up** | Point out `/v3/api-docs` (`openapi.json`) and open the floor for 2 questions. |

---

## 2. Practice Reviewer Q&A (2 Questions)

1. **Why do you use DTO records instead of returning JPA `@Entity` classes directly?**  
   DTOs decouple the API contract from the database schema, prevent accidentally exposing internal/sensitive columns, avoid lazy-loading serialization issues (`LazyInitializationException`), and keep Bean Validation rules clean.
2. **How do you prevent N+1 queries and protect data integrity in `@Transactional` methods?**  
   Use `FetchType.LAZY` by default with `JOIN FETCH` when child entities are needed in a single query, and annotate write service methods with `@Transactional` so failures roll back atomically.

---

## 3. Sprint 3 Retrospective

### ✅ What Went Well
- Clean layered architecture (`controller` / `service` / `repository` / `dto` / `entity`).
- Consistent REST design, Bean Validation, and `ProblemDetail` error handling.
- OpenAPI / Swagger UI made live endpoint testing and demos fast and clear.

### 🔧 What to Improve
- Add Flyway migrations (`ddl-auto=validate`) instead of relying on `ddl-auto=update`.
- Expand automated test coverage (`MockMvc` + Mockito + JaCoCo) for edge cases.
- Ensure sensitive fields and `show-sql` logs are disabled in production profiles.

### 🎯 Action Items for Next Sprint
1. Replace any remaining `ddl-auto=update` configs with versioned Flyway scripts.
2. Add centralized `@RestControllerAdvice` tests for `400`, `404`, and `409` responses.
3. Review security config and JWT handling ahead of integration testing.
