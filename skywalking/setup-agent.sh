#!/bin/bash

# SkyWalking Agent 配置脚本
# 用于为 Java 应用添加 SkyWalking 链路追踪

# SkyWalking OAP Server 地址
SW_OAP_SERVER="192.168.137.129:11800"  # 修改为你的 CentOS IP

# Agent 下载目录
AGENT_DIR="/home/lucky/skywalking/skywalking-agent"
AGENT_VERSION="9.6.0"

echo "=========================================="
echo "SkyWalking Agent 配置工具"
echo "=========================================="
echo ""

# 1. 下载 SkyWalking Agent
if [ ! -d "$AGENT_DIR" ] || [ ! -f "$AGENT_DIR/skywalking-agent.jar" ]; then
    echo "[1/3] 下载 SkyWalking Agent..."
    mkdir -p $AGENT_DIR
    cd /tmp
    
    # 从 Apache 镜像下载
    echo "正在下载 SkyWalking Agent ${AGENT_VERSION}..."
    
    # 尝试多个镜像源
    MIRRORS=(
        "https://downloads.apache.org/skywalking/java-agent/${AGENT_VERSION}/apache-skywalking-java-agent-${AGENT_VERSION}.tgz"
        "https://dlcdn.apache.org/skywalking/java-agent/${AGENT_VERSION}/apache-skywalking-java-agent-${AGENT_VERSION}.tgz"
        "https://archive.apache.org/dist/skywalking/java-agent/${AGENT_VERSION}/apache-skywalking-java-agent-${AGENT_VERSION}.tgz"
    )
    
    DOWNLOAD_SUCCESS=false
    for MIRROR in "${MIRRORS[@]}"; do
        echo "尝试从: $MIRROR"
        wget --timeout=30 --tries=2 "$MIRROR" -O skywalking-agent.tgz
        
        if [ $? -eq 0 ] && [ -f skywalking-agent.tgz ]; then
            FILE_SIZE=$(stat -c%s skywalking-agent.tgz 2>/dev/null || stat -f%z skywalking-agent.tgz 2>/dev/null)
            if [ "$FILE_SIZE" -gt 1000000 ]; then
                echo "✅ 下载成功，文件大小: ${FILE_SIZE} bytes"
                DOWNLOAD_SUCCESS=true
                break
            else
                echo "⚠️ 文件太小 (${FILE_SIZE} bytes)，尝试下一个镜像..."
                rm -f skywalking-agent.tgz
            fi
        else
            echo "⚠️ 下载失败，尝试下一个镜像..."
            rm -f skywalking-agent.tgz
        fi
    done
    
    if [ "$DOWNLOAD_SUCCESS" = false ]; then
        echo "❌ 所有镜像源都下载失败！"
        echo ""
        echo "请手动下载："
        echo "  1. 访问: https://skywalking.apache.org/downloads/"
        echo "  2. 下载: SkyWalking Java Agent ${AGENT_VERSION}"
        echo "  3. 上传到 CentOS: /tmp/apache-skywalking-java-agent-${AGENT_VERSION}.tgz"
        echo "  4. 重新运行此脚本"
        echo ""
        exit 1
    fi
    
    echo "✅ 下载完成，文件大小: ${FILE_SIZE} bytes"
    echo "正在解压..."
    
    # 解压到目标目录
    tar -xzf skywalking-agent.tgz -C $AGENT_DIR --strip-components=1
    TAR_STATUS=$?
    
    rm -f skywalking-agent.tgz
    
    if [ $TAR_STATUS -ne 0 ]; then
        echo "❌ 解压失败"
        exit 1
    fi
    
    # 验证解压是否成功
    if [ ! -f "$AGENT_DIR/skywalking-agent.jar" ]; then
        echo "❌ Agent jar 文件不存在，解压可能失败"
        ls -la $AGENT_DIR
        exit 1
    fi
    
    echo "✅ Agent 下载并解压完成"
else
    echo "✅ Agent 已存在，跳过下载"
fi

# 2. 配置 Agent
echo "[2/3] 配置 Agent..."

# 备份原配置文件
cp ${AGENT_DIR}/config/agent.config ${AGENT_DIR}/config/agent.config.bak

# 修改配置
cat > ${AGENT_DIR}/config/agent.config <<EOF
# Agent 名称（会在 SkyWalking UI 中显示）
agent.service_name=\${SW_AGENT_NAME:erp-service}

# OAP Server 地址
collector.backend_service=\${SW_COLLECTOR_BACKEND_SERVICE:${SW_OAP_SERVER}}

# 日志级别（生产环境建议 WARN）
logging.level=\${SW_LOGGING_LEVEL:WARN}

# 【优化】采样率：每3秒最多采样100个请求（降低性能开销）
agent.sample_n_per_3_secs=\${SW_SAMPLE_N_PER_3_SECS:100}

# 忽略某些路径的追踪
agent.ignore_path=\${SW_IGNORE_PATH:/health,/actuator/**,/swagger-ui/**,/v3/api-docs/**}

# 【优化】禁用不必要的插件，减少性能开销
plugin.mysql.trace_sql_parameters=false
plugin.springmvc.collect_http_params=false

# 【优化】异步发送数据，减少阻塞
agent.buffer_channel_size=5000

# 【优化】批量上报，减少网络开销
collector.grpc_upstream_timeout=30
EOF

echo "✅ Agent 配置完成"

# 3. 生成启动示例
echo "[3/3] 生成启动示例..."

cat > ${AGENT_DIR}/start-example.sh <<'EOF'
#!/bin/bash

# ==========================================
# SkyWalking Agent 启动示例
# ==========================================

# SkyWalking Agent 路径
SW_AGENT_HOME="/opt/skywalking-agent"

# 服务名称（每个微服务不同）
SERVICE_NAME="erp-auth-center"  # 修改为实际服务名

# OAP Server 地址
OAP_SERVER="192.168.137.129:11800"  # 修改为实际地址

# JVM 参数
JAVA_OPTS="-javaagent:${SW_AGENT_HOME}/skywalking-agent.jar \
           -Dskywalking.agent.service_name=${SERVICE_NAME} \
           -Dskywalking.collector.backend_service=${OAP_SERVER} \
           -Xms512m -Xmx512m"

# 启动应用
java ${JAVA_OPTS} -jar your-application.jar
EOF

chmod +x ${AGENT_DIR}/start-example.sh

echo ""
echo "=========================================="
echo "✅ 配置完成！"
echo "=========================================="
echo ""
echo "Agent 安装目录: ${AGENT_DIR}"
echo ""
echo "使用方法："
echo "  1. 编辑 ${AGENT_DIR}/start-example.sh"
echo "  2. 修改 SERVICE_NAME 和 OAP_SERVER"
echo "  3. 替换 java -jar 命令为你的实际启动命令"
echo "  4. 运行: bash ${AGENT_DIR}/start-example.sh"
echo ""
echo "访问 SkyWalking UI: http://localhost:8088"
echo ""
