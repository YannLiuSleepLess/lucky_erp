#!/bin/bash

# ==========================================
# ERP 微服务 SkyWalking 启动脚本模板
# ==========================================

# SkyWalking Agent 路径
SW_AGENT_HOME="/opt/skywalking-agent"

# OAP Server 地址（修改为你的 CentOS IP）
OAP_SERVER="192.168.137.129:11800"

# 根据服务名称设置不同的配置
SERVICE_NAME=$1

if [ -z "$SERVICE_NAME" ]; then
    echo "用法: bash start-with-skywalking.sh <service-name>"
    echo "可用服务: auth-center, basic-data, purchase, sale, inventory, finance"
    exit 1
fi

# 服务配置
case $SERVICE_NAME in
    "auth-center")
        SERVICE_NAME_SW="erp-auth-center"
        JAR_FILE="../erp-auth-center/target/erp-auth-center-1.0.0.jar"
        PORT=8081
        ;;
    "basic-data")
        SERVICE_NAME_SW="erp-basic-data"
        JAR_FILE="../erp-basic-data/target/erp-basic-data-1.0.0.jar"
        PORT=8082
        ;;
    "purchase")
        SERVICE_NAME_SW="erp-purchase"
        JAR_FILE="../erp-purchase/target/erp-purchase-1.0.0.jar"
        PORT=8083
        ;;
    "sale")
        SERVICE_NAME_SW="erp-sale"
        JAR_FILE="../erp-sale/target/erp-sale-1.0.0.jar"
        PORT=8084
        ;;
    "inventory")
        SERVICE_NAME_SW="erp-inventory"
        JAR_FILE="../erp-inventory/target/erp-inventory-1.0.0.jar"
        PORT=8085
        ;;
    "finance")
        SERVICE_NAME_SW="erp-finance"
        JAR_FILE="../erp-finance/target/erp-finance-1.0.0.jar"
        PORT=8086
        ;;
    *)
        echo "❌ 未知服务: $SERVICE_NAME"
        exit 1
        ;;
esac

# JVM 参数
JAVA_OPTS="-javaagent:${SW_AGENT_HOME}/skywalking-agent.jar \
           -Dskywalking.agent.service_name=${SERVICE_NAME_SW} \
           -Dskywalking.collector.backend_service=${OAP_SERVER} \
           -Dskywalking.logging.level=INFO \
           -Xms512m -Xmx512m \
           -Dserver.port=${PORT}"

echo "=========================================="
echo "启动服务: ${SERVICE_NAME_SW}"
echo "端口: ${PORT}"
echo "SkyWalking OAP: ${OAP_SERVER}"
echo "=========================================="
echo ""

# 检查 JAR 文件是否存在
if [ ! -f "$JAR_FILE" ]; then
    echo "❌ JAR 文件不存在: $JAR_FILE"
    echo "请先执行: mvn clean package -DskipTests"
    exit 1
fi

# 启动应用
echo "正在启动..."
java ${JAVA_OPTS} -jar ${JAR_FILE}
