#!/bin/bash
#
# Start all ecommerce services in dev mode with H2 in-memory databases.
# No external dependencies required (no PostgreSQL, Kafka, or Docker).
#
# Usage: ./start-dev.sh
# Stop:  ./stop-dev.sh  (or press Ctrl+C, then run stop-dev.sh to clean up)
#

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
LOG_DIR="$SCRIPT_DIR/logs"
PIDS_FILE="$SCRIPT_DIR/.dev-pids"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

mkdir -p "$LOG_DIR"
> "$PIDS_FILE"

cleanup() {
    echo -e "\n${YELLOW}Shutting down all services...${NC}"
    if [ -f "$PIDS_FILE" ]; then
        while read -r pid name; do
            if kill -0 "$pid" 2>/dev/null; then
                echo -e "  Stopping ${name} (PID: ${pid})..."
                kill "$pid" 2>/dev/null || true
            fi
        done < "$PIDS_FILE"
        # Wait a moment then force-kill any stragglers
        sleep 3
        while read -r pid name; do
            if kill -0 "$pid" 2>/dev/null; then
                kill -9 "$pid" 2>/dev/null || true
            fi
        done < "$PIDS_FILE"
        rm -f "$PIDS_FILE"
    fi
    echo -e "${GREEN}All services stopped.${NC}"
}

trap cleanup EXIT

wait_for_service() {
    local name=$1
    local port=$2
    local max_wait=${3:-60}
    local count=0

    echo -ne "  ${BLUE}Waiting for ${name} on port ${port}...${NC}"
    while ! curl -s "http://localhost:${port}/actuator/health" > /dev/null 2>&1; do
        count=$((count + 1))
        if [ $count -ge $max_wait ]; then
            echo -e " ${RED}TIMEOUT${NC}"
            echo -e "  ${RED}Check logs: $LOG_DIR/${name}.log${NC}"
            return 1
        fi
        sleep 2
        echo -n "."
    done
    echo -e " ${GREEN}UP${NC}"
}

start_service() {
    local name=$1
    local module=$2
    local port=$3
    local profile=${4:-dev}

    echo -e "${GREEN}Starting ${name}...${NC}"
    mvn -pl "$module" spring-boot:run \
        -Dspring-boot.run.profiles="$profile" \
        -Dspring-boot.run.jvmArguments="-Xmx256m" \
        -q > "$LOG_DIR/${name}.log" 2>&1 &

    local pid=$!
    echo "$pid $name" >> "$PIDS_FILE"
    echo -e "  PID: ${pid}, Log: ${LOG_DIR}/${name}.log"
}

echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}  E-Commerce Platform - Dev Mode Startup${NC}"
echo -e "${GREEN}  (H2 In-Memory DB, No Kafka)${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""

# Step 0: Build the project
echo -e "${YELLOW}Building project (skipping tests)...${NC}"
mvn clean install -DskipTests -q
echo -e "${GREEN}Main project build complete!${NC}"

# Build ecommerce-admin separately (has its own parent pom)
echo -e "${YELLOW}Building ecommerce-admin...${NC}"
mvn -f services/ecommerce-admin/pom.xml clean package -DskipTests -q
echo -e "${GREEN}Admin build complete!${NC}"
echo ""

# Step 1: Start Discovery Service (Eureka)
echo -e "${YELLOW}=== Phase 1: Infrastructure ===${NC}"
start_service "discovery-service" "services/discovery-service" 8761 "default"
wait_for_service "discovery-service" 8761 90

# Step 2: Start Gateway Service
start_service "gateway-service" "services/gateway-service" 8080 "default"
wait_for_service "gateway-service" 8080 60

# Step 2b: Start Admin Server (monitoring dashboard)
echo -e "${GREEN}Starting ecommerce-admin...${NC}"
java -jar -Xmx256m -Dspring.profiles.active=dev \
    services/ecommerce-admin/target/ecommerce-admin-1.0.0-SNAPSHOT.jar \
    > "$LOG_DIR/ecommerce-admin.log" 2>&1 &
admin_pid=$!
echo "$admin_pid ecommerce-admin" >> "$PIDS_FILE"
echo -e "  PID: ${admin_pid}, Log: ${LOG_DIR}/ecommerce-admin.log"

# Step 3: Start Business Services
echo ""
echo -e "${YELLOW}=== Phase 2: Business Services ===${NC}"

start_service "user-service" "services/user-service" 8081
start_service "product-service" "services/product-service" 8082
start_service "order-service" "services/order-service" 8083
start_service "cart-service" "services/cart-service" 8084
start_service "inventory-service" "services/inventory-service" 8085
start_service "payment-service" "services/payment-service" 8086
start_service "shipping-service" "services/shipping-service" 8087
start_service "notification-service" "services/notification-service" 8088
start_service "search-service" "services/search-service" 8089
start_service "review-service" "services/review-service" 8090
start_service "recommendation-service" "services/recommendation-service" 8091

# Wait for critical services
echo ""
echo -e "${YELLOW}Waiting for services to be ready...${NC}"
wait_for_service "user-service" 8081
wait_for_service "product-service" 8082
wait_for_service "order-service" 8083
wait_for_service "cart-service" 8084
wait_for_service "inventory-service" 8085
wait_for_service "payment-service" 8086
wait_for_service "shipping-service" 8087
wait_for_service "notification-service" 8088
wait_for_service "search-service" 8089
wait_for_service "review-service" 8090
wait_for_service "recommendation-service" 8091

# Step 4: Sample data is auto-loaded by DevDataLoader (CommandLineRunner in dev profile)
echo ""
echo -e "${GREEN}Sample data auto-loaded by DevDataLoader (products, categories, users)${NC}"

# Step 5: Start frontend
echo ""
echo -e "${YELLOW}=== Phase 4: Frontend ===${NC}"
if [ -d "$SCRIPT_DIR/frontend/ecommerce-frontend" ]; then
    cd "$SCRIPT_DIR/frontend/ecommerce-frontend"
    if [ ! -d "node_modules" ]; then
        echo -e "  ${BLUE}Installing frontend dependencies...${NC}"
        npm install --silent
    fi
    echo -e "  ${GREEN}Starting Next.js frontend...${NC}"
    BACKEND_GATEWAY_URL=http://localhost:8080 npm run dev > "$LOG_DIR/frontend.log" 2>&1 &
    local_pid=$!
    echo "$local_pid frontend" >> "$PIDS_FILE"
    echo -e "  PID: ${local_pid}, Log: ${LOG_DIR}/frontend.log"
    cd "$SCRIPT_DIR"
fi

echo ""
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}  All services are running!${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "  ${BLUE}Frontend:${NC}       http://localhost:3000"
echo -e "  ${BLUE}Gateway:${NC}        http://localhost:8080"
echo -e "  ${BLUE}Eureka:${NC}         http://localhost:8761"
echo -e "  ${BLUE}Admin:${NC}          http://localhost:9090"
echo -e ""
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
echo -e "  ${BLUE}H2 Console:${NC}     http://localhost:808x/h2-console (JDBC URL: jdbc:h2:mem:<db_name>)"
echo ""
echo -e "  ${YELLOW}Logs:${NC} $LOG_DIR/"
echo -e "  ${YELLOW}Press Ctrl+C to stop all services${NC}"
echo ""

# Keep script running
wait
