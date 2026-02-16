# Film Categorization System

Backend application built with Spring Boot for registering and
categorizing films, integrated with an external DigiKat API.\
The project follows DDD and Hexagonal Architecture (Ports & Adapters).
Business logic is separated from infrastructure and framework concerns.

------------------------------------------------------------------------

## Running the Application

### Docker Compose (recommended)

docker-compose up -d

Application: http://localhost:8080

Swagger UI: http://localhost:8080/swagger-ui.html

Health check: curl http://localhost:8080/actuator/health

------------------------------------------------------------------------

### Local run

Requirements: - Java 21 - PostgreSQL

Build and start:

./mvnw clean install ./mvnw spring-boot:run

Default database connection:
jdbc:postgresql://localhost:5433/filmcatalog

------------------------------------------------------------------------

## Architecture

The project is organized into four main layers:

-   domain -- business logic (no Spring dependencies)
-   application -- use cases and ports
-   api -- REST controllers
-   infrastructure / integration -- JPA, file storage, configuration,
    DigiKat integration

Dependencies are unidirectional: api → application → domain


------------------------------------------------------------------------

## Technology Stack

-   Java 21\
-   Spring Boot 3\
-   Spring Data JPA + PostgreSQL\
-   Liquibase\
-   Resilience4j / Spring Retry\
-   Spock + Testcontainers\
-   Docker / Docker Compose

------------------------------------------------------------------------

## API

Base path: /api/v1

Main endpoints:

-   POST /films -- register film (metadata + file)
-   GET /films -- list films
-   GET /films/{id} -- film details
-   PUT /films/{id} -- update film
-   DELETE /films/{id} -- delete film
-   POST /films/{id}/ranking -- recalculate ranking
-   POST /films/{id}/critic-score -- send critic score to DigiKat

Errors are returned in a consistent JSON format including traceId.

------------------------------------------------------------------------

## DigiKat Integration

Available modes:

-   mock (default)
-   real + retry (Spring Retry)
-   real + circuit breaker (Resilience4j)

Configuration via environment variables:

DIGIKAT_MODE=mock\|real\
DIGIKAT_FALLBACK_ENABLED=true\|false

If the external API is unavailable, the application can switch to
fallback mode and return deterministic mock data instead of failing.

------------------------------------------------------------------------


## Testing

The project includes:

-   domain unit tests (pure business logic)
-   use case tests (Spock)
-   integration tests (Testcontainers + PostgreSQL)

Minimum required coverage: 95% (JaCoCo).

------------------------------------------------------------------------

## Configuration

Key environment variables:

DATABASE_URL\
DATABASE_USERNAME\
DATABASE_PASSWORD\
DIGIKAT_MODE\
DIGIKAT_FALLBACK_ENABLED\
FILESTORAGE_PATH\
SERVER_PORT

Database schema changes are managed with Liquibase.

------------------------------------------------------------------------

## Monitoring

Available Actuator endpoints:

-   /actuator/health
-   /actuator/prometheus

