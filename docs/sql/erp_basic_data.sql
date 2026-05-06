-- ============================================
-- 基础数据服务测试数据初始化脚本
-- 租户ID: 1（根据实际情况修改）
-- ============================================

-- ============================================
-- 1. 供应商数据
-- ============================================
INSERT INTO prod.supplier (id, tenant_id, create_time, update_time, created_by, updated_by, deleted,
    supplier_name, supplier_code, main_category, settlement_method, supply_cycle, taxpayer_type,
    contact_person, contact_phone, address, cooperation_status, credit_rating, unified_social_credit_code, status)
VALUES
(1001, 1, NOW(), NULL, 1, NULL, 0,
    '华为技术有限公司', 'SUPPLIER-HW', '电子元器件', '月结', '15天', '一般纳税人',
    '张经理', '13800138001', '深圳市龙岗区坂田街道', 1, 'A', '91440300705400123X', 1),
(1002, 1, NOW(), NULL, 1, NULL, 0,
    '联想集团有限公司', 'SUPPLIER-LX', '计算机设备', '月结', '7天', '一般纳税人',
    '李经理', '13800138002', '北京市海淀区上地', 1, 'A', '91110000705400124Y', 1),
(1003, 1, NOW(), NULL, 1, NULL, 0,
    '戴尔（中国）有限公司', 'SUPPLIER-DELL', '计算机设备', '季结', '30天', '一般纳税人',
    '王经理', '13800138003', '福建省厦门市', 1, 'B', '91350200705400125Z', 1);

-- ============================================
-- 2. 物料数据
-- ============================================
INSERT INTO prod.material (id, tenant_id, create_time, update_time, created_by, updated_by, deleted,
    material_name, material_code, spec, unit, price, category, brand, purchase_reference_price, sale_reference_price, remark, status)
VALUES
(2001, 1, NOW(), NULL, 1, NULL, 0,
    'ThinkPad X1 Carbon', 'MAT-TP-X1', '14寸/i7/16G/512G', '台', 9999.00, '笔记本电脑', '联想', 7500.00, 10999.00, '商务笔记本', 1),
(2002, 1, NOW(), NULL, 1, NULL, 0,
    '华为MateBook Pro', 'MAT-HW-MB', '14寸/i5/16G/512G', '台', 6999.00, '笔记本电脑', '华为', 5500.00, 7999.00, '轻薄本', 1),
(2003, 1, NOW(), NULL, 1, NULL, 0,
    '戴尔XPS 15', 'MAT-DELL-XPS', '15.6寸/i7/32G/1TB', '台', 12999.00, '笔记本电脑', '戴尔', 9800.00, 13999.00, '高性能本', 1),
(2004, 1, NOW(), NULL, 1, NULL, 0,
    '罗技MX Master 3鼠标', 'MAT-LOGI-MX3', '无线蓝牙', '个', 599.00, '电脑配件', '罗技', 400.00, 699.00, '人体工学鼠标', 1),
(2005, 1, NOW(), NULL, 1, NULL, 0,
    '机械革命深海泰坦', 'MAT-MECHREVO', '16寸/i7/16G/512G/RTX3060', '台', 7499.00, '游戏本', '机械革命', 6000.00, 8499.00, '游戏笔记本', 1);

-- ============================================
-- 3. 物料供应商关系
-- ============================================
INSERT INTO prod.material_supplier_relation (id, tenant_id, create_time, update_time, created_by, updated_by, deleted,
    material_id, supplier_id, supply_price, delivery_days, is_default, status)
VALUES
(3001, 1, NOW(), NULL, 1, NULL, 0, 2001, 1002, 7500.00, 7, 1, 1),  -- ThinkPad -> 联想
(3002, 1, NOW(), NULL, 1, NULL, 0, 2002, 1001, 5500.00, 15, 1, 1),  -- MateBook -> 华为
(3003, 1, NOW(), NULL, 1, NULL, 0, 2003, 1003, 9800.00, 30, 1, 1),  -- XPS 15 -> 戴尔
(3004, 1, NOW(), NULL, 1, NULL, 0, 2004, 1002, 400.00, 7, 1, 1);    -- 鼠标 -> 联想

-- ============================================
-- 4. 客户数据
-- ============================================
INSERT INTO prod.customer (id, tenant_id, create_time, update_time, created_by, updated_by, deleted,
    customer_name, customer_code, industry, settlement_method, reconciliation_cycle, contact_person,
    contact_phone, address, remark, credit_rating, unified_social_credit_code, status)
VALUES
(4001, 1, NOW(), NULL, 1, NULL, 0,
    '腾讯科技有限公司', 'CUST-TENCENT', '互联网', '月结', '30天', '赵经理', '13900139001',
    '深圳市南山区科技园', '大客户', 'AAA', '91440300705400200A', 1),
(4002, 1, NOW(), NULL, 1, NULL, 0,
    '阿里巴巴集团', 'CUST-ALIBABA', '互联网', '月结', '30天', '钱经理', '13900139002',
    '杭州市西湖区', '战略合作', 'AAA', '91330100705400201B', 1),
(4003, 1, NOW(), NULL, 1, NULL, 0,
    '某中小型企业', 'CUST-SME01', '制造业', '现结', '-', '孙经理', '13900139003',
    '上海市浦东新区', '普通客户', 'B', '91310115705400202C', 1);

-- ============================================
-- 5. 仓库数据
-- ============================================
INSERT INTO prod.warehouse (id, tenant_id, create_time, update_time, created_by, updated_by, deleted,
    warehouse_name, warehouse_code, region, address, manager, contact_phone, storage_capacity, allow_negative_inventory, status)
VALUES
(5001, 1, NOW(), NULL, 1, NULL, 0,
    '深圳主仓库', 'WH-SZ-MAIN', '华南', '深圳市龙岗区坂田街道物流园', '仓库主管A', '0755-88880001', 10000.00, 0, 1),
(5002, 1, NOW(), NULL, 1, NULL, 0,
    '北京分仓库', 'WH-BJ-BRANCH', '华北', '北京市朝阳区物流基地', '仓库主管B', '010-88880002', 5000.00, 0, 1),
(5003, 1, NOW(), NULL, 1, NULL, 0,
    '上海分仓库', 'WH-SH-BRANCH', '华东', '上海市浦东新区物流园', '仓库主管C', '021-88880003', 5000.00, 1, 1);

-- ============================================
-- 执行完成提示
-- ============================================
SELECT '基础数据初始化完成！' AS message;
SELECT
    (SELECT COUNT(*) FROM prod.supplier) AS supplier_count,
    (SELECT COUNT(*) FROM prod.material) AS material_count,
    (SELECT COUNT(*) FROM prod.material_supplier_relation) AS relation_count,
    (SELECT COUNT(*) FROM prod.customer) AS customer_count,
    (SELECT COUNT(*) FROM prod.warehouse) AS warehouse_count;
