# 📝 Day 30 Notes: Validation & Error Handling (`ProblemDetail`)

Simple Spring Boot `3.2.5` Books API demonstrating **Bean Validation**, a **custom `@ValidIsbn` validator**, and **`@RestControllerAdvice`** returning **RFC 7807 `ProblemDetail`** with a list of field errors.

---

## 📁 Files
- [pom.xml](pom.xml) — `spring-boot-starter-web` + `spring-boot-starter-validation`
- [ValidIsbn.java](src/main/java/com/hcl/day30/validation/ValidIsbn.java) & [IsbnValidator.java](src/main/java/com/hcl/day30/validation/IsbnValidator.java) — Custom ISBN-10 / ISBN-13 validator
- [BookRequest.java](src/main/java/com/hcl/day30/dto/BookRequest.java) — `@NotBlank`, `@Size`, `@ValidIsbn`, `@Positive`, `@Email`, `@Future`
- [BookResponse.java](src/main/java/com/hcl/day30/dto/BookResponse.java)
- [BookNotFoundException.java](src/main/java/com/hcl/day30/exception/BookNotFoundException.java)
- [GlobalExceptionHandler.java](src/main/java/com/hcl/day30/exception/GlobalExceptionHandler.java) — `@RestControllerAdvice` returning RFC 7807 `ProblemDetail`
- [BookController.java](src/main/java/com/hcl/day30/controller/BookController.java) — `@Valid @RequestBody`

---

## ⚡ Quick Cheat Sheet

| Annotation / Concept | Purpose |
| :--- | :--- |
| **`@Valid`** | Triggers Bean Validation on `@RequestBody` before entering the controller method. |
| **`@NotBlank` / `@Size`** | Rejects `null`/empty/whitespace strings and checks min/max length. |
| **`@Positive` / `@Email` / `@Future`** | Validates numeric sign, email format, and future date. |
| **Custom `@Constraint`** | Pair an annotation (`@ValidIsbn`) with a `ConstraintValidator<ValidIsbn, String>`. |
| **Validation Groups** | Interfaces like `OnCreate` / `OnUpdate` used with `@Validated(OnCreate.class)` for different rules per endpoint. |
| **`ProblemDetail` (RFC 7807)** | Standard JSON error format (`type`, `title`, `status`, `detail`, plus custom `errors` list). |

---

## ▶️ Run & Test with `curl` / Postman

```powershell
mvn spring-boot:run
```

```powershell
# 1. Invalid payload -> 400 ProblemDetail with field errors
curl -X POST http://localhost:8080/api/v1/books -H "Content-Type: application/json" -d "{\"title\":\"A\",\"author\":\"\",\"isbn\":\"123\",\"price\":-10,\"publisherEmail\":\"bad\",\"releaseDate\":\"2020-01-01\"}"

# 2. Missing book -> 404 ProblemDetail
curl http://localhost:8080/api/v1/books/999
```
