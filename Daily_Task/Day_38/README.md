# 📝 Day 38 Notes: JWT Authentication (Access, Refresh & Logout)

Simple Spring Boot `3.2.5` JWT authentication demo with **`/auth/login`**, **`/auth/refresh`**, **`/auth/logout` (revocation list)**, **5-minute access tokens**, and **`OncePerRequestFilter`**.

> **Test credentials only:** `user1` / `user123` (`ROLE_USER`).

---

## 📁 Files
- [pom.xml](pom.xml) — `web`, `security`, `jjwt` (`0.12.5`)
- [JwtService.java](src/main/java/com/hcl/day38/security/JwtService.java) — Signs/validates tokens (5m access, 24h refresh) + `revokedTokenIds` set
- [JwtAuthFilter.java](src/main/java/com/hcl/day38/security/JwtAuthFilter.java) — `OncePerRequestFilter` validating Bearer access tokens
- [SecurityConfig.java](src/main/java/com/hcl/day38/security/SecurityConfig.java) — Stateless filter chain + JSON `401` entry point
- [AuthController.java](src/main/java/com/hcl/day38/controller/AuthController.java) — `/api/v1/auth/login`, `/refresh`, `/logout`, and `/api/v1/protected/me`

---

## ⚡ JWT Structure (3 Base64URL Parts)
`HEADER.PAYLOAD.SIGNATURE`
- **Header:** Algorithm (`HS384`) & type (`JWT`)
- **Payload:** Claims (`jti`, `sub`, `role`, `type`, `iat`, `exp`)
- **Signature:** HMAC signature proving the token was issued by the server and **not tampered with**

---

## ▶️ Run & Test Flow

```powershell
cd e:\HCL_Training\Daily_Task\Day_38
mvn spring-boot:run
```

```powershell
# 1. Login -> get accessToken (5 min) + refreshToken (24 hr)
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\":\"user1\",\"password\":\"user123\"}"

# 2. Call protected endpoint with accessToken -> 200 OK
curl http://localhost:8080/api/v1/protected/me -H "Authorization: Bearer <ACCESS_TOKEN>"

# 3. Tamper last character of token -> 401 Unauthorized
curl http://localhost:8080/api/v1/protected/me -H "Authorization: Bearer <TAMPERED_TOKEN>"

# 4. Refresh expired/old accessToken -> new 5-min accessToken
curl -X POST http://localhost:8080/api/v1/auth/refresh -H "Content-Type: application/json" -d "{\"refreshToken\":\"<REFRESH_TOKEN>\"}"

# 5. Logout (revokes both tokens) -> subsequent calls return 401
curl -X POST http://localhost:8080/api/v1/auth/logout -H "Authorization: Bearer <ACCESS_TOKEN>" -H "Content-Type: application/json" -d "{\"refreshToken\":\"<REFRESH_TOKEN>\"}"
```
