#!/bin/bash

# CentOS 一键部署 APISIX + 配置路由

set -e

echo "=========================================="
echo "CentOS 一键部署 APISIX"
echo "=========================================="
echo ""

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# 1. 部署 APISIX
echo "步骤 1: 部署 APISIX..."
cd "$SCRIPT_DIR"
chmod +x deploy-centos.sh
bash deploy-centos.sh

if [ $? -ne 0 ]; then
    echo "❌ APISIX 部署失败"
    exit 1
fi

echo ""
echo "步骤 2: 配置路由..."
chmod +x setup-routes.sh
bash setup-routes.sh

if [ $? -ne 0 ]; then
    echo "❌ 路由配置失败"
    exit 1
fi

echo ""
echo "=========================================="
echo "✅ 部署完成！"
echo "=========================================="
echo ""
echo "APISIX 已安装在: /opt/apisix"
echo ""
