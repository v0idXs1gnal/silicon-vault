# Silicon Vault

Full-stack Spring Boot MVC storefront for PC hardware components.

This project is a work in progress. This README describes the current
direction and will evolve alongside the implementation.

## Implemented Features
- Basic landing page
- Product browsing
- Product-name search and category filtering
- Customer registration
- Customer sign-in and session-based logout
- Temporary login lockout after repeated failed attempts
- Product detail pages
- Generic category illustrations on product listings and detail pages
- Session-based shopping basket with quantity updates and subtotal (separate baskets per user within a browser session)
- Basket item count in the navigation
- Guest basket merges into the user's basket at sign-in
- Route protection for checkout and profile (interceptor)
- Transactional checkout with stock validation and price snapshots
- Customer profile and order history
- Shared navigation and return to checkout after sign-in
- Product-page quantity selector
- Dismissible basket messages on product pages

## Planned Features
- Responsive storefront layout and styling
- Additional product filters

## Tech Stack
- **Backend:** Java, Spring Boot (Web, Data JPA, Validation), BCrypt
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript
- **Database:** H2 (file-backed relational database)
- **Testing:** JUnit, MockMVC

## Running the Application

Start the application with the Maven wrapper:

```powershell
.\mvnw spring-boot:run
```

If you need to limit the application’s Java heap, you can run:

```powershell
.\mvnw spring-boot:run "-Dspring-boot.run.jvmArguments=-Xmx256m -Xms64m"
```

Visit `http://localhost:8080/` to browse the catalog.

The default H2 database is stored locally in `data/` and is not committed to Git.
When the products table is empty, the application seeds an initial catalog.
Once the products exist, the seeder skips the catalog to avoid duplicating them.

## Testing

JUnit integration tests cover checkout, stock rollback and purchase-price
snapshots. MockMVC tests check profile access, the empty-checkout redirect,
and catalog and product-detail image links. They also verify that the seeded
image files are served. These tests use in-memory H2 databases.

Run these tests with:

```powershell
$env:MAVEN_OPTS='-Xmx256m -Xms64m'; .\mvnw -B test '-Dtest=OrderServiceTest,ProfileControllerTest,OrderControllerTest,CatalogImageTest' '-DargLine=-Xmx256m -Xms64m'
```

## Architecture

The implemented architecture separates responsibilities across these layers:

- `controller` — HTTP routing, form validation binding, `HttpSession` basket state
- `service` — Business logic, password hashing, login lockout tracking, `@Transactional` checkout
- `repository` — Spring Data JPA interfaces and derived queries
- `model` / `dto` — JPA entities (`User`, `Product`, `Order`, `OrderItem`, `Category`) and form-backing DTOs
- `configuration` — Route authorization interceptors and security beans

## References
- Generic hardware category images generated with Gemini.