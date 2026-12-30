# 📝 Day 34 Notes: AI Integration (Spring Boot CRUD Review)

Simple `Product` CRUD module generated from a single prompt, reviewed against the **REST + validation checklist**, with **7 issues found and fixed**.

---

## 📁 Files
- [pom.xml](pom.xml) — `web`, `data-jpa`, `validation`, `h2`
- [Product.java](src/main/java/com/hcl/day34/entity/Product.java)
- [ProductRequest.java](src/main/java/com/hcl/day34/dto/ProductRequest.java) & [ProductResponse.java](src/main/java/com/hcl/day34/dto/ProductResponse.java)
- [ProductRepository.java](src/main/java/com/hcl/day34/repository/ProductRepository.java)
- [ProductService.java](src/main/java/com/hcl/day34/service/ProductService.java)
- [ProductController.java](src/main/java/com/hcl/day34/controller/ProductController.java)

---

## 🔍 Unreviewed AI Draft vs Fixed Code (7 Issues Logged)

| # | Category | Issue in AI Draft | Fix Applied |
| :--- | :--- | :--- | :--- |
| **1** | **Entities exposed** | Controller returned & accepted JPA `Product` entity directly | Introduced `ProductRequest` & `ProductResponse` DTO records |
| **2** | **Wrong status codes** | `POST` and `DELETE` returned `200 OK` | `POST` returns `201 Created` + `Location`; `DELETE` returns `204 No Content` / `404` |
| **3** | **Verbs in URLs** | Used `/createProduct`, `/getAllProducts`, `/deleteProduct/{id}` | Standardized to `/api/v1/products` and `/api/v1/products/{id}` |
| **4** | **Missing validation** | No `@Valid`, `@NotBlank`, or `@Positive` annotations | Added Bean Validation on `ProductRequest` and `@Valid` on controller methods |
| **5** | **Field injection** | Used `@Autowired private ProductRepository repo;` | Switched to constructor injection with `private final` fields |
| **6** | **No pagination** | `GET` returned unbounded `List<Product>` | Switched to `Pageable` returning `Page<ProductResponse>` |
| **7** | **Missing `@Transactional`** | Service methods ran without transaction boundaries | Added `@Transactional(readOnly = true)` on reads and `@Transactional` on writes |

---

## ▶️ Run Locally

```powershell
cd e:\HCL_Training\Daily_Task\Day_34
mvn spring-boot:run
```
