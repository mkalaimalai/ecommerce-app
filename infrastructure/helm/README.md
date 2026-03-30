# E-Commerce Microservices Helm Charts

## Structure

- `ecommerce-service/` - Reusable base Helm chart for all microservices
- `values/` - Per-service value overrides
- `values/environments/` - Environment-specific overlays (dev, staging, prod)

## Usage

### Install a service (dev environment)

```bash
helm install product-service ./ecommerce-service \
  -f values/product-service.yaml \
  -f values/environments/dev.yaml \
  -n ecommerce
```

### Install a service (production environment)

```bash
helm install product-service ./ecommerce-service \
  -f values/product-service.yaml \
  -f values/environments/prod.yaml \
  -n ecommerce
```

### Upgrade a service

```bash
helm upgrade product-service ./ecommerce-service \
  -f values/product-service.yaml \
  -f values/environments/prod.yaml \
  -n ecommerce
```

### Install infrastructure services first

```bash
# 1. Discovery service (Eureka)
helm install discovery-service ./ecommerce-service \
  -f values/discovery-service.yaml \
  -f values/environments/dev.yaml \
  -n ecommerce

# 2. Config service
helm install config-service ./ecommerce-service \
  -f values/config-service.yaml \
  -f values/environments/dev.yaml \
  -n ecommerce

# 3. Gateway service
helm install gateway-service ./ecommerce-service \
  -f values/gateway-service.yaml \
  -f values/environments/dev.yaml \
  -n ecommerce

# 4. Business services
helm install user-service ./ecommerce-service \
  -f values/user-service.yaml \
  -f values/environments/dev.yaml \
  -n ecommerce
```

### Uninstall

```bash
helm uninstall product-service -n ecommerce
```
