# Assignment 9: Logging and Monitoring

Simple Spring Boot `3.2.5` project demonstrating **SLF4J logging**, **appropriate log levels**, **MDC correlation IDs (`X-Correlation-ID`)**, **sanitized logs**, and a **production monitoring checklist**.

---

## 📁 Files
- [pom.xml](pom.xml) — `web`, `validation`, `actuator`
- [application.yml](src/main/resources/application.yml) — Console pattern including `[%X{correlationId:-none}]` + Actuator endpoints (`health`, `info`, `metrics`)
- [Assignment9Application.java](src/main/java/com/hcl/assignment9/Assignment9Application.java) — `INFO` startup logs
- [CorrelationIdFilter.java](src/main/java/com/hcl/assignment9/filter/CorrelationIdFilter.java) — Adds/propagates `X-Correlation-ID` via SLF4J `MDC`
- [AuthLoggingController.java](src/main/java/com/hcl/assignment9/controller/AuthLoggingController.java) — `INFO` normal flow, `WARN` validation failure, `ERROR` service failure (sanitized)

---

## 1. Log Level Mapping
| Event | Level | Reason |
| :--- | :--- | :--- |
| Application startup / ready | **`INFO`** | Normal lifecycle milestone |
| Validation failure (blank field) | **`WARN`** | Client/input issue, app itself is healthy |
| Downstream service failure | **`ERROR`** | Requires investigation / alerting |

---

## 2. Log Sanitization Review
| Unsafe Log (Avoid) | Sanitized Log (Used) |
| :--- | :--- |
| `log.info("Login: {}", request)` *(prints password & token!)* | `log.info("Login request received for userId={} (credentials redacted)", maskUser(request.username()))` |
| `Authorization: Bearer eyJhbG...` | Omitted from logs completely |
| Full email / phone / address | Masked identifier (`aa***`) |

---

## 3. Sample Sanitized Log Extract
```text
2026-12-30 09:05:10.112 INFO  [none]     c.h.a.Assignment9Application - Starting Assignment 9 Logging & Monitoring service...
2026-12-30 09:05:12.487 INFO  [none]     c.h.a.Assignment9Application - Application startup completed successfully and is ready to accept requests.
2026-12-30 09:06:01.203 INFO  [a1b2c3d4] c.h.a.c.AuthLoggingController - Login request received for userId=aa*** (credentials redacted)
2026-12-30 09:06:01.209 INFO  [a1b2c3d4] c.h.a.c.AuthLoggingController - Login succeeded for userId=aa***
2026-12-30 09:06:15.441 WARN  [f9e8d7c6] c.h.a.c.AuthLoggingController - Validation failure on login request: invalid field 'password'
2026-12-30 09:06:30.892 INFO  [9876abcd] c.h.a.c.AuthLoggingController - Login request received for userId=fa*** (credentials redacted)
2026-12-30 09:06:30.893 ERROR [9876abcd] c.h.a.c.AuthLoggingController - Authentication service failure for userId=fa***: downstream user store unavailable
```

---

## 4. Production Monitoring Checklist

| Category | What to Monitor | Tool / Endpoint |
| :--- | :--- | :--- |
| **Availability** | Uptime %, health checks, readiness/liveness probes, DB connectivity | `/actuator/health`, Uptime probe |
| **Latency** | p50 / p95 / p99 response time per endpoint, slow DB queries | `/actuator/metrics/http.server.requests` |
| **Errors** | 4xx/5xx error rate, spike in `ERROR` logs, unhandled exceptions | Log aggregation (ELK / Loki), alerts |
| **Resource Use** | CPU %, JVM heap used/max, GC pause time, thread pool & DB connection pool | `/actuator/metrics/jvm.memory.used`, Prometheus + Grafana |

---

## ▶️ How to Run & Test

```powershell
cd e:\HCL_Training\Assignments\Assignment_9
mvn spring-boot:run
```

```powershell
# Normal login (INFO)
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -H "X-Correlation-ID: a1b2c3d4" -d "{\"username\":\"aarav\",\"password\":\"test123\"}"

# Validation failure (WARN)
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\":\"aarav\",\"password\":\"\"}"

# Service failure (ERROR)
curl -X POST http://localhost:8080/api/v1/auth/login -H "Content-Type: application/json" -d "{\"username\":\"fail\",\"password\":\"test123\"}"
```
