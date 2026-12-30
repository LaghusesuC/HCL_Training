# 📝 Day 37 Notes: Authentication & Authorization (Spring Security)

Simple Spring Boot `3.2.5` secured **Books API** with **in-DB BCrypt users**, **URL + `@PreAuthorize` rules (`USER`/`ADMIN`)**, and **custom `401` / `403` JSON responses**.

> **Test credentials only:** `user1` / `user123` (`ROLE_USER`), `admin1` / `admin123` (`ROLE_ADMIN`).

---

## 📁 Files
- [pom.xml](pom.xml) — `web`, `data-jpa`, `security`, `h2`
- [AppUser.java](src/main/java/com/hcl/day37/entity/AppUser.java) & [AppUserRepository.java](src/main/java/com/hcl/day37/repository/AppUserRepository.java)
- [DatabaseUserDetailsService.java](src/main/java/com/hcl/day37/security/DatabaseUserDetailsService.java) — Loads users from DB
- [SecurityConfig.java](src/main/java/com/hcl/day37/security/SecurityConfig.java) — `SecurityFilterChain`, `BCryptPasswordEncoder`, `@EnableMethodSecurity`, custom `401`/`403` JSON handlers
- [BookController.java](src/main/java/com/hcl/day37/controller/BookController.java) — Public + `USER`/`ADMIN` endpoints with `@PreAuthorize`
- [Day37Application.java](src/main/java/com/hcl/day37/Day37Application.java) — Seeds BCrypt users on startup

---

## ⚡ Quick Cheat Sheet

| Concept | Key Point |
| :--- | :--- |
| **AuthN vs AuthZ** | **AuthN (Authentication)** = who you are (`401` if failed). **AuthZ (Authorization)** = what you can do (`403` if denied). |
| **Role vs Authority** | `hasRole("ADMIN")` automatically checks for authority `ROLE_ADMIN`. |
| **`BCryptPasswordEncoder`** | Salted adaptive hash; never store plaintext passwords. |
| **`@PreAuthorize`** | Method-level AuthZ enabled by `@EnableMethodSecurity`. |
| **CSRF vs CORS** | **CSRF** protects cookie/session apps (safe to disable for stateless token/Basic APIs). **CORS** controls which browser origins may call the API. |

---

## ▶️ Run & Test with `curl`

```powershell
cd e:\HCL_Training\Daily_Task\Day_37
mvn spring-boot:run
```

```powershell
# 1. Public -> 200 OK
curl http://localhost:8080/api/v1/public/ping

# 2. Unauthenticated -> 401 JSON
curl http://localhost:8080/api/v1/books

# 3. USER reading books -> 200 OK
curl -u user1:user123 http://localhost:8080/api/v1/books

# 4. USER deleting book -> 403 JSON
curl -u user1:user123 -X DELETE http://localhost:8080/api/v1/books/1

# 5. ADMIN deleting book -> 200 OK
curl -u admin1:admin123 -X DELETE http://localhost:8080/api/v1/books/1
```
