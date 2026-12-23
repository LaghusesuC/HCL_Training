# 📝 Day 31 Notes: API Documentation (OpenAPI 3.0 / Swagger)

Simple Spring Boot `3.2.5` Books API documented with **`springdoc-openapi`**, **`@Operation`**, **`@ApiResponse`**, and **`@Schema`** examples & `ProblemDetail` error schemas.

---

## 📁 Files
- [pom.xml](pom.xml) — `spring-boot-starter-web`, `validation`, `springdoc-openapi-starter-webmvc-ui:2.5.0`
- [Day31Application.java](src/main/java/com/hcl/day31/Day31Application.java) — `@OpenAPIDefinition` metadata
- [BookRequest.java](src/main/java/com/hcl/day31/dto/BookRequest.java) & [BookResponse.java](src/main/java/com/hcl/day31/dto/BookResponse.java) — `@Schema` descriptions & examples
- [BookController.java](src/main/java/com/hcl/day31/controller/BookController.java) — `@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`
- [GlobalExceptionHandler.java](src/main/java/com/hcl/day31/exception/GlobalExceptionHandler.java) & [BookNotFoundException.java](src/main/java/com/hcl/day31/exception/BookNotFoundException.java)

---

## ⚡ Quick Cheat Sheet

### Code-First vs Contract-First
| Approach | How It Works | Best For |
| :--- | :--- | :--- |
| **Code-First** *(used here)* | Write Spring controllers + annotations; `springdoc` generates `openapi.json`. | Fast MVPs & small teams |
| **Contract-First** | Write `openapi.yaml` first, validate it, then generate server/client stubs. | Large teams, parallel FE/BE dev |

### Key OpenAPI Annotations
- `@OpenAPIDefinition` — API title, version, description, contact.
- `@Tag` — Groups endpoints in Swagger UI.
- `@Operation` — Summary and description for an endpoint.
- `@ApiResponse` / `@ApiResponses` — Documents `200`, `201`, `204`, `400`, `404` schemas.
- `@Schema` — Field descriptions and sample values (`example`).

---

## ▶️ Run, Export `openapi.json` & Validate

```powershell
mvn spring-boot:run
```
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Export `openapi.json`:**
  ```powershell
  curl http://localhost:8080/v3/api-docs -o openapi.json
  ```
- **Validate the spec:**
  - Online: paste `openapi.json` into [Swagger Editor](https://editor.swagger.io/)
  - CLI: `npx @redocly/cli lint openapi.json`
