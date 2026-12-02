# Silicon Vault

Full-stack Spring Boot MVC storefront for PC hardware components.

This project is a work in progress. This README describes the current
direction and will evolve alongside the implementation.

## Planned Features
- Browse and search products
- Manage a shopping basket
- Create an account and sign in
- Complete checkout and view order history

## Tech Stack
- **Backend:** Java, Spring Boot (Web, Data JPA, Validation), BCrypt
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript
- **Database:** H2 (relational, intended to be file-backed)
- **Testing:** JUnit 5, MockMVC

## Architecture

The intended architecture separates responsibilities across these layers:

- `controller` — HTTP routing, form validation binding, `HttpSession` basket state
- `service` — Business logic, password hashing, login lockout tracking, `@Transactional` checkout
- `repository` — Spring Data JPA interfaces and derived queries
- `model` / `dto` — JPA entities (`User`, `Product`, `Order`, `OrderItem`) and form-backing DTOs
- `configuration` — Route authorization interceptors and security beans