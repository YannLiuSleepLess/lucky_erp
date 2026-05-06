-- =====================================================
-- 租户1初始化数据：部门 + 用户
-- 所有用户默认密码: 123456 (已使用BCrypt加密)
-- =====================================================

-- =====================================================
-- 1. 插入部门数据 (tenant_id = 1)
-- =====================================================

-- 顶级部门
INSERT INTO prod.dept (id, tenant_id, create_time, update_time, created_by, updated_by, deleted, dept_name, manager, contact, parent_id)
VALUES 
(1000000001, 1, NOW(), NULL, 1, NULL, 0, '总公司', '张三', '13800000001', NULL),
(1000000002, 1, NOW(), NULL, 1, NULL, 0, '研发部', '李四', '13800000002', 1000000001),
(1000000003, 1, NOW(), NULL, 1, NULL, 0, '销售部', '王五', '13800000003', 1000000001),
(1000000004, 1, NOW(), NULL, 1, NULL, 0, '财务部', '赵六', '13800000004', 1000000001),
(1000000005, 1, NOW(), NULL, 1, NULL, 0, '人力资源部', '孙七', '13800000005', 1000000001),
(1000000011, 1, NOW(), NULL, 1, NULL, 0, '采购部', '冯十五', '13800000015', 1000000001),
(1000000012, 1, NOW(), NULL, 1, NULL, 0, '库存管理部', '褚十六', '13800000016', 1000000001);

-- 研发部下级部门
INSERT INTO prod.dept (id, tenant_id, create_time, update_time, created_by, updated_by, deleted, dept_name, manager, contact, parent_id)
VALUES 
(1000000006, 1, NOW(), NULL, 1, NULL, 0, '前端开发组', '周八', '13800000006', 1000000002),
(1000000007, 1, NOW(), NULL, 1, NULL, 0, '后端开发组', '吴九', '13800000007', 1000000002),
(1000000008, 1, NOW(), NULL, 1, NULL, 0, '测试组', '郑十', '13800000008', 1000000002);

-- 销售部下级部门
INSERT INTO prod.dept (id, tenant_id, create_time, update_time, created_by, updated_by, deleted, dept_name, manager, contact, parent_id)
VALUES 
(1000000009, 1, NOW(), NULL, 1, NULL, 0, '华东销售区', '陈十一', '13800000009', 1000000003),
(1000000010, 1, NOW(), NULL, 1, NULL, 0, '华南销售区', '林十二', '13800000010', 1000000003);

-- 采购部下级部门
INSERT INTO prod.dept (id, tenant_id, create_time, update_time, created_by, updated_by, deleted, dept_name, manager, contact, parent_id)
VALUES 
(1000000013, 1, NOW(), NULL, 1, NULL, 0, '供应商管理组', '卫十七', '13800000017', 1000000011),
(1000000014, 1, NOW(), NULL, 1, NULL, 0, '采购执行组', '蒋十八', '13800000018', 1000000011);

-- 库存管理部下级部门
INSERT INTO prod.dept (id, tenant_id, create_time, update_time, created_by, updated_by, deleted, dept_name, manager, contact, parent_id)
VALUES 
(1000000015, 1, NOW(), NULL, 1, NULL, 0, '入库管理组', '沈十九', '13800000019', 1000000012),
(1000000016, 1, NOW(), NULL, 1, NULL, 0, '出库管理组', '韩二十', '13800000020', 1000000012),
(1000000017, 1, NOW(), NULL, 1, NULL, 0, '盘点管理组', '杨二一', '13800000021', 1000000012);

-- =====================================================
-- 2. 插入用户数据 (tenant_id = 1)
-- 密码均为 BCrypt 加密后的 "123456"
-- BCrypt hash: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- =====================================================

INSERT INTO prod."user" (id, tenant_id, create_time, update_time, created_by, updated_by, deleted, name, phone, email, gender, status, dept_id, account, password, login_status)
VALUES 
-- 总公司管理员
(2000000001, 1, NOW(), NULL, 1, NULL, 0, '张三', '13800000001', 'zhangsan@erp.com', 1, 1, 1000000001, 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),

-- 研发部用户
(2000000002, 1, NOW(), NULL, 1, NULL, 0, '李四', '13800000002', 'lisi@erp.com', 1, 1, 1000000002, 'dev_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000003, 1, NOW(), NULL, 1, NULL, 0, '周八', '13800000006', 'zhouba@erp.com', 1, 1, 1000000006, 'frontend_dev1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000004, 1, NOW(), NULL, 1, NULL, 0, '吴九', '13800000007', 'wujiu@erp.com', 1, 1, 1000000007, 'backend_dev1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000005, 1, NOW(), NULL, 1, NULL, 0, '郑十', '13800000008', 'zhengshi@erp.com', 2, 1, 1000000008, 'tester1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),

-- 销售部用户
(2000000006, 1, NOW(), NULL, 1, NULL, 0, '王五', '13800000003', 'wangwu@erp.com', 1, 1, 1000000003, 'sales_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000007, 1, NOW(), NULL, 1, NULL, 0, '陈十一', '13800000009', 'chenshiyi@erp.com', 1, 1, 1000000009, 'sales_east1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000008, 1, NOW(), NULL, 1, NULL, 0, '林十二', '13800000010', 'linshier@erp.com', 2, 1, 1000000010, 'sales_south1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),

-- 财务部用户
(2000000009, 1, NOW(), NULL, 1, NULL, 0, '赵六', '13800000004', 'zhaoliu@erp.com', 1, 1, 1000000004, 'finance_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000010, 1, NOW(), NULL, 1, NULL, 0, '钱十三', '13800000013', 'qianshisan@erp.com', 2, 1, 1000000004, 'accountant1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),

-- 人力资源部用户
(2000000011, 1, NOW(), NULL, 1, NULL, 0, '孙七', '13800000005', 'sunqi@erp.com', 1, 1, 1000000005, 'hr_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000012, 1, NOW(), NULL, 1, NULL, 0, '李十四', '13800000014', 'lishisi@erp.com', 2, 1, 1000000005, 'hr_specialist1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),

-- 采购部用户
(2000000013, 1, NOW(), NULL, 1, NULL, 0, '冯十五', '13800000015', 'fengshiwu@erp.com', 1, 1, 1000000011, 'purchase_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000014, 1, NOW(), NULL, 1, NULL, 0, '卫十七', '13800000017', 'weishiqi@erp.com', 1, 1, 1000000013, 'supplier_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000015, 1, NOW(), NULL, 1, NULL, 0, '蒋十八', '13800000018', 'jiangshiba@erp.com', 2, 1, 1000000014, 'purchase_buyer1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000016, 1, NOW(), NULL, 1, NULL, 0, '朱二二', '13800000022', 'zhuerer@erp.com', 1, 1, 1000000014, 'purchase_buyer2', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),

-- 库存管理部用户
(2000000017, 1, NOW(), NULL, 1, NULL, 0, '褚十六', '13800000016', 'chushiliu@erp.com', 1, 1, 1000000012, 'inventory_manager', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000018, 1, NOW(), NULL, 1, NULL, 0, '沈十九', '13800000019', 'shenshijiu@erp.com', 1, 1, 1000000015, 'inbound_clerk1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000019, 1, NOW(), NULL, 1, NULL, 0, '韩二十', '13800000020', 'hanshier@erp.com', 2, 1, 1000000016, 'outbound_clerk1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2000000020, 1, NOW(), NULL, 1, NULL, 0, '杨二一', '13800000021', 'yangeriyi@erp.com', 1, 1, 1000000017, 'stock_checker1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1);

-- =====================================================
-- 数据说明：
-- 1. 部门层级结构：
--    - 总公司 (1000000001)
--      - 研发部 (1000000002)
--        - 前端开发组 (1000000006)
--        - 后端开发组 (1000000007)
--        - 测试组 (1000000008)
--      - 销售部 (1000000003)
--        - 华东销售区 (1000000009)
--        - 华南销售区 (1000000010)
--      - 财务部 (1000000004)
--      - 人力资源部 (1000000005)
--      - 采购部 (1000000011)
--        - 供应商管理组 (1000000013)
--        - 采购执行组 (1000000014)
--      - 库存管理部 (1000000012)
--        - 入库管理组 (1000000015)
--        - 出库管理组 (1000000016)
--        - 盘点管理组 (1000000017)
--
-- 2. 用户账号列表（密码均为 123456）：
--    - admin (总公司管理员)
--    - dev_manager (研发部经理)
--    - frontend_dev1 (前端开发)
--    - backend_dev1 (后端开发)
--    - tester1 (测试工程师)
--    - sales_manager (销售经理)
--    - sales_east1 (华东销售)
--    - sales_south1 (华南销售)
--    - finance_manager (财务经理)
--    - accountant1 (会计)
--    - hr_manager (人事经理)
--    - hr_specialist1 (人事专员)
--    - purchase_manager (采购经理)
--    - supplier_manager (供应商管理员)
--    - purchase_buyer1、purchase_buyer2 (采购员)
--    - inventory_manager (库存经理)
--    - inbound_clerk1 (入库员)
--    - outbound_clerk1 (出库员)
--    - stock_checker1 (盘点员)
--
-- 3. 性别字段：1-男，2-女
-- 4. 状态字段：1-正常，0-禁用
-- 5. 登录状态：1-允许登录，0-禁止登录
-- =====================================================
