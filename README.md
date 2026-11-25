# Silicon Vault

Full-stack Spring Boot MVC storefront for PC hardware components.

## Tech Stack
- **Backend:** Java, Spring Boot (Web, Data JPA, Validation), BCrypt
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript
- **Database:** H2 (Relational)
- **Testing:** JUnit 5, MockMVC

## Architecture
- `controller` — HTTP routing, form validation binding, `HttpSession` basket state
- `service` — Business logic, password hashing, login lockout tracking, `@Transactional` checkout
- `repository` — Spring Data JPA interfaces and derived queries
- `model` / `dto` — JPA entities (`User`, `Product`, `Order`, `OrderItem`) and form-backing DTOs
- `configuration` — Route authorization interceptors and security beans