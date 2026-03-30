#!/bin/bash

# Remove Maven build directories
find . -type d -name "target" -exec rm -rf {} +

# Remove IDE specific files
rm -rf .idea
rm -rf *.iml
rm -rf .vscode
rm -rf .settings
rm -rf .project
rm -rf .classpath

# Remove logs
rm -rf logs/
rm -rf *.log

# Remove H2 database files
rm -rf *.db
rm -rf *.trace.db

# Clean Docker containers and images (if any)
docker-compose down -v 2>/dev/null
docker rm -f $(docker ps -aq) 2>/dev/null 