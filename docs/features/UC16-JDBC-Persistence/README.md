# UC16 - JDBC Persistence

## Overview

Introduced relational database persistence to the N-Tier Quantity Measurement Application using raw JDBC and HikariCP connection pooling, while keeping the existing `IQuantityMeasurementRepository` abstraction and UC15 cache repository intact.

## Key Components

- **`ApplicationConfig`** — Loads database URL, credentials (with `DB_PASSWORD` environment fallback), driver, pool settings, and repository type from `application.properties` / JVM system properties.
- **`ConnectionPool`** — Configures HikariCP and automatically executes `src/main/resources/db/schema.sql` idempotently (including metadata checks before creating indexes).
- **`QuantityMeasurementDatabaseRepository`** — Implements `IQuantityMeasurementRepository` using parameterized `PreparedStatement` queries (preventing SQL injection) and manual JDBC transactions (`setAutoCommit(false)` / `commit()` / `rollback()`) to keep `quantity_measurement_entity` and `quantity_measurement_history` consistent.
- **`DatabaseException`** — Dedicated unchecked exception wrapping SQL failures.

## Database Tables (`src/main/resources/db/schema.sql`)

1. `quantity_measurement_entity` — Measurement inputs, operation, results, error flags, and timestamps.
2. `quantity_measurement_history` — Audit trail linked via foreign key `fk_measurement_history` (`ON DELETE CASCADE`).

## Verification

- Unit & repository tests: `QuantityMeasurementDatabaseRepositoryTest` (H2 MySQL mode, including SQL injection defense).
- Integration tests: `QuantityMeasurementDatabaseIntegrationTest`.
