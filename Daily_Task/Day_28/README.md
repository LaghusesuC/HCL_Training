# 📝 Day 28 Notes: RESTful API Development — Part 1 (`Books API`)

A simple, easily revisable Spring Boot REST API with **in-memory storage**, **DTO records**, a **mapper**, **query param search**, **`201 Created` + `Location` header**, and **`204 No Content`** on delete.

---

## 📁 Files
- [pom.xml](pom.xml) — Spring Boot `3.2.5` (`spring-boot-starter-web`, Java 17)
- [Day28Application.java](src/main/java/com/hcl/day28/Day28Application.java) — Main entry point
- [Book.java](src/main/java/com/hcl/day28/model/Book.java) — Domain entity
- [BookRequest.java](src/main/java/com/hcl/day28/dto/BookRequest.java) & [BookResponse.java](src/main/java/com/hcl/day28/dto/BookResponse.java) — Immutable DTO records
- [BookMapper.java](src/main/java/com/hcl/day28/mapper/BookMapper.java) — Entity ↔ DTO mapping layer
- [BookController.java](src/main/java/com/hcl/day28/controller/BookController.java) — `@RestController` at `/api/v1/books`

---

## ▶️ Run & Test with Postman / `curl`

```powershell
mvn spring-boot:run
```

| Action | Method & URL | Expected Status |
| :--- | :--- | :--- |
| **List / Search** | `GET http://localhost:8080/api/v1/books?author=Joshua` | `200 OK` |
| **Get by ID** | `GET http://localhost:8080/api/v1/books/1` | `200 OK` (or `404`) |
| **Create** | `POST http://localhost:8080/api/v1/books` (`{"title":"Java 21","author":"Cay Horstmann","price":600}`) | `201 Created` + `Location: .../books/3` |
| **Update** | `PUT http://localhost:8080/api/v1/books/1` | `200 OK` |
| **Delete** | `DELETE http://localhost:8080/api/v1/books/1` | `204 No Content` |
