#!/bin/bash

# SkyWalking 一键部署脚本
# 在 CentOS 服务器上执行
# 【说明】复用现有的 Elasticsearch，不重复部署

set -e

echo "=========================================="
echo "SkyWalking 一键部署（复用现有 ES）"
echo "=========================================="
echo ""

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# 1. 检查 ES 是否可用
echo "[1/3] 检查现有 Elasticsearch..."
ES_CONTAINER=$(docker ps --filter "name=^es$" --format '{{.Names}}' | head -n 1)

if [ -z "$ES_CONTAINER" ]; then
    echo "⚠️ 未找到名为 'es' 的容器"
    echo "请确认："
    echo "  1. ES 容器是否正在运行: docker ps | grep es"
    echo "  2. ES 容器名称是否为 'es'"
    echo "  3. 查看 ES 网络: docker inspect es | grep NetworkMode"
    echo ""
    read -p "是否继续部署？(y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
else
    echo "✅ 找到 ES 容器: $ES_CONTAINER"
    
    # 检查 ES 网络
    ES_NETWORK=$(docker inspect es --format='{{range $k, $v := .NetworkSettings.Networks}}{{$k}}{{end}}')
    echo "✅ ES 所在网络: $ES_NETWORK"
    
    if [ "$ES_NETWORK" != "lucky-network" ]; then
        echo "⚠️ 警告：ES 不在 lucky-network 网络中"
        echo "当前网络: $ES_NETWORK"
        echo "请修改 docker-compose.yml 中的 networks 配置"
        echo ""
        read -p "是否继续部署？(y/n) " -n 1 -r
        echo
        if [[ ! $REPLY =~ ^[Yy]$ ]]; then
            exit 1
        fi
    fi
fi

echo ""

# 2. 启动 SkyWalking OAP + UI
echo "[2/3] 启动 SkyWalking 服务..."
docker-compose up -d

if [ $? -ne 0 ]; then
    echo "❌ Docker Compose 启动失败"
    exit 1
fi

echo "✅ SkyWalking 服务启动成功"
echo ""

# 3. 等待服务就绪
echo "[3/3] 等待服务就绪（约 60 秒）..."
sleep 60

# 检查服务状态
if docker ps | grep -q skywalking-oap; then
    echo "✅ OAP Server 运行正常"
else
    echo "❌ OAP Server 启动失败"
    docker logs skywalking-oap
    exit 1
fi

if docker ps | grep -q skywalking-ui; then
    echo "✅ SkyWalking UI 运行正常"
else
    echo "❌ SkyWalking UI 启动失败"
    docker logs skywalking-ui
    exit 1
fi

echo ""

# 4. 配置防火墙
echo "[4/4] 配置防火墙..."
if command -v firewall-cmd &> /dev/null; then
    if systemctl is-active --quiet firewalld 2>/dev/null; then
        firewall-cmd --permanent --add-port=8088/tcp   # UI
        firewall-cmd --permanent --add-port=11800/tcp  # gRPC
        firewall-cmd --permanent --add-port=12800/tcp  # HTTP API
        firewall-cmd --reload
        echo "✅ 防火墙配置完成"
    else
        echo "⚠️ FirewallD 未运行，跳过防火墙配置"
    fi
else
    echo "⚠️ firewall-cmd 未找到，跳过防火墙配置"
fi

echo ""
echo "=========================================="
echo "✅ SkyWalking 部署完成！"
echo "=========================================="
echo ""
echo "访问地址："
echo "  - SkyWalking UI: http://$(hostname -I | awk '{print $1}'):8088"
echo "  - OAP gRPC: $(hostname -I | awk '{print $1}'):11800"
echo "  - OAP HTTP: $(hostname -I | awk '{print $1}'):12800"
echo ""
echo "使用的 Elasticsearch:"
echo "  - 容器: $ES_CONTAINER"
echo "  - 网络: lucky-network"
echo "  - 地址: es:9200 (Docker 网络内部)"
echo ""
echo "管理命令："
echo "  cd $SCRIPT_DIR"
echo "  docker-compose ps          # 查看状态"
echo "  docker-compose logs -f     # 查看日志"
echo "  docker-compose restart     # 重启服务"
echo "  docker-compose down        # 停止服务"
echo ""
echo "下一步："
echo "  1. 在 Windows 上安装 Agent: bash setup-agent.sh"
echo "  2. 使用 start-with-skywalking.sh 启动微服务"
echo "  3. 访问 SkyWalking UI 查看链路追踪"
echo ""
