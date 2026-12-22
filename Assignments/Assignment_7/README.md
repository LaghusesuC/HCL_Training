# Assignment 7: Spring Security and JWT

Stateless Spring Boot `3.2.5` API demonstrating **JWT authentication**, **public vs protected endpoints**, **role-based authorization (`STUDENT`, `ADMIN`)**, **token security concepts**, and a **security review checklist**.

> **Test credentials only:** `student1` / `pass123` (`ROLE_STUDENT`), `admin1` / `admin123` (`ROLE_ADMIN`).

---

## 📁 Files
- [pom.xml](pom.xml) — Spring Boot Web, Spring Security, `jjwt` `0.12.5`, and Spring Security Test
- [JwtService.java](src/main/java/com/hcl/assignment7/security/JwtService.java) — Generates and validates signed HMAC-SHA384 (`HS384`) JWTs (15-min expiry)
- [JwtAuthFilter.java](src/main/java/com/hcl/assignment7/security/JwtAuthFilter.java) — Extracts `Authorization: Bearer <token>`, validates, and sets `SecurityContext`
- [SecurityConfig.java](src/main/java/com/hcl/assignment7/security/SecurityConfig.java) — Stateless filter chain, RBAC rules, BCrypt password encoder, test in-memory users
- [AuthController.java](src/main/java/com/hcl/assignment7/controller/AuthController.java) — `POST /api/v1/auth/login`
- [DemoController.java](src/main/java/com/hcl/assignment7/controller/DemoController.java) — Public + `STUDENT` + `ADMIN` endpoints
- [SecurityFlowTest.java](src/test/java/com/hcl/assignment7/SecurityFlowTest.java) — Automated `MockMvc` tests for auth, RBAC, and tampered token rejection

---

## 1. Login-to-Protected-Request Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant A as AuthController
    participant AM as AuthenticationManager
    participant J as JwtService
    participant F as JwtAuthFilter
    participant D as Protected Endpoint

    C->>A: POST /api/v1/auth/login {username, password}
    A->>AM: authenticate(credentials)
    AM-->>A: Authenticated (user + ROLE_*)
    A->>J: generateToken(user, role)
    J-->>A: Signed JWT (exp = 15m)
    A-->>C: 200 OK {token, role}

    C->>F: GET /api/v1/student/profile (Authorization: Bearer <JWT>)
    F->>J: validateAndParse(JWT)
    J-->>F: Claims (sub, role, exp)
    F->>D: SecurityContext populated -> invoke controller
    D-->>C: 200 OK {user, area}
```

---

## 2. Endpoint Access Matrix

| Endpoint | Method | Access Rule | `anonymous` | `STUDENT` | `ADMIN` |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `/api/v1/auth/login` | `POST` | `permitAll()` | `200` | `200` | `200` |
| `/api/v1/public/health` | `GET` | `permitAll()` | `200` | `200` | `200` |
| `/api/v1/student/profile` | `GET` | `hasAnyRole("STUDENT","ADMIN")` | `403`* | `200` | `200` |
| `/api/v1/admin/dashboard` | `GET` | `hasRole("ADMIN")` | `403`* | `403` | `200` |

*\*Spring Security defaults to `403 Forbidden` when no custom `AuthenticationEntryPoint` is registered (see weakness #2 below).*

---

## 3. Token Expiry, Signature Validation & Refresh-Token Risks

- **Token Expiry (`exp`):** Short-lived access tokens (15 min here) limit the damage if a token is leaked, because JWTs are stateless and cannot easily be revoked before expiry.
- **Signature Validation:** `JwtService.validateAndParse()` verifies the HMAC signature using the server's secret key. Any tampered payload or header fails validation (`JwtException`), clearing the `SecurityContext`.
- **Refresh-Token Risks:**
  - Long-lived refresh tokens create a bigger theft window if stolen (e.g., from `localStorage` via XSS).
  - Mitigation: store refresh tokens in **`HttpOnly`, `Secure`, `SameSite` cookies**, rotate them on each use (**refresh token rotation**), and track/revoke them server-side on logout.

---

## 4. Security Review Checklist (Weaknesses & Missing Controls)

| # | Weakness / Missing Control | Risk | Recommended Fix |
| :--- | :--- | :--- | :--- |
| **1** | **Hardcoded JWT secret** in `JwtService` | Anyone reading source code can forge valid `ADMIN` tokens | Load from environment variable / Secrets Manager and rotate keys |
| **2** | **No custom `AuthenticationEntryPoint` (`401` vs `403`)** | Unauthenticated/invalid-token requests return `403` instead of standard `401 Unauthorized` | Register an `AuthenticationEntryPoint` returning JSON `401` |
| **3** | **In-memory test users** in `SecurityConfig` | Static credentials, no account locking or user management | Back `UserDetailsService` with a database table and hashed passwords |
| **4** | **No rate limiting / brute-force protection** on `/api/v1/auth/login` | Attackers can guess passwords indefinitely | Add rate limiting (e.g., Bucket4j / API gateway) and account lockout |
| **5** | **No token revocation / logout strategy** | Compromised access tokens remain valid until `exp` | Keep access tokens short-lived + maintain a revocation list / refresh-token store |
| **6** | **No CORS / security headers / HTTPS enforcement** | Missing browser protections (`CSP`, `HSTS`, allowed origins) | Configure `cors(...)`, security headers, and terminate TLS in production |

---

## 5. How to Run & Test

```powershell
# Run automated security flow tests
mvn test

# Start the application
mvn spring-boot:run
```

### Quick `curl` Test Evidence
```powershell
# 1. Public endpoint
curl http://localhost:8080/api/v1/public/health

# 2. Login as student1 (test credentials)
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\":\"student1\",\"password\":\"pass123\"}"

# 3. Call protected endpoint with Bearer token
curl http://localhost:8080/api/v1/student/profile -H "Authorization: Bearer <TOKEN>"
```
