# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a **full-stack ecommerce application** built with:

- **Architecture:** Domain-Driven Design (DDD) + Clean Architecture + Event-Driven Microservices
- **Backend:** Java 21, Spring Boot 3.2 microservices communicating via Kafka events
- **Frontend:** Next.js 14 (App Router) with React, TypeScript, and Tailwind CSS

### Architectural principles

- **DDD:** Each bounded context is an independent microservice with its own domain model (`domain/`), application logic (`service/`), and infrastructure (`repository/`, `controller/`). Shared DDD building blocks (`Entity`, `AggregateRoot`, `ValueObject`, domain events, value objects like `Money`, `Email`, `Address`) live in `shared/libraries/common-domain`.
- **Clean Architecture:** Dependencies flow inward — controllers and repositories depend on the domain, never the reverse. DTOs and mappers (MapStruct) keep the domain model isolated from API contracts.
- **Event-Driven:** Services communicate asynchronously via Kafka integration events. The **Transactional Outbox** pattern (in `common-messaging`) guarantees at-least-once delivery with atomicity between the domain state change and the event publication.

### Bounded contexts (services)

| Service | Port | Responsibility |
|---|---|---|
| `discovery-service` | 8761 | Eureka service registry |
| `config-service` | 8888 | Centralized configuration |
| `gateway-service` | 8080 | API gateway + routing |
| `product-service` | 8081 | Product catalog, categories, inventory events |
| `order-service` | 8082 | Order lifecycle, state machine |
| `payment-service` | 8083 | Payment processing, refunds |
| `cart-service` | 8084 | Shopping cart |
| `inventory-service` | 8085 | Stock management |
| `customer-service` / `user-service` | 8086–8091 | Customer profiles, auth |

### Event flows

```
Order Created → payment-service (processes payment) → order-service (confirms)
                                                     → inventory-service (reserves stock)
Order Cancelled → payment-service (refunds)          → inventory-service (releases stock)
```

### Frontend (Next.js)

BFF pattern: Next.js API routes (`src/app/api/`) proxy requests to backend services via the gateway. Authentication via NextAuth with Keycloak as the OAuth2/OIDC provider.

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

<!-- gitnexus:start -->
# GitNexus — Code Intelligence

This project is indexed by GitNexus as **ecommerce-app** (3885 symbols, 8474 relationships, 243 execution flows). Use the GitNexus MCP tools to understand code, assess impact, and navigate safely.

> If any GitNexus tool warns the index is stale, run `npx gitnexus analyze` in terminal first.

## Always Do

- **MUST run impact analysis before editing any symbol.** Before modifying a function, class, or method, run `gitnexus_impact({target: "symbolName", direction: "upstream"})` and report the blast radius (direct callers, affected processes, risk level) to the user.
- **MUST run `gitnexus_detect_changes()` before committing** to verify your changes only affect expected symbols and execution flows.
- **MUST warn the user** if impact analysis returns HIGH or CRITICAL risk before proceeding with edits.
- When exploring unfamiliar code, use `gitnexus_query({query: "concept"})` to find execution flows instead of grepping. It returns process-grouped results ranked by relevance.
- When you need full context on a specific symbol — callers, callees, which execution flows it participates in — use `gitnexus_context({name: "symbolName"})`.

## Never Do

- NEVER edit a function, class, or method without first running `gitnexus_impact` on it.
- NEVER ignore HIGH or CRITICAL risk warnings from impact analysis.
- NEVER rename symbols with find-and-replace — use `gitnexus_rename` which understands the call graph.
- NEVER commit changes without running `gitnexus_detect_changes()` to check affected scope.

## Resources

| Resource | Use for |
|----------|---------|
| `gitnexus://repo/ecommerce-app/context` | Codebase overview, check index freshness |
| `gitnexus://repo/ecommerce-app/clusters` | All functional areas |
| `gitnexus://repo/ecommerce-app/processes` | All execution flows |
| `gitnexus://repo/ecommerce-app/process/{name}` | Step-by-step execution trace |

## CLI

| Task | Read this skill file |
|------|---------------------|
| Understand architecture / "How does X work?" | `.claude/skills/gitnexus/gitnexus-exploring/SKILL.md` |
| Blast radius / "What breaks if I change X?" | `.claude/skills/gitnexus/gitnexus-impact-analysis/SKILL.md` |
| Trace bugs / "Why is X failing?" | `.claude/skills/gitnexus/gitnexus-debugging/SKILL.md` |
| Rename / extract / split / refactor | `.claude/skills/gitnexus/gitnexus-refactoring/SKILL.md` |
| Tools, resources, schema reference | `.claude/skills/gitnexus/gitnexus-guide/SKILL.md` |
| Index, status, clean, wiki CLI commands | `.claude/skills/gitnexus/gitnexus-cli/SKILL.md` |

<!-- gitnexus:end -->
