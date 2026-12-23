# 📝 Day 29 Notes: RESTful API Development — Part 2

Simple extension of the Books API adding **JSON/XML content negotiation**, **`PATCH` partial updates**, and **nested resources (`/authors/{authorId}/books`)**.

---

## 📁 Files
- [pom.xml](pom.xml) — `spring-boot-starter-web` + `jackson-dataformat-xml`
- [Day29Application.java](src/main/java/com/hcl/day29/Day29Application.java)
- [Book.java](src/main/java/com/hcl/day29/model/Book.java) — Added `authorId`
- [BookRequest.java](src/main/java/com/hcl/day29/dto/BookRequest.java), [BookPatchRequest.java](src/main/java/com/hcl/day29/dto/BookPatchRequest.java), [BookResponse.java](src/main/java/com/hcl/day29/dto/BookResponse.java)
- [BookController.java](src/main/java/com/hcl/day29/controller/BookController.java) — `produces`/`consumes` JSON & XML, `PATCH`, and nested `/authors/{authorId}/books`

---

## ⚡ Quick Cheat Sheet

| Concept | Example / Options |
| :--- | :--- |
| **Content Negotiation** | Client sends `Accept: application/json` or `Accept: application/xml`; Spring uses `produces` + `jackson-dataformat-xml`. |
| **`consumes`** | Declares accepted request body media types (`Content-Type`). |
| **`PATCH` vs `PUT`** | `PUT` replaces the full resource; `PATCH` updates only provided (non-null) fields. |
| **Nested Resource** | `GET /api/v1/authors/{authorId}/books` models the parent-child relationship. |
| **API Versioning Options** | 1. URI path (`/api/v1/books`) · 2. Query param (`?version=1`) · 3. Header (`X-API-Version: 1`) · 4. Media type (`Accept: application/vnd.app.v1+json`) |

---

## ▶️ Run & Test with `curl` / Postman

```powershell
mvn spring-boot:run
```

```powershell
# JSON response
curl http://localhost:8080/api/v1/books -H "Accept: application/json"

# XML response
curl http://localhost:8080/api/v1/books -H "Accept: application/xml"

# Nested resource (books by author 101)
curl http://localhost:8080/api/v1/authors/101/books

# PATCH partial update (only price)
curl -X PATCH http://localhost:8080/api/v1/books/1 -H "Content-Type: application/json" -d "{\"price\":399.0}"
```
