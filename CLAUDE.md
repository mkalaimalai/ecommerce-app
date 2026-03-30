# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

### Backend (Java/Maven)

```bash
# Full build from repo root
mvn clean install

# Build a single service (skip others)
mvn clean install -pl services/product-service -am

# Run a specific service
mvn -pl services/product-service spring-boot:run

# Unit tests only (excludes *IntegrationTest, *ContractTest, *ApiTest)
mvn test

# Integration tests
mvn verify -Pintegration-tests

# Contract tests
mvn verify -Pcontract-tests

# API tests
mvn verify -Papi-tests

# Run tests for a single module
mvn test -pl services/product-service

# Run a single test class
mvn test -pl services/product-service -Dtest=ProductServiceTest
```

### Frontend (Next.js)

```bash
cd frontend/ecommerce-frontend
npm install
npm run dev      # dev server on localhost:3000
npm run build
npm run lint
```

### Infrastructure

```bash
# Start PostgreSQL (localhost:5432, db: ecommerce_customer, user/pass: postgres/postgres)
docker compose up -d

# Pact Broker
docker compose -f docker-compose-pact.yml up -d
```

## Architecture

This is a **microservices monorepo** using Maven multi-module builds. Java 21, Spring Boot 3.2, Spring Cloud 2023.0.0.

### Service startup order

1. `discovery-service` (Eureka, port 8761)
2. `config-service` (Spring Cloud Config, port 8888) — stores all service configs in `services/config-service/src/main/resources/configurations/`
3. `gateway-service` (port 8080) — route config in config-service's `gateway-service.yml`
4. Business services (ports 8081–8091)

### Service internal structure

Each business service follows the same package layout under `com.ecommerce.<service>`:
- `domain/` — JPA entities, enums, aggregate roots
- `repository/` — Spring Data JPA repositories
- `service/` — business logic
- `controller/` — REST API endpoints
- `dto/` — request/response objects
- `mapper/` — MapStruct mappers (where present)
- `exception/` — service-specific exceptions + `GlobalExceptionHandler`

### Shared libraries (`shared/libraries/`)

All services depend on these; they must be built first (`-am` flag handles this).

- **common-domain** (`com.ecommerce.common.domain`) — DDD base classes (`Entity`, `AggregateRoot`, `ValueObject`), value objects (`Money`, `Email`, `Address`, `PhoneNumber`, `Quantity`), domain event system, exception hierarchy (`DomainException` → `ValidationException`, `BusinessRuleViolationException`, `EntityNotFoundException`)
- **common-messaging** (`com.ecommerce.common.messaging`) — Kafka producer/consumer config, `EventPublisher` interface with `KafkaEventPublisher` and `OutboxPublisher` implementations, transactional outbox pattern (`OutboxMessage`, `OutboxRepository` with `FOR UPDATE SKIP LOCKED`, `OutboxProcessor`)
- **common-security** (`com.ecommerce.common.security`) — OAuth2 resource server config, Keycloak role converter, security utilities
- **common-logging** (`com.ecommerce.common.logging`) — auto-configured structured logging, correlation ID filter, logging aspect for controllers/services

### Key patterns

- **Transactional Outbox**: Events are persisted to an `outbox_messages` table in the same transaction as the domain change, then published to Kafka by a scheduled processor with retry logic.
- **Annotation processors**: Lombok and MapStruct are both configured in the parent POM's `maven-compiler-plugin`. Both must be on the annotation processor path for compilation to succeed.
- **Centralized config**: Business service YAML configs live in config-service, not in each service's own resources.
- **Container images**: Built via Jib (`jib-maven-plugin`) with `eclipse-temurin:21-jre-alpine` base.

### Frontend

Next.js 14 App Router with TypeScript, Tailwind CSS, and NextAuth for authentication. Pages: products, cart, checkout, orders, auth, API routes under `src/app/api/`.

### Test naming conventions (enforced by Maven plugin config)

- `*Test.java` — unit tests (run by surefire)
- `*IntegrationTest.java` — integration tests (run by failsafe, `-Pintegration-tests`)
- `*ContractTest.java` — Pact contract tests (`-Pcontract-tests`)
- `*ApiTest.java` — API tests (`-Papi-tests`)

### Tech stack quick reference

Kafka + Avro for messaging, PostgreSQL for persistence, Keycloak for OAuth2/JWT, Testcontainers + REST Assured + Pact + ArchUnit for testing, Micrometer + OpenTelemetry for observability, JaCoCo for coverage (`-Pcoverage`).
