# Hexagonal Order Service

[![pipeline](https://gitlab.com/lorax0/hexagonalorderservice/badges/main/pipeline.svg)](https://gitlab.com/lorax0/hexagonalorderservice/-/pipelines)
[![coverage](https://gitlab.com/lorax0/hexagonalorderservice/badges/main/coverage.svg)](https://gitlab.com/lorax0/hexagonalorderservice/-/pipelines)
[![license](https://img.shields.io/badge/license-MIT-green)](LICENSE)

REST API of a small shop, written in Java 21 and Spring Boot 4 using hexagonal architecture
(ports and adapters). There is a product catalog with stock, orders that reserve stock and go
through `PLACED -> PAID -> SHIPPED` (or `CANCELLED`), and delivery cost quotes.

The domain and application layers don't use Spring or JPA at all. Everything framework-related
sits in adapters, and ArchUnit tests check that it stays that way. The main design decisions
are described in [docs/adr](docs/adr).

## Running

```bash
docker compose up --build
```

This starts the service on port 8081 with PostgreSQL. Without Docker you need JDK 21:

```bash
./gradlew bootRun
```

By default the app uses an in-memory H2 database. Other profiles:

- `postgres` - PostgreSQL, configured with `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`
  (defaults: `jdbc:postgresql://localhost:5432/orders`, `orders` / `orders`),
- `in-memory` - no database at all, data is kept in maps.

```bash
./gradlew bootRun --args='--spring.profiles.active=in-memory'
```

On startup an empty catalog gets a few sample products, so the API can be tried right away.

Adding products and restocking requires the admin account (HTTP Basic). The credentials are
set with `SHOP_ADMIN_USERNAME` and `SHOP_ADMIN_PASSWORD`; the default `admin` / `admin` is only
meant for local runs. Everything else, including placing orders, is public.

Useful URLs:

- Swagger UI: http://localhost:8081/swagger-ui.html
- health check: http://localhost:8081/actuator/health
- H2 console (h2 profile): http://localhost:8081/h2-console, JDBC URL `jdbc:h2:mem:orders`

[http/shop-api.http](http/shop-api.http) contains example requests for the IntelliJ HTTP client.

## API

| Method | Path                         | Description                               |
|--------|------------------------------|-------------------------------------------|
| GET    | `/api/products`              | list products                             |
| GET    | `/api/products/{id}`         | get a product                             |
| POST   | `/api/products`              | add a product (admin)                     |
| POST   | `/api/products/{id}/restock` | add stock (admin)                         |
| POST   | `/api/orders`                | place an order                            |
| GET    | `/api/orders?page=0&size=20` | list orders, newest first                 |
| GET    | `/api/orders/{id}`           | get an order                              |
| POST   | `/api/orders/{id}/pay`       | mark as paid                              |
| POST   | `/api/orders/{id}/ship`      | mark as shipped (only paid orders)        |
| POST   | `/api/orders/{id}/cancel`    | cancel, stock is returned                 |
| POST   | `/api/delivery-cost`         | quote the delivery cost                   |

Placing an order:

```bash
curl -i localhost:8081/api/orders -H 'Content-Type: application/json' -d '{
  "customerName": "John Smith",
  "deliveryMethod": "PARCEL_LOCKER",
  "items": [
    { "productId": "51588a68-86df-4683-839d-c5f009248a59", "quantity": 2 },
    { "productId": "a25769d9-cea3-4897-9bbe-271f2990b3d1", "quantity": 1 }
  ]
}'
```

```json
{
  "id": "063bde85-165f-4c5a-adc8-b6f78ef55580",
  "customerName": "John Smith",
  "status": "PLACED",
  "items": [
    { "productId": "51588a68-86df-4683-839d-c5f009248a59", "productName": "Bread",
      "quantity": 2, "unitPrice": 5.50, "totalPrice": 11.00 },
    { "productId": "a25769d9-cea3-4897-9bbe-271f2990b3d1", "productName": "Milk 1 l",
      "quantity": 1, "unitPrice": 3.99, "totalPrice": 3.99 }
  ],
  "subtotalPrice": 14.99,
  "deliveryMethod": "PARCEL_LOCKER",
  "deliveryCost": 10.00,
  "totalPrice": 24.99,
  "createdAt": "2026-11-29T19:46:05.717683515Z"
}
```

Clients can send an `Idempotency-Key` header with any unique value. If the same request is
sent again with the same key (for example after a timeout), the API returns the order created
the first time instead of placing a second one. Using the key for a different request returns 422.

Names and prices are copied from the catalog when the order is placed. Delivery costs 15.00
by courier and 10.00 to a parcel locker, and is free for orders of 200.00 or more.

### Errors

Errors are returned as [problem details](https://www.rfc-editor.org/rfc/rfc9457)
(`application/problem+json`):

```json
{
  "title": "Insufficient stock",
  "status": 409,
  "detail": "Not enough stock for product a25769d9-cea3-4897-9bbe-271f2990b3d1: requested 100, available 49.",
  "instance": "/api/orders",
  "productId": "a25769d9-cea3-4897-9bbe-271f2990b3d1",
  "requested": 100,
  "available": 49
}
```

- 400 - invalid request; for validation errors there is an `errors` list with the fields,
- 401 / 403 - missing credentials or not an admin,
- 404 - unknown order or product,
- 409 - not enough stock, or a status change that isn't allowed (e.g. shipping an unpaid order),
- 422 - request passed validation but breaks a domain rule, or an idempotency key was reused,
- 500 - unexpected error, details are only logged.

## Project structure

```
src/main/java/com/franciszek/shop
├── domain           model, business rules, events
├── application
│   ├── port/in      use cases
│   ├── port/out     repositories, transactions, event publishing
│   └── service      use case implementations
├── adapter
│   ├── in/web       REST controllers
│   └── out          JPA, in-memory and event adapters
└── configuration    creates the services and wires them to the adapters
```

Transactions are also a port (`TransactionRunner`), so services don't need `@Transactional`.
Stock is protected with `SELECT ... FOR UPDATE`, which is checked by a test that sends 20
concurrent orders for 5 items. Database schema is managed by Flyway.

## Tests

```bash
./gradlew check     # tests, ArchUnit rules, formatting (Spotless), coverage >= 90%
./gradlew pitest    # mutation tests for domain and application
```

The persistence tests are written once and run against all three adapters (in-memory, H2,
PostgreSQL). The API tests also run on every profile. PostgreSQL tests use Testcontainers,
so they need Docker; without it they are skipped locally, but on CI they always run.

## CI

The GitLab pipeline builds the project and runs all tests (Docker-in-Docker for
Testcontainers), runs mutation tests and GitLab's SAST and secret detection, and builds a
Docker image. Images from `main` and from tags are pushed to the
[container registry](https://gitlab.com/lorax0/hexagonalorderservice/container_registry):

```bash
docker run -p 8081:8081 registry.gitlab.com/lorax0/hexagonalorderservice:latest
```

## License

[MIT](LICENSE)
