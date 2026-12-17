# Payroll Management System (`payroll-management`)

A Spring Boot (`4.2.0`, Java 17) REST API for managing employees, salary components, salary structures, and salary assignments backed by MySQL and Spring Data JPA.

---

## 🛠️ Tech Stack
- **Java:** 17
- **Spring Boot:** 4.2.0 (`webmvc`, `data-jpa`, `security`, `validation`, `actuator`)
- **Database:** MySQL (`mysql-connector-j`)
- **Build Tool:** Maven (`mvnw` / `mvn`)

---

## 📁 Project Structure (`payroll-management/`)

```text
payroll-management/
├── pom.xml
├── src/main/
│   ├── java/com/payroll/payroll_management/
│   │   ├── employee/          # EmployeeController, service, repository, entity, DTOs
│   │   ├── salary/            # SalaryComponentController, SalaryStructureController, SalaryAssignmentController
│   │   └── ...
│   └── resources/
│       └── application.properties
└── src/test/
```

---

## ⚙️ Configuration (`application.properties`)

Default settings (override via environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`):
- **Port:** `8080`
- **Database:** `jdbc:mysql://localhost:3306/payroll_db`
- **Actuator:** `/actuator/health`, `/actuator/info`

---

## ▶️ How to Run

From `Project/payroll-management/`:

```powershell
# Compile & run tests
.\mvnw.cmd test

# Run the application
.\mvnw.cmd spring-boot:run
```

---

## 🌐 Main Controllers
- `EmployeeController` — Employee CRUD & management
- `SalaryComponentController` — Earning & deduction components
- `SalaryStructureController` — Salary structure templates
- `SalaryAssignmentController` — Assigning structures to employees
