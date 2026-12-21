# Silicon Vault

A full-stack PC hardware storefront project built with Spring Boot MVC, Thymeleaf, and H2.

## Demo

<img src="https://github.com/user-attachments/assets/11590ec6-0e22-494f-ada8-e08a7c9ffcd0" alt="Silicon Vault storefront walkthrough" width="800" />

Walkthrough: browse → basket → register and sign in (guest basket merges) → checkout → order history → log out.

## Implemented Features

### Accounts and security
- Customer registration with BCrypt password hashing
- Customer sign-in and session-based logout
- Temporary login lockout after repeated failed attempts
- Route protection for checkout and profile (interceptor), with return to checkout after sign-in

### Basket and checkout
- Session-based shopping basket with quantity updates and subtotal (separate baskets per user within a browser session)
- Guest basket merges into the user's basket at sign-in
- Transactional checkout with stock validation and price snapshots
- Customer profile and order history

### Storefront
- Product browsing, product-name search and category filtering
- Product detail pages with generic category illustrations
- Product-page quantity selector with a live total preview, dismissible basket messages, and a basket item count in the navigation
- Landing page, shared navigation, and responsive layout and styling

## Tech Stack
- **Backend:** Java, Spring Boot (Web, Data JPA, Validation), BCrypt
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript
- **Database:** H2 (file-backed relational database)
- **Testing:** JUnit, MockMVC

## Running the Application
Java 21 or later is required.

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
If the products table is empty, the application seeds an initial catalog.
If the products already exist, the seeder skips the catalog to avoid duplication.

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

![Application architecture](docs/diagrams/architecture.png)

Spring MVC handles browser requests and uses Thymeleaf to render pages.
The application separates responsibilities across these packages:

- `controller` — Request handling, form binding and validation, and session-based basket handling
- `service` — Business logic, password hashing, login lockouts, and transactional checkout
- `repository` — Spring Data JPA interfaces and queries used by controllers and services
- `model` / `dto` — JPA entities and classes for forms, basket state, and login results
- `configuration` — Route protection, security beans, and catalog seeding

The diagram is a high-level, simplified view of the main request flow. Controllers
pass page data to Thymeleaf templates, and Spring MVC renders the HTML sent to
the browser. For protected routes (checkout and profile), `AuthInterceptor` runs
before the controller to check for a signed-in user. `model / dto` and
`configuration` are shown separately because they support several parts of the
application rather than sitting in the request path.

The HTTP session holds baskets for guests and signed-in users, along with the
user ID when signed in. At sign-in, guest basket items merge into the user's
basket.

## Database

![Database entity relationship diagram](docs/diagrams/erd.png)

The editable diagram source (`docs/diagrams/siliconvault-db.erd.json`) was created with the [ERD Editor](https://marketplace.visualstudio.com/items?itemName=dineug.vuerd-vscode) VS Code extension.

The ERD represents the following database relationships:

- **`users` to `orders`:** A user can place multiple orders, while each order belongs to one user.
- **`orders` to `order_items`:** An order can contain multiple order items, and each order item belongs to a specific order.
- **`categories` to `products`:** A category can contain many products, while each product belongs to one category.
- **`products` to `order_items`:** A product can appear in multiple orders. Each order item references one product.

Notable details:

- `users.password_hash` stores the BCrypt hash, and `failed_attempts` and `lock_until` support the temporary login lockout.
- `order_items.unit_price_at_purchase` keeps the price paid, even if the product price changes later.
- The foreign keys are `orders.user_id`, `order_items.order_id`, `order_items.product_id`, and `products.category_id`.

The application uses a file-based H2 database. Hibernate creates or updates the schema from the JPA entities. `CatalogDataSeeder` is a `CommandLineRunner` that seeds the catalog at startup if the products table is empty.

While the application is running, the H2 console is available at `http://localhost:8080/h2-console`. Use the JDBC URL `jdbc:h2:file:./data/siliconvault`, the user `sa`, and a blank password.

## Design Notes

Trade-offs made to keep the project small and self-contained:

- **Authentication:** A custom `AuthInterceptor` and session-based sign-in; no Spring Security filter chain, role based auth, or CSRF protection.
- **Baskets:** Held in the HTTP session rather than the database, so they expire with the session.
- **Database:** An embedded H2 file for zero-setup local runs, rather than an external database server.
- **Checkout:** Records the order and updates stock, with no payment gateway.

## Credits

- Generic hardware category images generated with [Google Gemini](https://gemini.google.com/).
