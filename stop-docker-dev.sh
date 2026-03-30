#!/bin/bash
#
# Stop all Docker dev containers and optionally clean up images.
#
# Usage: ./stop-docker-dev.sh          (stop containers)
#        ./stop-docker-dev.sh --clean   (stop + remove images and volumes)
#

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${YELLOW}Stopping all dev containers...${NC}"
docker compose -f docker-compose-dev.yml down

if [ "$1" = "--clean" ]; then
    echo -e "${YELLOW}Removing images and volumes...${NC}"
    docker compose -f docker-compose-dev.yml down --rmi local --volumes --remove-orphans
fi

echo -e "${GREEN}All dev containers stopped.${NC}"
