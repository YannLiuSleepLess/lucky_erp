#!/bin/bash

# APISIX 路由配置脚本
# 使用前请确保 APISIX 已启动
#
# 【重要】此脚本用于 CentOS + Docker 部署场景
# APISIX 运行在 CentOS Docker 中，后端服务运行在 Windows 本地

APISIX_ADMIN_URL="http://localhost:9180/apisix/admin"
ADMIN_KEY="edd1c9f034335f136f87ad84b625c8f1"

# 【重要】Windows 宿主机的 IP 地址
# Docker 容器中通过 host.docker.internal 访问宿主机（已在 docker-compose.yml 中配置）
WINDOWS_HOST_IP="host.docker.internal"

echo "=========================================="
echo "开始配置 APISIX 路由"
echo "=========================================="
echo "Windows 宿主机 IP: $WINDOWS_HOST_IP (通过 Docker extra_hosts)"
echo ""

# 0. 清理旧路由（避免重复和冲突）
echo "[0/16] 清理可能存在的旧路由..."
# 静默删除，忽略不存在的错误
for route_id in auth-login auth-public auth-captcha; do
  curl -s -X DELETE "${APISIX_ADMIN_URL}/routes/${route_id}" \
    -H "X-API-KEY: ${ADMIN_KEY}" > /dev/null 2>&1
done
echo "✓ 清理完成"
echo ""

# 1. 创建上游服务（erp-auth-center :8081）
echo "[1/16] 创建 auth-center 上游服务..."
curl -X PUT "${APISIX_ADMIN_URL}/upstreams/auth-center" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d "{
    \"type\": \"roundrobin\",
    \"nodes\": {
      \"${WINDOWS_HOST_IP}:8081\": 1
    },
    \"timeout\": {
      \"connect\": 6,
      \"send\": 6,
      \"read\": 6
    }
  }"
echo ""

# 2. 创建上游服务（erp-basic-data :8082）
echo "[2/16] 创建 basic-data 上游服务..."
curl -X PUT "${APISIX_ADMIN_URL}/upstreams/basic-data" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d "{
    \"type\": \"roundrobin\",
    \"nodes\": {
      \"${WINDOWS_HOST_IP}:8082\": 1
    }
  }"
echo ""

# 3. 创建上游服务（erp-purchase :8083）
echo "[3/16] 创建 purchase 上游服务..."
curl -X PUT "${APISIX_ADMIN_URL}/upstreams/purchase" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d "{
    \"type\": \"roundrobin\",
    \"nodes\": {
      \"${WINDOWS_HOST_IP}:8083\": 1
    }
  }"
echo ""

# 4. 创建上游服务（erp-sale :8084）
echo "[4/16] 创建 sale 上游服务..."
curl -X PUT "${APISIX_ADMIN_URL}/upstreams/sale" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d "{
    \"type\": \"roundrobin\",
    \"nodes\": {
      \"${WINDOWS_HOST_IP}:8084\": 1
    }
  }"
echo ""

# 5. 创建上游服务（erp-inventory :8085）
echo "[5/16] 创建 inventory 上游服务..."
curl -X PUT "${APISIX_ADMIN_URL}/upstreams/inventory" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d "{
    \"type\": \"roundrobin\",
    \"nodes\": {
      \"${WINDOWS_HOST_IP}:8085\": 1
    }
  }"
echo ""

# 6. 创建上游服务（erp-finance :8086）
echo "[6/16] 创建 finance 上游服务..."
curl -X PUT "${APISIX_ADMIN_URL}/upstreams/finance" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d "{
    \"type\": \"roundrobin\",
    \"nodes\": {
      \"${WINDOWS_HOST_IP}:8086\": 1
    }
  }"
echo ""

# 7. 创建认证相关路由
# 7.1 公开接口（不需要JWT认证）
echo "[7/16] 创建认证公开路由（跳过JWT认证和租户转换）..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/auth-public" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/auth/login",
    "methods": ["POST"],
    "upstream_id": "auth-center",
    "plugins": {
      "cors": {}
    }
  }'
echo ""

# 7.1.1 验证码接口（不需要JWT认证）
echo "[7.2/16] 创建验证码路由（无需JWT认证，用于登录页面）..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/auth-captcha" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/auth/captcha",
    "methods": ["GET"],
    "upstream_id": "auth-center",
    "plugins": {
      "cors": {}
    }
  }'
echo ""

# 7.2 Token刷新接口（需要JWT认证但不需要租户转换）
echo "[8/16] 创建Token刷新路由（需要JWT认证）..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/auth-refresh" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/auth/refresh-token",
    "methods": ["POST"],
    "upstream_id": "auth-center",
    "plugins": {
      "jwt-auth-verify": {
        "secret_key": "erp_auth_secret_key_2026_production",
        "bypass_uris": []
      },
      "cors": {}
    }
  }'
echo ""

# 7.3 租户查询接口（网关插件调用，不需要租户ID）
echo "[9/16] 创建租户查询路由（跳过租户转换）..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/auth-tenant-query" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/auth/tenant/code/*",
    "methods": ["GET"],
    "upstream_id": "auth-center",
    "plugins": {
      "cors": {}
    }
  }'
echo ""

# 7.3.1 获取租户列表接口（登录页面使用，不需要JWT认证）
echo "[10/16] 创建获取租户列表路由（无需JWT认证，用于登录页面）..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/auth-tenant-list" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/auth/tenant",
    "methods": ["GET"],
    "upstream_id": "auth-center",
    "plugins": {
      "cors": {}
    }
  }'
echo ""

# 7.4 其他认证接口（需要JWT认证和租户ID转换）
echo "[11/16] 创建认证业务路由（需要JWT认证和租户转换）..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/auth-business" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/auth/*",
    "methods": ["GET", "POST", "PUT", "DELETE"],
    "upstream_id": "auth-center",
    "plugins": {
      "jwt-auth-verify": {
        "secret_key": "erp_auth_secret_key_2026_production",
        "bypass_uris": []
      },
      "tenant-id-conversion": {
        "redis_host": "host.docker.internal",
        "redis_port": 6379,
        "auth_service_url": "http://'${WINDOWS_HOST_IP}':8081",
        "cache_ttl": 86400
      },
      "cors": {},
      "proxy-rewrite": {
        "regex_uri": ["^/api/auth/(.*)", "/api/auth/$1"]
      }
    }
  }'
echo ""

# 8. 创建基础数据模块路由
echo "[12/16] 创建基础数据模块路由..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/basic-data" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/basic/*",
    "methods": ["GET", "POST", "PUT", "DELETE"],
    "upstream_id": "basic-data",
    "plugins": {
      "jwt-auth-verify": {
        "secret_key": "erp_auth_secret_key_2026_production",
        "bypass_uris": []
      },
      "tenant-id-conversion": {
        "redis_host": "host.docker.internal",
        "redis_port": 6379,
        "auth_service_url": "http://'${WINDOWS_HOST_IP}':8081",
        "cache_ttl": 86400
      },
      "cors": {},
      "proxy-rewrite": {
        "regex_uri": ["^/api/basic/(.*)", "/api/basic/$1"]
      }
    }
  }'
echo ""

# 9. 创建采购模块路由（启用JWT认证和租户转换）
echo "[13/16] 创建采购模块路由（启用JWT认证和租户转换）..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/purchase-orders" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/purchase/*",
    "methods": ["GET", "POST", "PUT", "DELETE"],
    "upstream_id": "purchase",
    "plugins": {
      "jwt-auth-verify": {
        "secret_key": "erp_auth_secret_key_2026_production",
        "bypass_uris": []
      },
      "tenant-id-conversion": {
        "redis_host": "host.docker.internal",
        "redis_port": 6379,
        "auth_service_url": "http://'${WINDOWS_HOST_IP}':8081",
        "cache_ttl": 86400
      },
      "cors": {},
      "proxy-rewrite": {
        "regex_uri": ["^/api/purchase/(.*)", "/api/purchase/$1"]
      }
    }
  }'
echo ""

# 10. 创建销售模块路由
echo "[14/16] 创建销售模块路由..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/sale-orders" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/sale/*",
    "methods": ["GET", "POST", "PUT", "DELETE"],
    "upstream_id": "sale",
    "plugins": {
      "jwt-auth-verify": {
        "secret_key": "erp_auth_secret_key_2026_production",
        "bypass_uris": []
      },
      "tenant-id-conversion": {
        "redis_host": "host.docker.internal",
        "redis_port": 6379,
        "auth_service_url": "http://'${WINDOWS_HOST_IP}':8081",
        "cache_ttl": 86400
      },
      "cors": {},
      "proxy-rewrite": {
        "regex_uri": ["^/api/sale/(.*)", "/api/sale/$1"]
      }
    }
  }'
echo ""

# 11. 创建库存模块路由
echo "[15/16] 创建库存模块路由..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/inventory" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/inventory/*",
    "methods": ["GET", "POST", "PUT", "DELETE"],
    "upstream_id": "inventory",
    "plugins": {
      "jwt-auth-verify": {
        "secret_key": "erp_auth_secret_key_2026_production",
        "bypass_uris": []
      },
      "tenant-id-conversion": {
        "redis_host": "host.docker.internal",
        "redis_port": 6379,
        "auth_service_url": "http://'${WINDOWS_HOST_IP}':8081",
        "cache_ttl": 86400
      },
      "cors": {},
      "proxy-rewrite": {
        "regex_uri": ["^/api/inventory/(.*)", "/api/inventory/$1"]
      }
    }
  }'
echo ""

# 12. 创建财务模块路由
echo "[16/16] 创建财务模块路由..."
curl -X PUT "${APISIX_ADMIN_URL}/routes/finance" \
  -H "X-API-KEY: ${ADMIN_KEY}" \
  -d '{
    "uri": "/api/finance/*",
    "methods": ["GET", "POST", "PUT", "DELETE"],
    "upstream_id": "finance",
    "plugins": {
      "jwt-auth-verify": {
        "secret_key": "erp_auth_secret_key_2026_production",
        "bypass_uris": []
      },
      "tenant-id-conversion": {
        "redis_host": "host.docker.internal",
        "redis_port": 6379,
        "auth_service_url": "http://'${WINDOWS_HOST_IP}':8081",
        "cache_ttl": 86400
      },
      "cors": {},
      "proxy-rewrite": {
        "regex_uri": ["^/api/finance/(.*)", "/api/finance/$1"]
      }
    }
  }'
echo ""

echo "=========================================="
echo "APISIX 路由配置完成！"
echo "=========================================="
echo ""
echo "测试命令："
echo "curl -H \"X-Tenant-Id: TENANT001\" http://localhost:9080/api/purchase/orders"
echo ""
