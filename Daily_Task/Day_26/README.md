# 📝 Day 26 Notes: Spring Boot Fundamentals

A simple, easily revisable guide covering **Spring Boot starters**, **auto-configuration**, **`application.yml`**, **`@ConfigurationProperties`**, **`dev`/`prod` profiles**, **Actuator**, and **DevTools**.

---

## 📁 Files
- [pom.xml](pom.xml) — `spring-boot-starter-web`, `spring-boot-starter-actuator`, `spring-boot-devtools`
- [Day26Application.java](src/main/java/com/hcl/day26/Day26Application.java) — `@SpringBootApplication` + `@EnableConfigurationProperties`
- [AppInfoProperties.java](src/main/java/com/hcl/day26/config/AppInfoProperties.java) — `@ConfigurationProperties(prefix = "app.info")` (3 externalized settings)
- [InfoController.java](src/main/java/com/hcl/day26/controller/InfoController.java) — `GET /api/info`
- [application.yml](src/main/resources/application.yml), [application-dev.yml](src/main/resources/application-dev.yml), [application-prod.yml](src/main/resources/application-prod.yml)

---

## ⚡ Quick Cheat Sheet

| Concept | Key Point |
| :--- | :--- |
| **Starters** | Curated dependency bundles (`spring-boot-starter-web` = Tomcat + Spring MVC + Jackson). |
| **Auto-Configuration** | `@SpringBootApplication` enables `@EnableAutoConfiguration`, which creates conditional beans (`@ConditionalOnClass`, `@ConditionalOnMissingBean`). |
| **`@ConfigurationProperties`** | Type-safe binding of `app.info.*` YAML/properties into a Java `record` or POJO. |
| **Profiles (`dev` / `prod`)** | `application-{profile}.yml` overrides base `application.yml` (`--spring.profiles.active=prod`). |
| **Actuator** | `/actuator/health`, `/actuator/info`, `/actuator/conditions` (auto-config report). |
| **DevTools** | Automatic restart on classpath changes during development. |

---

## ▶️ How to Run & Verify

### 1. Run with `dev` profile (default, port `8081`)
```powershell
mvn spring-boot:run
# Visit: http://localhost:8081/api/info
# Actuator: http://localhost:8081/actuator/health
```

### 2. Switch to `prod` profile (port `8082`)
```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=prod"
# Visit: http://localhost:8082/api/info
```

### 3. View Auto-Configuration Report (`--debug`)
```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--debug"
```
Look for **CONDITIONS EVALUATION REPORT** (`Positive matches` vs `Negative matches`) in the console, or visit `/actuator/conditions`.
