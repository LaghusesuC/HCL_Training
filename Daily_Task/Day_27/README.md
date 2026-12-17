# 📝 Day 27 Notes: REST Design Principles

A simple, easily revisable guide covering **HTTP methods**, **status codes**, **resource naming**, **idempotency & statelessness**, a **School Library API design**, **10 bad-endpoint fixes**, and the **Payroll Project API design table**.

---

## ⚡ Quick Cheat Sheet

### 1. HTTP Methods (Safe & Idempotent)
| Method | Purpose | Safe? | Idempotent? | Typical Status |
| :--- | :--- | :---: | :---: | :--- |
| **`GET`** | Read resource(s) | Yes | Yes | `200 OK`, `404 Not Found` |
| **`POST`** | Create resource | No | No | `201 Created`, `400`/`422` |
| **`PUT`** | Full replace | No | Yes | `200 OK`, `204 No Content` |
| **`PATCH`** | Partial update | No | No* | `200 OK`, `400`/`422` |
| **`DELETE`** | Remove resource | No | Yes | `204 No Content`, `404 Not Found` |

### 2. Essential Status Codes
- `200 OK` (success) | `201 Created` (new resource + `Location` header) | `204 No Content` (success, empty body)
- `400 Bad Request` (malformed JSON/syntax) | `401 Unauthorized` (not authenticated) | `403 Forbidden` (no permission)
- `404 Not Found` (missing resource) | `409 Conflict` (duplicate/locked state) | `422 Unprocessable Entity` (validation failed)
- `500 Internal Server Error` (unhandled server failure)

### 3. Naming, Statelessness & HATEOAS
- Use **plural nouns** (`/api/v1/books`), **lowercase + hyphens** (`/payroll-runs`), and **nesting** for sub-resources (`/members/{id}/loans`).
- **Stateless:** Every request carries its own auth (e.g., JWT) — no server-side session state.
- **HATEOAS:** Optionally include `_links` in responses so clients discover next actions dynamically.

---

## 📚 Part 1: School Library REST API Design (`/api/v1`)

| Resource | Method | URL | Request Body | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| **Books** | `GET` | `/api/v1/books?author=...&page=0` | — | `200` |
| **Book** | `GET` | `/api/v1/books/{id}` | — | `200`, `404` |
| **Book** | `POST` | `/api/v1/books` | `{title, isbn, copies}` | `201`, `400`, `409` |
| **Book** | `PATCH` | `/api/v1/books/{id}` | `{copies}` | `200`, `404`, `422` |
| **Book** | `DELETE` | `/api/v1/books/{id}` | — | `204`, `404`, `409` |
| **Members** | `POST` | `/api/v1/members` | `{name, email}` | `201`, `409` |
| **Loans** | `POST` | `/api/v1/members/{id}/loans` | `{bookId, dueDate}` | `201`, `404`, `409` |
| **Loan Return** | `PATCH` | `/api/v1/loans/{loanId}` | `{status: "RETURNED"}` | `200`, `404` |

---

## 🔧 Part 2: 10 Badly Designed Endpoints & Fixes

| # | Bad Endpoint | Why It's Bad | Fixed Endpoint |
| :--- | :--- | :--- | :--- |
| **1** | `GET /deleteBook?id=5` | `GET` must be safe; verb in URL | `DELETE /api/v1/books/5` |
| **2** | `POST /getAllBooks` | `POST` used for read; verb in URL | `GET /api/v1/books` |
| **3** | `GET /book/5` | Singular noun; no version | `GET /api/v1/books/5` |
| **4** | `POST /createNewMember` | Verb (`createNew`) in URL | `POST /api/v1/members` |
| **5** | `PUT /books/5/updateTitle` | Verb in URL; partial update should be `PATCH` | `PATCH /api/v1/books/5` |
| **6** | `POST /books/5/borrowBook` | Verb in URL; borrowing creates a `loan` resource | `POST /api/v1/members/{id}/loans` |
| **7** | `GET /books_by_author` | Underscores + action phrasing | `GET /api/v1/books?author=...` |
| **8** | `DELETE /members?name=Aarav` | Deleting by non-unique query param | `DELETE /api/v1/members/{id}` |
| **9** | `POST /returnBook/12` | Action verb; updating loan status | `PATCH /api/v1/loans/12` |
| **10** | `GET /api/v1/books/5` returning `200 {error: "Not found"}` | Masking `404` inside `200 OK` | Return `404 Not Found` |

---

## 💼 Part 3: Payroll Management System (`Project/`) API Design Table

| Resource | Method | URL | Request | Response | Status Codes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Auth** | `POST` | `/api/v1/auth/login` | `{username, password}` | `{token, role}` | `200`, `401` |
| **Employees** | `GET` | `/api/v1/employees` | — | `List<EmployeeResponse>` | `200`, `401` |
| **Employee** | `POST` | `/api/v1/employees` | `EmployeeRequest` | `EmployeeResponse` | `201`, `400`, `409` |
| **Employee** | `PUT` | `/api/v1/employees/{id}` | `EmployeeRequest` | `EmployeeResponse` | `200`, `404`, `422` |
| **Attendance** | `POST` | `/api/v1/attendance` | `AttendanceRequest` | `AttendanceResponse` | `201`, `400`, `404` |
| **Payroll Runs** | `POST` | `/api/v1/payroll-runs` | `{payrollMonth}` | `PayrollRunResponse` | `201`, `409` (if locked) |
| **Payroll Lock** | `PATCH` | `/api/v1/payroll-runs/{id}/lock` | — | `PayrollRunResponse` | `200`, `404`, `409` |
| **Payslips** | `GET` | `/api/v1/payslips/me` | — | `List<PayrollEntryResponse>` | `200`, `401` |
| **Payslip PDF** | `GET` | `/api/v1/payslips/{id}/pdf` | — | `application/pdf` (`byte[]`) | `200`, `403`, `404` |
| **Reports** | `GET` | `/api/v1/reports/departments?month=YYYY-MM` | — | `List<DepartmentReportDto>` | `200`, `403` |
