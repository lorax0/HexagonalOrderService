# 1. Hexagonal architecture

Status: accepted

## Context

The business logic (prices, stock, order statuses) should not depend on HTTP or on the
database. In a typical layered Spring app entities are JPA classes at the same time,
services are full of `@Transactional` and controllers sometimes use repositories directly.

## Decision

Ports and adapters:

- `domain` - records and classes with the business rules, plain Java,
- `application.port.in` - use case interfaces,
- `application.port.out` - what the application needs from outside (repositories,
  transactions, publishing events),
- `application.service` - use case implementations, they only use the ports,
- `adapter` - Spring MVC, JPA, in-memory storage, logging,
- `configuration` - creates the services and connects them with the adapters.

`HexagonalArchitectureTest` (ArchUnit) checks the dependencies on every build: no Spring or
Jakarta imports in `domain` and `application`, and controllers can only use input ports.

## Consequences

- Services can be tested with in-memory adapters, without starting Spring.
- A new database means a new adapter. All adapters must pass the same `PersistenceContract`.
- There is some mapping code between layers (request -> command, domain -> JPA entity).
- Transactions had to become a port as well, see [ADR 3](0003-stock-locking.md).
