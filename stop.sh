#!/bin/bash

echo "========================================="
echo "   ES Demo 项目停止脚本"
echo "========================================="
echo ""

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${YELLOW}停止Spring Boot应用...${NC}"
# 查找并杀掉Java进程
pkill -f "spring-boot:run" 2>/dev/null || echo "Spring Boot应用未运行"

echo -e "${YELLOW}停止Docker容器...${NC}"
cd /Users/hubin5/Projects/es-demo
docker-compose down

echo ""
echo -e "${GREEN}所有服务已停止 ✓${NC}"
