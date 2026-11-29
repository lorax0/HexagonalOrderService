# 5. Database and profiles

Status: accepted

## Context

The app should start without any setup, but it should also run on a real database, and
it's useful to show an adapter that doesn't use a database at all.

## Decision

- The schema is created by Flyway migrations; Hibernate only validates it.
- Profiles:
  - `h2` (default) - in-memory H2 in PostgreSQL mode, the same migrations,
  - `postgres` - used by Docker Compose,
  - `in-memory` - in-memory adapters, JDBC, JPA and Flyway auto-configuration is excluded.
- Persistence and API tests run on all three profiles, PostgreSQL in Testcontainers.

## Consequences

- Constraints are also in the schema (`CHECK (stock >= 0)`, allowed statuses).
- Enums need an explicit `VARCHAR` type in the JPA mapping, because on H2 Hibernate would
  use a native enum type that doesn't match the migration.
- Migrations that are already released must not be changed, only new ones added.
