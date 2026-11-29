# 2. Error handling and validation

Status: accepted

## Context

By default Spring returns errors in a few different formats depending on where they come
from. Clients also need to know every invalid field at once, not one at a time.

## Decision

All errors are returned as RFC 9457 problem details (`application/problem+json`).
`ApiExceptionHandler` extends `ResponseEntityExceptionHandler`, so Spring's own errors
(404 for unknown paths, 405, 415) use the same format. Where it helps, the response has
extra fields, e.g. `errors` for validation or `requested` and `available` for missing stock.
Unexpected exceptions are logged and the client gets a generic 500.

Input is validated twice:

- request DTOs use Bean Validation, which gives the full list of invalid fields (400),
- domain objects check their own invariants in constructors and throw
  `DomainValidationException` (422).

## Consequences

- One error format, described in the OpenAPI spec.
- Some rules are written in two places. The domain is the source of truth, the DTO
  annotations are there for better error messages.
