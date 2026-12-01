# E-Commerce Backend Platform

A Java 17 / Spring Boot REST API starter for product catalog, registration/login, shopping carts, and order checkout. It uses Spring Data JPA, MySQL, BCrypt password hashing, JWT authentication, role-based authorization, Docker Compose, and Swagger UI.

## Run with Docker

```bash
cp .env.example .env
docker compose up --build
```

API: <http://localhost:8080> · Swagger UI: <http://localhost:8080/swagger-ui.html>

The first registered account is a regular `USER`. For a real deployment, provision an administrator through a controlled process; do not make public registration grant `ADMIN` privileges. Set a strong `JWT_SECRET` (at least 32 characters) and non-default database credentials before deployment.

## Local development

Requires Java 17+, Maven 3.9+, and a MySQL 8 instance. Configure environment variables from `.env.example`, then:

```bash
mvn spring-boot:run
```

## API overview

- `POST /api/auth/register` — create a user account
- `POST /api/auth/login` — obtain a JWT
- `GET /api/products` and `GET /api/products/{id}` — public catalog reads
- `POST /api/products`, `PUT /api/products/{id}`, `DELETE /api/products/{id}` — `ADMIN`
- `GET /api/cart`, `POST /api/cart/items`, `DELETE /api/cart/items/{productId}` — authenticated cart
- `POST /api/orders/checkout`, `GET /api/orders`, `GET /api/orders/{id}` — authenticated orders (users can only access their own)

Send protected requests with `Authorization: Bearer <token>`. Example:

```bash
curl -X POST http://localhost:8080/api/auth/register \\
  -H 'Content-Type: application/json' \\
  -d '{"name":"Demo User","email":"demo@example.com","password":"ChangeThis123!"}'
```

Then use the returned token to add a cart item:

```bash
curl -X POST http://localhost:8080/api/cart/items \\
  -H 'Authorization: Bearer YOUR_TOKEN' -H 'Content-Type: application/json' \\
  -d '{"productId":1,"quantity":2}'
```

## Notes

- Checkout runs transactionally, validates product availability, decrements stock, and creates a snapshot of item names/prices.
- Hibernate schema generation defaults to `update` for this starter. Use versioned migrations (Flyway/Liquibase) and `validate` for production.
- Configure HTTPS, rate limiting, secret management, CORS allowlists, monitoring, and robust integration tests before production use.
- Performance depends on environment and workload; no specific response-time improvement is claimed by this starter.

## License

MIT.
