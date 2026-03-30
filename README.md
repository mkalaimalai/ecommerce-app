# E-Commerce Platform

Monorepo for a microservices-based e-commerce system built primarily with Java 21, Spring Boot 3.2, Spring Cloud, Kafka, PostgreSQL, and a Next.js storefront.

The repository combines backend services, shared Java libraries, infrastructure assets, and a frontend app in one place so the platform can be developed and deployed as a cohesive system.

## What Is In This Repo

- `shared/libraries`: reusable Java modules for domain modeling, messaging, security, and logging
- `services`: Spring Boot microservices plus platform infrastructure services
- `frontend/ecommerce-frontend`: Next.js 14 storefront
- `infrastructure`: Docker, Kubernetes, Helm, Terraform, and observability assets
- `e2e-tests`: end-to-end testing workspace
- `PLAN.md`: project planning notes

## Core Stack

- Java 21
- Spring Boot 3.2.1
- Spring Cloud 2023.0.0
- Maven multi-module build
- PostgreSQL
- Apache Kafka and Avro
- Keycloak / OAuth2 / JWT
- Next.js 14 + React 18 + TypeScript + Tailwind CSS
- Docker Compose, Kubernetes, Helm, Terraform

## Project Layout

```text
ecommerce-app/
├── shared/libraries/
│   ├── common-domain
│   ├── common-logging
│   ├── common-messaging
│   └── common-security
├── services/
│   ├── discovery-service
│   ├── config-service
│   ├── gateway-service
│   ├── user-service
│   ├── product-service
│   ├── order-service
│   ├── cart-service
│   ├── inventory-service
│   ├── payment-service
│   ├── shipping-service
│   ├── notification-service
│   ├── search-service
│   ├── review-service
│   ├── recommendation-service
│   └── ecommerce-admin
├── frontend/ecommerce-frontend
├── infrastructure/
├── e2e-tests/
└── pom.xml
```

## Services

| Service | Purpose | Default Port |
|---|---|---:|
| `gateway-service` | Entry point and request routing | `8080` |
| `user-service` | Users and authentication-related flows | `8081` |
| `product-service` | Product catalog | `8082` |
| `order-service` | Order lifecycle | `8083` |
| `cart-service` | Shopping cart | `8084` |
| `inventory-service` | Stock management | `8085` |
| `payment-service` | Payment workflows | `8086` |
| `shipping-service` | Shipping operations | `8087` |
| `notification-service` | Email / notification handling | `8088` |
| `search-service` | Product search | `8089` |
| `review-service` | Ratings and reviews | `8090` |
| `recommendation-service` | Product recommendations | `8091` |
| `config-service` | Centralized configuration | `8888` |
| `discovery-service` | Eureka service discovery | `8761` |

Gateway route configuration is stored in `services/config-service/src/main/resources/configurations/gateway-service.yml`.

## Shared Libraries

- `common-domain`: DDD building blocks, value objects, domain events, and exception types
- `common-messaging`: Kafka integration and outbox/event publishing support
- `common-security`: shared security configuration for resource servers
- `common-logging`: common logging utilities and configuration

## Frontend

The frontend lives in `frontend/ecommerce-frontend` and uses Next.js App Router.

Available scripts:

```bash
cd frontend/ecommerce-frontend
npm install
npm run dev
```

Other useful commands:

```bash
npm run build
npm run start
npm run lint
```

The development server runs on `http://localhost:3000` by default.

## Prerequisites

Before running the project locally, make sure you have:

- Java 21+
- Maven 3.9+
- Node.js 20+ and npm
- Docker and Docker Compose

Depending on which services you want to run, you may also need local or containerized infrastructure for PostgreSQL, Kafka, and Keycloak.

## Local Development

### 1. Start PostgreSQL

The root `docker-compose.yml` currently provisions PostgreSQL only:

```bash
docker compose up -d
```

This starts PostgreSQL on `localhost:5432` with:

- database: `ecommerce_customer`
- username: `postgres`
- password: `postgres`

### 2. Build The Backend

From the repository root:

```bash
mvn clean install
```

### 3. Run Platform Services

A typical startup order is:

1. `discovery-service`
2. `config-service`
3. `gateway-service`
4. domain services such as `user-service`, `product-service`, `cart-service`, and others

Example:

```bash
mvn -pl services/discovery-service spring-boot:run
mvn -pl services/config-service spring-boot:run
mvn -pl services/gateway-service spring-boot:run
```

Then start any business service you need:

```bash
mvn -pl services/product-service spring-boot:run
```

### 4. Run The Frontend

```bash
cd frontend/ecommerce-frontend
npm install
npm run dev
```

## Testing

Backend test commands from the repository root:

```bash
mvn test
mvn verify
```

Frontend checks:

```bash
cd frontend/ecommerce-frontend
npm run lint
npm run build
```

There is also a Pact Broker compose file available:

```bash
docker compose -f docker-compose-pact.yml up -d
```

## Infrastructure

The `infrastructure` directory includes supporting assets for:

- Docker-based observability setup
- Kubernetes manifests
- Argo CD resources
- Helm charts
- Terraform

Notable folders:

- `infrastructure/docker`
- `infrastructure/kubernetes`
- `infrastructure/k8s`
- `infrastructure/helm`
- `infrastructure/terraform`
- `infrastructure/observability`

## Notes

- The main Maven parent build is defined in the root `pom.xml`.
- `services/ecommerce-admin` exists in the repository, but it is not currently listed as a module in the root Maven parent project.
- The root README is intended as the platform overview. The frontend still contains the default Next.js README and may be worth updating separately later.

## License

No license file is currently included in this repository. Add one if you plan to distribute or open source the project.
