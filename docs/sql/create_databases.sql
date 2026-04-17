-- =====================================================
-- lucky_erp 数据库初始化脚本
-- PostgreSQL 建库及 Schema 创建
-- 每个微服务一个数据库，每个数据库包含 dev/sit/uat/prod 四个 Schema
-- =====================================================

-- =====================================================
-- 1. erp_auth (认证中心)
-- =====================================================
CREATE DATABASE erp_auth
    WITH OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'zh_CN.UTF-8'
    LC_CTYPE = 'zh_CN.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE erp_auth IS 'lucky_erp 认证中心数据库';

-- 连接 erp_auth 数据库创建 Schema
\c erp_auth

-- 创建四个环境 Schema
CREATE SCHEMA IF NOT EXISTS dev AUTHORIZATION postgres;
COMMENT ON SCHEMA dev IS '开发环境';

CREATE SCHEMA IF NOT EXISTS sit AUTHORIZATION postgres;
COMMENT ON SCHEMA sit IS '系统集成测试环境';

CREATE SCHEMA IF NOT EXISTS uat AUTHORIZATION postgres;
COMMENT ON SCHEMA uat IS '用户验收测试环境';

CREATE SCHEMA IF NOT EXISTS prod AUTHORIZATION postgres;
COMMENT ON SCHEMA prod IS '生产环境';


-- =====================================================
-- 2. erp_basic (基础数据)
-- =====================================================
CREATE DATABASE erp_basic
    WITH OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'zh_CN.UTF-8'
    LC_CTYPE = 'zh_CN.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE erp_basic IS 'lucky_erp 基础数据数据库';

\c erp_basic

CREATE SCHEMA IF NOT EXISTS dev AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS sit AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS uat AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS prod AUTHORIZATION postgres;


-- =====================================================
-- 3. erp_purchase (采购管理)
-- =====================================================
CREATE DATABASE erp_purchase
    WITH OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'zh_CN.UTF-8'
    LC_CTYPE = 'zh_CN.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE erp_purchase IS 'lucky_erp 采购管理数据库';

\c erp_purchase

CREATE SCHEMA IF NOT EXISTS dev AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS sit AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS uat AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS prod AUTHORIZATION postgres;


-- =====================================================
-- 4. erp_inventory (库存管理)
-- =====================================================
CREATE DATABASE erp_inventory
    WITH OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'zh_CN.UTF-8'
    LC_CTYPE = 'zh_CN.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE erp_inventory IS 'lucky_erp 库存管理数据库';

\c erp_inventory

CREATE SCHEMA IF NOT EXISTS dev AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS sit AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS uat AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS prod AUTHORIZATION postgres;


-- =====================================================
-- 5. erp_sale (销售管理)
-- =====================================================
CREATE DATABASE erp_sale
    WITH OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'zh_CN.UTF-8'
    LC_CTYPE = 'zh_CN.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE erp_sale IS 'lucky_erp 销售管理数据库';

\c erp_sale

CREATE SCHEMA IF NOT EXISTS dev AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS sit AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS uat AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS prod AUTHORIZATION postgres;


-- =====================================================
-- 6. erp_finance (财务管理)
-- =====================================================
CREATE DATABASE erp_finance
    WITH OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'zh_CN.UTF-8'
    LC_CTYPE = 'zh_CN.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE erp_finance IS 'lucky_erp 财务管理数据库';

\c erp_finance

CREATE SCHEMA IF NOT EXISTS dev AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS sit AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS uat AUTHORIZATION postgres;
CREATE SCHEMA IF NOT EXISTS prod AUTHORIZATION postgres;


-- =====================================================
-- 完成提示
-- =====================================================
DO $$
BEGIN
    RAISE NOTICE '========================================';
    RAISE NOTICE 'lucky_erp 数据库初始化完成！';
    RAISE NOTICE '已创建 6 个数据库：';
    RAISE NOTICE '  1. erp_auth     (认证中心)';
    RAISE NOTICE '  2. erp_basic    (基础数据)';
    RAISE NOTICE '  3. erp_purchase (采购管理)';
    RAISE NOTICE '  4. erp_inventory(库存管理)';
    RAISE NOTICE '  5. erp_sale     (销售管理)';
    RAISE NOTICE '  6. erp_finance  (财务管理)';
    RAISE NOTICE '';
    RAISE NOTICE '每个数据库包含 4 个 Schema：';
    RAISE NOTICE '  - dev  (开发环境)';
    RAISE NOTICE '  - sit  (系统集成测试)';
    RAISE NOTICE '  - uat  (用户验收测试)';
    RAISE NOTICE '  - prod (生产环境)';
    RAISE NOTICE '========================================';
END $$;
