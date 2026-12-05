# UC17 - Spring Boot REST API & Spring Data JPA

## Overview

Modernized the Quantity Measurement Application into a Spring Boot REST service backed by Spring Data JPA / Hibernate and MySQL, reusing all existing UC1–UC16 domain and service logic without deleting legacy console or JDBC components.

## Key Additions

- **Spring Boot Entry Point:** `QuantityMeasurementAppApplication` (`@SpringBootApplication`, port `8081`).
- **REST API (`QuantityMeasurementRestController`):** Exposes `/api/v1/quantities` endpoints for `convert`, `compare`, `add`, `subtract`, `divide`, `history`, `history/operation/{operation}`, `history/type/{measurementType}`, `history/errored`, and `history/count`.
- **Request & Response DTOs:** Jakarta Bean Validation (`@NotNull`, `@NotBlank`, `@Valid`) on request DTOs and consistent `ApiResponseDTO` / `ErrorResponseDTO` responses.
- **Global Exception Handling:** `GlobalExceptionHandler` (`@RestControllerAdvice`) maps validation errors, malformed JSON, domain errors (`QuantityMeasurementException`, `IllegalArgumentException`), and database/unexpected errors to structured HTTP `400` / `500` responses.
- **JPA Persistence Layer:**
  - Entities: `QuantityMeasurementEntity`, `QuantityMeasurementHistoryEntity`.
  - Spring Data JPA Repositories: `QuantityMeasurementJpaRepository`, `QuantityMeasurementHistoryJpaRepository`.
  - Adapter: `QuantityMeasurementJpaRepositoryAdapter` (`@Repository`, `@Transactional`) bridging `IQuantityMeasurementRepository` to Spring Data JPA.
- **Observability & Docs:** Spring Boot Actuator (`health`, `info`, `metrics`) and SpringDoc OpenAPI / Swagger UI (`/swagger-ui.html`, `/v3/api-docs`).
- **Environment Security & Test Isolation:** Runtime MySQL password loaded via `${DB_PASSWORD}` in `src/main/resources/application.properties`; automated tests isolated on H2 via `src/test/resources/application.properties`.

## Verification

- Request DTO validation tests (`QuantityRequestDTOTest`, `ConversionRequestDTOTest`, `ArithmeticRequestDTOTest`, `ComparisonRequestDTOTest`)
- JPA slice tests (`QuantityMeasurementJpaRepositoryAdapterTest`)
- Persistence, failure-recording & rollback integration tests (`QuantityMeasurementJpaPersistenceIntegrationTest`)
- Full REST, Actuator & OpenAPI MockMvc tests (`QuantityMeasurementRestControllerTest`)
- Complete UC1–UC17 regression suite via `mvn clean test` (429 tests passing)
