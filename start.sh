#!/bin/bash

# ES Demo 项目启动脚本

echo "========================================="
echo "   ES Demo 项目启动脚本"
echo "========================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 检查Docker是否运行
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}错误: Docker未运行，请先启动Docker${NC}"
    exit 1
fi

echo -e "${GREEN}[1/5] 检查Docker环境... ✓${NC}"
echo ""

# 启动Elasticsearch和Kibana
echo -e "${YELLOW}[2/5] 启动Elasticsearch和Kibana...${NC}"
docker-compose up -d

# 等待ES启动
echo -e "${YELLOW}[3/5] 等待Elasticsearch启动...${NC}"
for i in {1..30}; do
    if curl -s http://localhost:9200/_cluster/health > /dev/null 2>&1; then
        echo -e "${GREEN}Elasticsearch已就绪! ✓${NC}"
        break
    fi
    echo "等待中... ($i/30)"
    sleep 2
done

echo ""

# 检查ES健康状态
echo -e "${YELLOW}[4/5] 检查Elasticsearch健康状态...${NC}"
HEALTH=$(curl -s http://localhost:9200/_cluster/health?pretty=true | grep "status" | awk '{print $3}' | tr -d '"')
echo "ES集群状态: $HEALTH"
echo ""

# 启动Spring Boot应用
echo -e "${YELLOW}[5/5] 启动Spring Boot应用...${NC}"
cd backend
echo "当前目录: $(pwd)"
echo "执行: mvn spring-boot:run"
echo ""

mvn spring-boot:run
