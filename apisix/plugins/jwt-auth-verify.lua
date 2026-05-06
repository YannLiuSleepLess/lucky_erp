local core = require("apisix.core")
local jwt = require("resty.jwt")
local json = require("cjson")

local plugin_name = "jwt-auth-verify"

local schema = {
    type = "object",
    properties = {
        secret_key = {type = "string", default = "erp_auth_secret_key_2026_production"},
        auth_header = {type = "string", default = "Authorization"},
        user_id_header = {type = "string", default = "X-User-Id"},
        tenant_id_header = {type = "string", default = "X-Tenant-Id"},
        account_header = {type = "string", default = "X-User-Account"},
        bypass_uris = {
            type = "array",
            items = {type = "string"},
            default = {"/api/auth/login", "/api/auth/refresh-token", "/api/auth/captcha"}
        }
    },
    required = {"secret_key"}
}

local _M = {
    version = 1.0,
    priority = 900,  -- 在租户转换插件之后执行
    name = plugin_name,
    schema = schema
}

function _M.check_schema(conf)
    return core.schema.check(schema, conf)
end

-- 检查URI是否需要绕过认证
local function is_bypass_uri(uri, bypass_uris)
    for _, pattern in ipairs(bypass_uris) do
        if uri == pattern or string.match(uri, pattern) then
            return true
        end
    end
    return false
end

-- 验证JWT Token
local function verify_token(token, secret_key)
    local jwt_obj = jwt:load_jwt(token)
    
    if not jwt_obj.valid then
        core.log.error("JWT Token格式无效: ", jwt_obj.reason)
        return nil, "Token格式无效"
    end
    
    local verified = jwt:verify_jwt_obj(secret_key, jwt_obj)
    
    if not verified then
        core.log.error("JWT Token验证失败: ", jwt_obj.reason)
        return nil, "Token验证失败"
    end
    
    -- 检查Token是否过期
    local payload = jwt_obj.payload
    if payload.exp and payload.exp < ngx.time() then
        core.log.warn("JWT Token已过期")
        return nil, "Token已过期"
    end
    
    return payload, nil
end

function _M.access(conf, ctx)
    local uri = ctx.var.uri
    
    -- 检查是否需要绕过认证
    if is_bypass_uri(uri, conf.bypass_uris) then
        core.log.debug("URI绕过认证: ", uri)
        return
    end
    
    -- 获取Authorization头
    local auth_header = core.request.header(ctx, conf.auth_header)
    
    if not auth_header then
        core.log.warn("缺少认证头: ", conf.auth_header)
        core.response.exit(401, json.encode({
            code = 401,
            message = "缺少认证信息"
        }))
        return
    end
    
    -- 提取Token
    local token = nil
    if string.sub(auth_header, 1, 7) == "Bearer " then
        token = string.sub(auth_header, 8)
    else
        token = auth_header
    end
    
    if not token or token == "" then
        core.log.warn("Token为空")
        core.response.exit(401, json.encode({
            code = 401,
            message = "Token为空"
        }))
        return
    end
    
    -- 验证Token
    local payload, err = verify_token(token, conf.secret_key)
    
    if not payload then
        core.log.error("Token验证失败: ", err)
        core.response.exit(401, json.encode({
            code = 401,
            message = err or "Token无效或已过期"
        }))
        return
    end
    
    -- 提取用户信息
    local user_id = payload.id
    local tenant_id = payload.tenantId
    local account = payload.account
    
    if not user_id or not tenant_id then
        core.log.error("Token中缺少必要字段: id或tenantId")
        core.response.exit(401, json.encode({
            code = 401,
            message = "Token信息不完整"
        }))
        return
    end
    
    -- 将用户信息添加到请求头,传递给后端服务
    core.request.set_header(ctx, conf.user_id_header, tostring(user_id))
    core.request.set_header(ctx, conf.tenant_id_header, tostring(tenant_id))
    
    if account then
        core.request.set_header(ctx, conf.account_header, tostring(account))
    end
    
    -- 可选:将完整的payload作为JSON传递(供高级场景使用)
    -- core.request.set_header(ctx, "X-User-Payload", json.encode(payload))
    
    core.log.info("JWT认证成功 - userId: ", user_id, ", tenantId: ", tenant_id, ", URI: ", uri)
end

return _M
