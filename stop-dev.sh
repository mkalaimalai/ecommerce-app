#!/bin/bash
#
# Stop all ecommerce dev services
#

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PIDS_FILE="$SCRIPT_DIR/.dev-pids"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

if [ ! -f "$PIDS_FILE" ]; then
    echo -e "${YELLOW}No running services found. Checking for stale processes...${NC}"
    # Kill any Java processes running our services
    pgrep -f "spring-boot:run" | while read -r pid; do
        echo -e "  ${RED}Killing stale process: ${pid}${NC}"
        kill "$pid" 2>/dev/null || true
    done
    # Kill any Next.js dev server
    pgrep -f "next dev" | while read -r pid; do
        echo -e "  ${RED}Killing stale frontend process: ${pid}${NC}"
        kill "$pid" 2>/dev/null || true
    done
    exit 0
fi

echo -e "${YELLOW}Stopping all services...${NC}"
while read -r pid name; do
    if kill -0 "$pid" 2>/dev/null; then
        echo -e "  Stopping ${name} (PID: ${pid})..."
        kill "$pid" 2>/dev/null || true
    else
        echo -e "  ${name} (PID: ${pid}) already stopped"
    fi
done < "$PIDS_FILE"

sleep 3

# Force kill any remaining
while read -r pid name; do
    if kill -0 "$pid" 2>/dev/null; then
        echo -e "  ${RED}Force killing ${name} (PID: ${pid})...${NC}"
        kill -9 "$pid" 2>/dev/null || true
    fi
done < "$PIDS_FILE"

rm -f "$PIDS_FILE"
echo -e "${GREEN}All services stopped.${NC}"
