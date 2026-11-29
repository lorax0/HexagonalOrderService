# 4. Domain events

Status: accepted

## Context

Other parts of a shop (emails, invoices, the warehouse) need to know when an order changes,
but the order code shouldn't call them directly. They also shouldn't be notified about
changes that were rolled back.

## Decision

`OrderEvent` is a sealed interface with `OrderPlaced`, `OrderPaid`, `OrderShipped` and
`OrderCancelled`. Services publish events through the `OrderEventPublisher` port after the
transaction is committed. For now the only adapter writes them to the log.

## Consequences

- Rolled back changes never produce events.
- If the app crashes right after the commit, the event is lost. With a real message broker
  this should be replaced by a transactional outbox; the port can stay the same.
