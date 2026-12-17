# Assignment 6: Spring Core, Spring Boot, and REST (`Student Records API`)

Layered Spring Boot `3.2.5` REST API with **Controller / Service / Repository / Entity / DTO** separation, **`@Valid` Bean Validation**, **`@RestControllerAdvice` centralized error handling**, and **OpenAPI / Swagger UI**.

---

## 📁 Architecture & Layers

- **Controller (`StudentController`):** Handles HTTP routing (`/api/v1/students`), `@Valid` request binding, and `201 Created` (`Location` header) / `204 No Content` responses.
- **Service (`StudentService`):** Business logic, entity ↔ DTO mapping, and `StudentNotFoundException`.
- **Repository (`StudentRepository`):** In-memory `ConcurrentHashMap` storage.
- **Entity & DTOs (`Student`, `StudentRequest`, `StudentPatchRequest`, `StudentResponse`):** Separates internal domain model from validated API contracts.
- **Exception Handling (`GlobalExceptionHandler`):** `@RestControllerAdvice` converting validation errors to `400 Bad Request` and missing IDs to `404 Not Found`.

---

## ▶️ Run & OpenAPI Docs

```powershell
mvn spring-boot:run
```
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

---

## 🧪 Endpoints

| Method | URL | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/students` | List all students | `200` |
| `GET` | `/api/v1/students/{id}` | Get student by ID | `200`, `404` |
| `POST` | `/api/v1/students` | Create student (validated) | `201`, `400` |
| `PUT` | `/api/v1/students/{id}` | Full update (validated) | `200`, `400`, `404` |
| `PATCH` | `/api/v1/students/{id}` | Partial update (validated) | `200`, `400`, `404` |
| `DELETE` | `/api/v1/students/{id}` | Delete student | `204`, `404` |
