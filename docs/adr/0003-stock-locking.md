# 3. Transactions and stock locking

Status: accepted

## Context

Placing an order reads products, lowers their stock and saves the order. All of it has to
happen in one transaction, and two orders at the same time can't both get the last item.
The application layer can't use `@Transactional` (see [ADR 1](0001-hexagonal-architecture.md)).

## Decision

- `TransactionRunner` is an output port. The JPA adapter implements it with
  `TransactionTemplate`.
- Repositories have `findAllByIdForUpdate` / `findByIdForUpdate` which use
  `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`). Products are locked in id order to avoid
  deadlocks.
- The in-memory runner is just a lock and can't roll back, so services validate everything
  before the first write.

I chose pessimistic locking instead of optimistic (`@Version`), because stock of a popular
product is updated by many orders at once. With optimistic locking most of them would fail
and need a retry; with row locks they just wait a moment.

## Consequences

- A test sends 20 concurrent orders for 5 items and expects exactly 5 to succeed, on every
  profile. Without the lock it sells all 20.
- Transactions have to stay short, so there are no remote calls inside them.
