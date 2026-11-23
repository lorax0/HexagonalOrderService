# Hexagonal Order Service

[![pipeline](https://gitlab.com/lorax0/hexagonal-order-service/badges/main/pipeline.svg)](https://gitlab.com/lorax0/hexagonal-order-service/-/pipelines)
[![coverage](https://gitlab.com/lorax0/hexagonal-order-service/badges/main/coverage.svg)](https://gitlab.com/lorax0/hexagonal-order-service/-/pipelines)
![java](https://img.shields.io/badge/java-21-blue)
![spring boot](https://img.shields.io/badge/spring%20boot-4.1-6db33f)
[![license](https://img.shields.io/badge/license-MIT-green)](https://gitlab.com/lorax0/hexagonal-order-service/-/blob/main/LICENSE)

A small REST service for placing shop orders and quoting delivery costs, built with
**hexagonal architecture (ports & adapters)** on Spring Boot. The domain and application
layers are plain Java with no framework imports. Spring, JPA and HTTP live only in adapters,
and [ArchUnit](https://www.archunit.org/) tests enforce that.

The business logic is deliberately small. The project is about structure: how the
dependencies point, how a persistence adapter can be swapped without touching the core, and
how errors leave the API.

## Features

- Place an order, read one order, list all orders (newest first).
- Delivery quote: courier 15.00, parcel locker 10.00, free from a 200.00 subtotal.
- Two interchangeable persistence adapters, chosen by Spring profile:
  JPA + H2 (`h2`, default) and in-memory (`in-memory`).
- Every error is an [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) `application/problem+json`
  response, with a per-field list for validation errors.
- Money is `BigDecimal` with a fixed scale of 2 end to end.

## Architecture

```mermaid
flowchart LR
    client([HTTP client])

    subgraph in [Inbound adapter]
        web[adapter.in.web<br/>controllers, DTOs,<br/>ApiExceptionHandler]
    end

    subgraph core [Core: no Spring, no Jakarta]
        portsIn[[application.port.in<br/>use cases]]
        services[application.service]
        portsOut[[application.port.out<br/>OrderRepository]]
        domain[domain<br/>Order, OrderItem,<br/>DeliveryCostPolicy]
    end

    subgraph out [Outbound adapters]
        jpa[adapter.out.persistence.jpa<br/>profile h2]
        mem[adapter.out.persistence.inmemory<br/>profile in-memory]
    end

    config[configuration<br/>wires services as beans]

    client --> web --> portsIn
    services -. implements .-> portsIn
    services --> domain
    services --> portsOut
    jpa -. implements .-> portsOut
    mem -. implements .-> portsOut
    config --> services
```

| Package                            | Role                                                                     |
|------------------------------------|--------------------------------------------------------------------------|
| `domain.model`, `domain.policy`    | Entities, value objects and the delivery pricing rule. Validate themselves. |
| `application.port.in` / `.out`     | Use-case interfaces (driving) and the repository port (driven).          |
| `application.service`              | Use-case implementations. Plain classes, no annotations.                 |
| `adapter.in.web`                   | REST controllers, request/response records, Bean Validation, error mapping. |
| `adapter.out.persistence.*`        | JPA entities + Spring Data, or a `ConcurrentHashMap`.                    |
| `configuration`                    | The only place that knows about both the core and Spring.                |

Rules checked by [`HexagonalArchitectureTest`](src/test/java/com/franciszek/shop/HexagonalArchitectureTest.java):

- layers follow the onion model: adapters → application → domain, never the other way;
- `domain` and `application` do not depend on `org.springframework..` or `jakarta..`;
- inbound adapters talk only to input ports, never to services or output ports.

## Running

Requires JDK 21. The Gradle wrapper downloads everything else.

```bash
./gradlew bootRun                                             # JPA + H2 on :8081
./gradlew bootRun --args='--spring.profiles.active=in-memory'  # in-memory adapter
```

The H2 console is at <http://localhost:8081/h2-console> (JDBC URL is printed at startup).
[`requests.http`](requests.http) has ready-made requests for IntelliJ's HTTP client.

## API

| Method | Path                 | Description                        | Success |
|--------|----------------------|------------------------------------|---------|
| POST   | `/api/orders`        | Place an order                     | 201 + `Location` |
| GET    | `/api/orders/{id}`   | Get one order                      | 200     |
| GET    | `/api/orders`        | List orders, newest first          | 200     |
| POST   | `/api/delivery-cost` | Quote delivery without ordering    | 200     |

### Place an order

```bash
curl -i localhost:8081/api/orders -H 'Content-Type: application/json' -d '{
  "customerName": "John Smith",
  "deliveryMethod": "PARCEL_LOCKER",
  "items": [
    { "productName": "Bread", "quantity": 2, "unitPrice": 5.50 },
    { "productName": "Milk", "quantity": 1, "unitPrice": 3.99 }
  ]
}'
```

```http
HTTP/1.1 201
Location: /api/orders/fa3d236e-2eed-423a-9753-8ccbc643511f
Content-Type: application/json
```

```json
{
  "id": "fa3d236e-2eed-423a-9753-8ccbc643511f",
  "customerName": "John Smith",
  "items": [
    { "productName": "Bread", "quantity": 2, "unitPrice": 5.50, "totalPrice": 11.00 },
    { "productName": "Milk", "quantity": 1, "unitPrice": 3.99, "totalPrice": 3.99 }
  ],
  "subtotalPrice": 14.99,
  "deliveryMethod": "PARCEL_LOCKER",
  "deliveryCost": 10.00,
  "totalPrice": 24.99,
  "createdAt": "2026-11-29T18:44:14.704013580Z"
}
```

### Delivery quote

```bash
curl localhost:8081/api/delivery-cost -H 'Content-Type: application/json' -d '{
  "deliveryMethod": "COURIER",
  "items": [{ "productName": "Bread", "quantity": 40, "unitPrice": 5.50 }]
}'
# 0.00  (subtotal 220.00 is above the free delivery threshold)
```

### Errors

All errors use `Content-Type: application/problem+json`:

| Status | `title`                  | When                                                        |
|--------|--------------------------|-------------------------------------------------------------|
| 400    | `Validation failed`      | Bean Validation failed; `errors` lists every bad field      |
| 400    | `Malformed request body` | Invalid JSON, wrong type, or an unknown enum value          |
| 400    | `Invalid parameter`      | Path parameter is not a UUID                                |
| 404    | `Order not found`        | No order with this id                                       |
| 404, 405, 415 | HTTP reason phrase | Unknown path, wrong method, wrong content type            |
| 422    | `Invalid order`          | A domain rule was broken after request validation passed    |
| 500    | `Internal server error`  | Anything unexpected; logged, details are not exposed        |

```json
{
  "title": "Validation failed",
  "status": 400,
  "detail": "The request contains invalid data.",
  "instance": "/api/orders",
  "errors": [
    { "field": "customerName", "message": "Customer name is required." },
    { "field": "items[0].quantity", "message": "Quantity must be greater than zero." }
  ]
}
```

```json
{
  "title": "Malformed request body",
  "status": 400,
  "detail": "Invalid value for field 'deliveryMethod'. Allowed values: COURIER, PARCEL_LOCKER.",
  "instance": "/api/orders"
}
```

Validation happens twice on purpose. Bean Validation on the request records gives the
client a complete list of field errors. The domain constructors enforce the same invariants
again, so an invalid `Order` cannot exist, whatever adapter it came from.

## Tests

```bash
./gradlew check      # tests + ArchUnit + JaCoCo coverage gate (90% lines)
```

| Level          | What                                                                                   |
|----------------|----------------------------------------------------------------------------------------|
| Domain         | `Order`, `OrderItem`, `DeliveryCostPolicy`: invariants, money scale, free delivery threshold |
| Application    | Services with a fixed `Clock` and the in-memory adapter                                |
| Persistence    | One contract test (`OrderRepositoryContract`) run against **both** adapters            |
| Web            | `@WebMvcTest` with mocked ports for every error type                                   |
| End to end     | `@SpringBootTest` + MockMvc, run once per persistence profile                          |
| Architecture   | ArchUnit layer and dependency rules                                                    |

The HTML coverage report is generated at `build/reports/jacoco/test/html/index.html`.

## CI

[`.gitlab-ci.yml`](.gitlab-ci.yml) runs `./gradlew check bootJar` on every push and merge
request. It publishes JUnit results, the coverage percentage (badge above) and the jar as
artifacts. On merge requests a second job turns the JaCoCo report into Cobertura, so
GitLab shows line coverage in the diff.

## Tech stack

Java 21 · Spring Boot 4.1 (Web MVC, Data JPA, Validation) · H2 · JUnit 5 · AssertJ ·
Mockito · ArchUnit · JaCoCo · Gradle · GitLab CI

## License

[MIT](LICENSE)
