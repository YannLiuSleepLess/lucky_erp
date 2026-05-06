local core = require("apisix.core")
local redis = require("resty.redis")
local http = require("resty.http")
local json = require("cjson")

local plugin_name = "tenant-id-conversion"

local schema = {
    type = "object",
    properties = {
        redis_host = {type = "string", default = "redis"},
        redis_port = {type = "integer", default = 6379},
        redis_password = {type = "string", default = ""},
        auth_service_url = {type = "string", default = "http://erp-auth-center:8080"},
        cache_ttl = {type = "integer", default = 86400},  -- 24小时
        tenant_header = {type = "string", default = "X-Tenant-Id"}
    },
    required = {"auth_service_url"}
}

local _M = {
    version = 1.0,
    priority = 1000,  -- 高优先级，在其他插件之前执行
    name = plugin_name,
    schema = schema
}

function _M.check_schema(conf)
    return core.schema.check(schema, conf)
end

-- 从 Redis 缓存获取 tenant_id
local get_tenant_id_from_cache
local cache_tenant_id
local query_tenant_id_from_auth_service

function _M.rewrite(conf, ctx)
    local tenant_custom_id = core.request.header(ctx, conf.tenant_header)
    
    -- 如果没有传递租户ID，直接返回
    if not tenant_custom_id or tenant_custom_id == "" then
        core.log.warn("请求缺少租户ID, URI: ", ctx.var.uri)
        return
    end
    
    -- 尝试从 Redis 缓存获取 tenant_id
    local tenant_id = get_tenant_id_from_cache(conf, tenant_custom_id)
    
    if tenant_id then
        -- 缓存命中，直接修改请求头
        core.log.info("缓存命中 - customId: ", tenant_custom_id, ", tenantId: ", tenant_id)
        core.request.set_header(ctx, conf.tenant_header, tostring(tenant_id))
        return
    end
    
    -- 缓存未命中，调用 auth-center 服务查询
    core.log.info("缓存未命中，查询认证服务 - customId: ", tenant_custom_id)
    
    tenant_id, error_type = query_tenant_id_from_auth_service(conf, tenant_custom_id)
    
    if not tenant_id then
        if error_type == "SERVICE_UNAVAILABLE" then
            -- 认证服务不可用，直接返回 503
            core.log.error("认证服务不可用 - customId: ", tenant_custom_id)
            core.response.exit(503, json.encode({
                code = 503,
                message = "认证服务暂时不可用，请稍后重试"
            }))
        else
            -- 租户确实不存在
            core.log.error("租户不存在或查询失败 - customId: ", tenant_custom_id)
            core.response.exit(403, json.encode({
                code = 403,
                message = "租户不存在或已被禁用"
            }))
        end
        return
    end

    -- 存入 Redis 缓存
    cache_tenant_id(conf, tenant_custom_id, tenant_id)
    
    -- 修改请求头为 Long 型 tenant_id
    core.request.set_header(ctx, conf.tenant_header, tostring(tenant_id))
    
    core.log.info("租户ID转换完成 - customId: ", tenant_custom_id, ", tenantId: ", tenant_id, ", URI: ", ctx.var.uri)
end

-- 从 Redis 缓存获取 tenant_id
get_tenant_id_from_cache = function(conf, tenant_custom_id)
    local red = redis:new()
    red:set_timeout(1000)
    
    local ok, err = red:connect(conf.redis_host, conf.redis_port)
    if not ok then
        core.log.error("Redis 连接失败: ", err)
        return nil
    end
    
    -- 如果有密码，进行认证
    if conf.redis_password and conf.redis_password ~= "" then
        local auth_ok, auth_err = red:auth(conf.redis_password)
        if not auth_ok then
            core.log.error("Redis 认证失败: ", auth_err)
            red:close()
            return nil
        end
    end
    
    local cache_key = "tenant:id:custom:" .. tenant_custom_id
    local tenant_id, err = red:get(cache_key)
    
    red:close()
    
    if err or not tenant_id or tenant_id == ngx.null then
        return nil
    end
    
    return tonumber(tenant_id)
end

-- 缓存 tenant_id 到 Redis
cache_tenant_id = function(conf, tenant_custom_id, tenant_id)
    local red = redis:new()
    red:set_timeout(1000)
    
    local ok, err = red:connect(conf.redis_host, conf.redis_port)
    if not ok then
        core.log.error("Redis 连接失败: ", err)
        return
    end
    
    -- 如果有密码，进行认证
    if conf.redis_password and conf.redis_password ~= "" then
        red:auth(conf.redis_password)
    end
    
    local cache_key = "tenant:id:custom:" .. tenant_custom_id
    local set_ok, set_err = red:setex(cache_key, conf.cache_ttl, tostring(tenant_id))
    
    if not set_ok then
        core.log.error("缓存租户ID失败: ", set_err)
    else
        core.log.debug("缓存租户ID成功 - customId: ", tenant_custom_id, ", tenantId: ", tenant_id)
    end
    
    red:close()
end

-- 调用 auth-center 服务查询 tenant_id
query_tenant_id_from_auth_service = function(conf, tenant_custom_id)
    local httpc = http.new()
    httpc:set_timeout(5000)  -- 5秒超时
    
    -- 使用自定义ID查询接口
    local url = conf.auth_service_url .. "/api/auth/tenant/custom-id/" .. tenant_custom_id
    
    local res, err = httpc:request_uri(url, {
        method = "GET",
        headers = {
            ["Content-Type"] = "application/json"
        }
    })
    
    if not res then
        core.log.error("调用认证服务失败（服务可能不可用）: ", err, ", customId: ", tenant_custom_id)
        -- 返回特殊标记，表示服务不可用而非租户不存在
        return nil, "SERVICE_UNAVAILABLE"
    end
    
    if res.status ~= 200 then
        core.log.error("认证服务返回错误状态码: ", res.status, ", customId: ", tenant_custom_id)
        return nil, "SERVICE_UNAVAILABLE"
    end
    
    -- 解析响应
    local body, parse_err = json.decode(res.body)
    if parse_err or not body then
        core.log.error("解析响应失败: ", parse_err)
        return nil, "SERVICE_UNAVAILABLE"
    end
    
    -- 检查响应格式
    if body.code ~= 200 or not body.data then
        core.log.warn("租户不存在 - customId: ", tenant_custom_id)
        return nil, "TENANT_NOT_FOUND"
    end
    
    -- 提取 tenant_id
    local tenant_id = body.data.id
    if not tenant_id then
        core.log.error("响应中缺少 id 字段")
        return nil, "SERVICE_UNAVAILABLE"
    end
    
    return tonumber(tenant_id), nil
end

return _M
