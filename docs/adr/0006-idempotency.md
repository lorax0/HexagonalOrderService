# 6. Idempotent order placement

Status: accepted

## Context

If a client sends an order and the connection drops before the response arrives, it doesn't
know whether the order was placed. Retrying would place a second order and reserve the stock
twice.

## Decision

`POST /api/orders` accepts an optional `Idempotency-Key` header. The key is stored in the
`idempotency_keys` table together with a SHA-256 hash of the request and the id of the order,
in the same transaction as the order itself.

- Same key, same request: the stored order is returned and nothing else happens.
- Same key, different request: 422.
- If placing the order fails (e.g. not enough stock), the transaction is rolled back and the
  key can be used again.
- Two requests with the same key at the same time: the primary key on `idempotency_key`
  lets only one insert succeed. The other transaction is rolled back, including its stock
  reservation, and returns the order of the first one.

## Consequences

- A retried request returns the current state of the order, which may have changed since
  (e.g. it was paid in the meantime).
- Keys are never deleted. A real shop would remove them after some time, for example with a
  scheduled job deleting keys older than 24 hours.
