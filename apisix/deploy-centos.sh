#!/bin/bash

# APISIX CentOS 部署脚本
# 适用于 CentOS 7/8

set -e

echo "=========================================="
echo "APISIX CentOS 部署脚本"
echo "=========================================="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查是否以 root 运行
if [ "$EUID" -ne 0 ]; then
    echo -e "${RED}请使用 root 权限运行此脚本${NC}"
    exit 1
fi

# 1. 安装 Docker
echo -e "${YELLOW}[1/6] 检查 Docker 安装...${NC}"
if ! command -v docker &> /dev/null; then
    echo "Docker 未安装，开始安装..."
    yum install -y yum-utils
    yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
    yum install -y docker-ce docker-ce-cli containerd.io
    systemctl start docker
    systemctl enable docker
    echo -e "${GREEN}✓ Docker 安装成功${NC}"
else
    echo -e "${GREEN}✓ Docker 已安装${NC}"
fi

# 2. 安装 Docker Compose
echo -e "${YELLOW}[2/6] 检查 Docker Compose 安装...${NC}"
if ! command -v docker-compose &> /dev/null; then
    echo "Docker Compose 未安装，开始安装..."
    curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    chmod +x /usr/local/bin/docker-compose
    echo -e "${GREEN}✓ Docker Compose 安装成功${NC}"
else
    echo -e "${GREEN}✓ Docker Compose 已安装${NC}"
fi

# 3. 配置防火墙
echo -e "${YELLOW}[3/6] 配置防火墙...${NC}"
if command -v firewall-cmd &> /dev/null; then
    # 检查 FirewallD 是否正在运行
    if systemctl is-active --quiet firewalld 2>/dev/null; then
        firewall-cmd --permanent --add-port=9080/tcp
        firewall-cmd --permanent --add-port=9443/tcp
        firewall-cmd --permanent --add-port=9180/tcp
        firewall-cmd --reload
        echo -e "${GREEN}✓ 防火墙配置完成${NC}"
    else
        echo -e "${YELLOW}⚠ FirewallD 未运行，跳过防火墙配置${NC}"
        echo -e "${YELLOW}  提示：如需启用防火墙，请执行: systemctl start firewalld${NC}"
    fi
else
    echo -e "${YELLOW}⚠ firewall-cmd 未找到，跳过防火墙配置${NC}"
fi

# 4. 创建目录结构
echo -e "${YELLOW}[4/6] 创建目录结构...${NC}"
mkdir -p /opt/apisix/plugins
cp config.yaml /opt/apisix/
cp plugins/*.lua /opt/apisix/plugins/
cp docker-compose.yml /opt/apisix/
echo -e "${GREEN}✓ 目录结构创建完成${NC}"

# 5. 启动 APISIX
echo -e "${YELLOW}[5/6] 启动 APISIX...${NC}"
cd /opt/apisix
docker-compose up -d
echo -e "${GREEN}✓ APISIX 启动成功${NC}"

# 6. 等待服务就绪
echo -e "${YELLOW}[6/6] 等待服务就绪（30秒）...${NC}"
sleep 30

# 检查服务状态
if docker ps | grep -q apisix; then
    echo -e "${GREEN}✓ APISIX 运行正常${NC}"
else
    echo -e "${RED}✗ APISIX 启动失败，请检查日志${NC}"
    docker logs apisix
    exit 1
fi

echo ""
echo "=========================================="
echo -e "${GREEN}APISIX 部署完成！${NC}"
echo "=========================================="
echo ""
echo "访问地址："
echo "  - APISIX Gateway: http://$(hostname -I | awk '{print $1}'):9080"
echo "  - APISIX Admin API: http://$(hostname -I | awk '{print $1}'):9180"
echo ""
echo "管理命令："
echo "  cd /opt/apisix"
echo "  docker-compose ps          # 查看状态"
echo "  docker-compose logs -f     # 查看日志"
echo "  docker-compose restart     # 重启服务"
echo "  docker-compose down        # 停止服务"
echo ""
echo "下一步：运行 setup-routes.sh 配置路由"
echo ""
