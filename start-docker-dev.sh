#!/bin/bash
#
# Build and start all ecommerce services via Docker Compose.
# Uses H2 in-memory databases — no PostgreSQL, Kafka, or other external dependencies.
#
# Usage: ./start-docker-dev.sh
# Stop:  ./stop-docker-dev.sh  (or docker compose -f docker-compose-dev.yml down)
#

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}  E-Commerce Platform - Docker Dev Startup${NC}"
echo -e "${GREEN}  (H2 In-Memory DB, No Kafka)${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""

# Step 1: Build all Maven modules
echo -e "${YELLOW}Step 1/3: Building Java services (skipping tests)...${NC}"
mvn clean install -DskipTests -q
echo -e "${GREEN}Maven build complete!${NC}"
echo ""

# Step 2: Build and start Docker containers
echo -e "${YELLOW}Step 2/3: Building Docker images and starting containers...${NC}"
docker compose -f docker-compose-dev.yml up -d --build
echo ""

echo -e "${GREEN}Containers started!${NC}"
echo ""

# Step 3: Wait for services to be ready
echo -e "${YELLOW}Step 3/3: Waiting for services to start...${NC}"

wait_for_container() {
    local name=$1
    local max_wait=${2:-120}
    local count=0

    echo -ne "  ${BLUE}Waiting for ${name}...${NC}"
    while [ $count -lt $max_wait ]; do
        status=$(docker inspect --format='{{.State.Health.Status}}' "$name" 2>/dev/null || echo "missing")
        if [ "$status" = "healthy" ]; then
            echo -e " ${GREEN}UP${NC}"
            return 0
        fi
        if [ "$status" = "missing" ]; then
            echo -e " ${RED}NOT FOUND${NC}"
            return 1
        fi
        count=$((count + 5))
        sleep 5
        echo -n "."
    done
    echo -e " ${RED}TIMEOUT${NC}"
    echo -e "  ${RED}Check logs: docker compose -f docker-compose-dev.yml logs ${name}${NC}"
    return 1
}

# Wait for infrastructure first
wait_for_container "discovery-service" 90
wait_for_container "gateway-service" 90

# Wait for business services
echo ""
echo -e "${YELLOW}Waiting for business services...${NC}"
for svc in user-service product-service order-service cart-service inventory-service \
           payment-service shipping-service notification-service search-service \
           review-service recommendation-service; do
    wait_for_container "$svc" 120
done

echo ""
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}  All services are running!${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "  ${BLUE}Frontend:${NC}       http://localhost:3000"
echo -e "  ${BLUE}Gateway:${NC}        http://localhost:8080"
echo -e "  ${BLUE}Eureka:${NC}         http://localhost:8761"
echo ""
echo -e "  ${BLUE}Services:${NC}"
echo -e "    User:           http://localhost:8081/api/users"
echo -e "    Product:        http://localhost:8082/api/products"
echo -e "    Order:          http://localhost:8083/api/orders"
echo -e "    Cart:           http://localhost:8084/api/cart"
echo -e "    Inventory:      http://localhost:8085/api/inventory"
echo -e "    Payment:        http://localhost:8086/api/payments"
echo -e "    Shipping:       http://localhost:8087/api/shipping"
echo -e "    Notification:   http://localhost:8088/api/notifications"
echo -e "    Search:         http://localhost:8089/api/search"
echo -e "    Review:         http://localhost:8090/api/reviews"
echo -e "    Recommendation: http://localhost:8091/api/recommendations"
echo ""
echo -e "  ${BLUE}Observability:${NC}"
echo -e "    Grafana (Logs): http://localhost:3001  (admin/admin)"
echo -e "    Prometheus:     http://localhost:9090"
echo -e "    Loki:           http://localhost:3100"
echo ""
echo -e "  ${BLUE}Demo login:${NC}     demo@example.com / password123"
echo ""
echo -e "  ${YELLOW}View logs:${NC}  http://localhost:3001 → Dashboards → Logs Explorer"
echo -e "  ${YELLOW}Stop all:${NC}   ./stop-docker-dev.sh"
echo ""
