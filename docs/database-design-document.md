# 分布式进销存ERP系统 - 数据库设计文档

## 1. 系统权限上下文

### ER 图

```mermaid
erDiagram
    tenant ||--o{ user : contains
    tenant ||--o{ role : contains
    tenant ||--o{ menu : contains
    tenant ||--o{ dept : contains
    user }o--|| dept : belongs_to
    user ||--o{ user_role : has
    role ||--o{ user_role : has
    role ||--o{ role_menu : has
    menu ||--o{ role_menu : has
    menu ||--o{ menu : parent_child
    dept ||--o{ dept : parent_child
    
    tenant {
        BIGINT id PK
        BIGINT tenant_id
        VARCHAR tenant_name
        VARCHAR tenant_code
        TINYINT status
    }
    user {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR name
        VARCHAR account
        VARCHAR password
        BIGINT dept_id FK
        TINYINT status
    }
    role {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR role_code
        VARCHAR role_name
        TINYINT status
    }
    menu {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR menu_name
        TINYINT menu_type
        BIGINT parent_id FK
    }
    dept {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR dept_name
        BIGINT parent_id FK
    }
    user_role {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT role_id FK
    }
    role_menu {
        BIGINT id PK
        BIGINT role_id FK
        BIGINT menu_id FK
    }
```

### 1.1 用户表 (user)

#### 表说明：存储用户基本信息和登录信息

| 字段名          | 类型           | 说明   | 约束                 |
|--------------|--------------|------|--------------------|
| id           | BIGINT       | 主键   | PRIMARY KEY        |
| tenant_id    | BIGINT       | 租户ID | NOT NULL           |
| create_time  | DATETIME     | 创建时间 | NOT NULL           |
| update_time  | DATETIME     | 更新时间 |                    |
| created_by   | BIGINT       | 创建人  | NOT NULL           |
| updated_by   | BIGINT       | 更新人  |                    |
| deleted      | TINYINT      | 删除标记 | NOT NULL DEFAULT 0 |
| name         | VARCHAR(50)  | 姓名   | NOT NULL           |
| phone        | VARCHAR(20)  | 手机号  |                    |
| email        | VARCHAR(100) | 邮箱   |                    |
| gender       | TINYINT      | 性别   |                    |
| status       | TINYINT      | 状态   |                    |
| dept_id      | BIGINT       | 部门ID |                    |
| account      | VARCHAR(50)  | 账号   | NOT NULL           |
| password     | VARCHAR(100) | 密码   | NOT NULL           |
| login_status | TINYINT      | 登录状态 |                    |

**索引**:

- idx_user_account: 基于 account 的索引

### 1.2 角色表 (role)

#### 表说明：存储角色信息

| 字段名             | 类型           | 说明   | 约束                 |
|-----------------|--------------|------|--------------------|
| id              | BIGINT       | 主键   | PRIMARY KEY        |
| tenant_id       | BIGINT       | 租户ID | NOT NULL           |
| create_time     | DATETIME     | 创建时间 | NOT NULL           |
| update_time     | DATETIME     | 更新时间 |                    |
| created_by      | BIGINT       | 创建人  | NOT NULL           |
| updated_by      | BIGINT       | 更新人  |                    |
| deleted         | TINYINT      | 删除标记 | NOT NULL DEFAULT 0 |
| role_code       | VARCHAR(50)  | 角色编码 | NOT NULL           |
| role_name       | VARCHAR(50)  | 角色名称 | NOT NULL           |
| role_desc       | VARCHAR(200) | 角色描述 |                    |
| permission_flag | VARCHAR(100) | 权限标识 |                    |
| status          | TINYINT      | 状态   |                    |

### 1.3 菜单表 (menu)

#### 表说明：存储菜单信息

| 字段名             | 类型           | 说明    | 约束                 |
|-----------------|--------------|-------|--------------------|
| id              | BIGINT       | 主键    | PRIMARY KEY        |
| tenant_id       | BIGINT       | 租户ID  | NOT NULL           |
| create_time     | DATETIME     | 创建时间  | NOT NULL           |
| update_time     | DATETIME     | 更新时间  |                    |
| created_by      | BIGINT       | 创建人   | NOT NULL           |
| updated_by      | BIGINT       | 更新人   |                    |
| deleted         | TINYINT      | 删除标记  | NOT NULL DEFAULT 0 |
| menu_name       | VARCHAR(50)  | 菜单名称  | NOT NULL           |
| menu_type       | TINYINT      | 菜单类型  | NOT NULL           |
| permission_flag | VARCHAR(100) | 权限标识  |                    |
| path            | VARCHAR(200) | 路径    |                    |
| icon            | VARCHAR(50)  | 图标    |                    |
| sort            | INT          | 排序    |                    |
| parent_id       | BIGINT       | 父菜单ID |                    |

### 1.4 部门表 (dept)

#### 表说明：存储部门信息

| 字段名         | 类型          | 说明    | 约束                 |
|-------------|-------------|-------|--------------------|
| id          | BIGINT      | 主键    | PRIMARY KEY        |
| tenant_id   | BIGINT      | 租户ID  | NOT NULL           |
| create_time | DATETIME    | 创建时间  | NOT NULL           |
| update_time | DATETIME    | 更新时间  |                    |
| created_by  | BIGINT      | 创建人   | NOT NULL           |
| updated_by  | BIGINT      | 更新人   |                    |
| deleted     | TINYINT     | 删除标记  | NOT NULL DEFAULT 0 |
| dept_name   | VARCHAR(50) | 部门名称  | NOT NULL           |
| manager     | VARCHAR(50) | 负责人   |                    |
| contact     | VARCHAR(20) | 联系方式  |                    |
| parent_id   | BIGINT      | 父部门ID |                    |

### 1.5 租户表 (tenant)

#### 表说明：存储租户信息

| 字段名              | 类型           | 说明      | 约束                 |
|------------------|--------------|---------|--------------------|
| id               | BIGINT       | 主键      | PRIMARY KEY        |
| tenant_id        | BIGINT       | 租户ID    | NOT NULL           |
| create_time      | DATETIME     | 创建时间    | NOT NULL           |
| update_time      | DATETIME     | 更新时间    |                    |
| created_by       | BIGINT       | 创建人     | NOT NULL           |
| updated_by       | BIGINT       | 更新人     |                    |
| deleted          | TINYINT      | 删除标记    | NOT NULL DEFAULT 0 |
| tenant_custom_id | VARCHAR(50)  | 租户自定义ID |                    |
| tenant_name      | VARCHAR(100) | 租户名称    | NOT NULL           |
| tenant_code      | VARCHAR(50)  | 租户代码    | NOT NULL           |
| contact          | VARCHAR(50)  | 联系人     |                    |
| contact_phone    | VARCHAR(20)  | 联系方式    |                    |
| status           | TINYINT      | 状态      |                    |

### 1.6 用户-角色中间表 (user_role)

#### 表说明：存储用户与角色的多对多关系

| 字段名         | 类型       | 说明   | 约束                                        |
|-------------|----------|------|-------------------------------------------|
| id          | BIGINT   | 主键   | PRIMARY KEY                               |
| tenant_id   | BIGINT   | 租户ID | NOT NULL                                  |
| create_time | DATETIME | 创建时间 | NOT NULL                                  |
| update_time | DATETIME | 更新时间 |                                           |
| created_by  | BIGINT   | 创建人  | NOT NULL                                  |
| updated_by  | BIGINT   | 更新人  |                                           |
| deleted     | TINYINT  | 删除标记 | NOT NULL DEFAULT 0                        |
| user_id     | BIGINT   | 用户ID | NOT NULL, FOREIGN KEY REFERENCES user(id) |
| role_id     | BIGINT   | 角色ID | NOT NULL, FOREIGN KEY REFERENCES role(id) |

**索引**:

- idx_user_role_user_id: 基于 user_id 的索引

### 1.7 角色-菜单中间表 (role_menu)

#### 表说明：存储角色与菜单的多对多关系

| 字段名         | 类型       | 说明   | 约束                                        |
|-------------|----------|------|-------------------------------------------|
| id          | BIGINT   | 主键   | PRIMARY KEY                               |
| tenant_id   | BIGINT   | 租户ID | NOT NULL                                  |
| create_time | DATETIME | 创建时间 | NOT NULL                                  |
| update_time | DATETIME | 更新时间 |                                           |
| created_by  | BIGINT   | 创建人  | NOT NULL                                  |
| updated_by  | BIGINT   | 更新人  |                                           |
| deleted     | TINYINT  | 删除标记 | NOT NULL DEFAULT 0                        |
| role_id     | BIGINT   | 角色ID | NOT NULL, FOREIGN KEY REFERENCES role(id) |
| menu_id     | BIGINT   | 菜单ID | NOT NULL, FOREIGN KEY REFERENCES menu(id) |

**索引**:

- idx_role_menu_role_id: 基于 role_id 的索引

### 1.8 领域事件发件箱表 (domain_event_outbox)

#### 表说明：用于实现可靠消息最终一致性，存储待发送的领域事件

| 字段名            | 类型           | 说明    | 约束                     |
|----------------|--------------|-------|------------------------|
| id             | BIGINT       | 主键    | PRIMARY KEY            |
| tenant_id      | BIGINT       | 租户ID  | NOT NULL               |
| event_id       | VARCHAR(64)  | 事件ID  | NOT NULL, UNIQUE       |
| event_type     | VARCHAR(100) | 事件类型  | NOT NULL               |
| aggregate_id   | BIGINT       | 聚合根ID | NOT NULL               |
| aggregate_type | VARCHAR(100) | 聚合根类型 |                        |
| event_data     | TEXT         | 事件数据  | NOT NULL               |
| routing_key    | VARCHAR(100) | 路由键   | NOT NULL               |
| status         | TINYINT      | 状态    | NOT NULL DEFAULT 0     |
| retry_count    | INT          | 重试次数  | DEFAULT 0              |
| error_message  | TEXT         | 错误信息  |                        |
| sent_at        | DATETIME     | 发送时间  |                        |
| create_time    | DATETIME     | 创建时间  | NOT NULL DEFAULT NOW() |
| update_time    | DATETIME     | 更新时间  |                        |
| created_by     | BIGINT       | 创建人   |                        |
| updated_by     | BIGINT       | 更新人   |                        |
| deleted        | TINYINT      | 删除标记  | NOT NULL DEFAULT 0     |

**索引**:

- idx_outbox_create_time: 基于 create_time 的索引
- idx_outbox_status: 基于 status 的索引
- idx_outbox_tenant: 基于 (tenant_id, status) 的复合索引

## 2. 基础数据上下文

### ER 图

```mermaid
erDiagram
    material ||--o{ material_supplier_relation : has
    supplier ||--o{ material_supplier_relation : supplies
    
    material {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR material_code
        VARCHAR material_name
        VARCHAR unit
        DECIMAL price
        TINYINT status
    }
    customer {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR customer_code
        VARCHAR customer_name
        VARCHAR contact_person
        TINYINT status
    }
    supplier {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR supplier_code
        VARCHAR supplier_name
        VARCHAR contact_person
        TINYINT cooperation_status
    }
    warehouse {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR warehouse_code
        VARCHAR warehouse_name
        VARCHAR manager
        TINYINT allow_negative_inventory
        TINYINT status
    }
    material_supplier_relation {
        BIGINT id PK
        BIGINT material_id FK
        BIGINT supplier_id FK
        DECIMAL supply_price
        INT delivery_days
        TINYINT is_default
        TINYINT status
    }
```

### 2.1 物料表 (material)

#### 表说明：存储物料基本信息

| 字段名                      | 类型            | 说明    | 约束                 |
|--------------------------|---------------|-------|--------------------|
| id                       | BIGINT        | 主键    | PRIMARY KEY        |
| tenant_id                | BIGINT        | 租户ID  | NOT NULL           |
| create_time              | DATETIME      | 创建时间  | NOT NULL           |
| update_time              | DATETIME      | 更新时间  |                    |
| created_by               | BIGINT        | 创建人   | NOT NULL           |
| updated_by               | BIGINT        | 更新人   |                    |
| deleted                  | TINYINT       | 删除标记  | NOT NULL DEFAULT 0 |
| material_name            | VARCHAR(100)  | 物料名称  | NOT NULL           |
| material_code            | VARCHAR(50)   | 物料编码  | NOT NULL           |
| spec                     | VARCHAR(100)  | 规格    |                    |
| unit                     | VARCHAR(20)   | 单位    | NOT NULL           |
| price                    | DECIMAL(10,2) | 单价    |                    |
| category                 | VARCHAR(50)   | 分类    |                    |
| brand                    | VARCHAR(50)   | 品牌    |                    |
| purchase_reference_price | DECIMAL(10,2) | 采购参考价 |                    |
| sale_reference_price     | DECIMAL(10,2) | 销售参考价 |                    |
| remark                   | VARCHAR(200)  | 备注    |                    |
| status                   | TINYINT       | 状态    |                    |

### 2.2 客户表 (customer)

#### 表说明：存储客户基本信息

| 字段名                        | 类型           | 说明       | 约束                 |
|----------------------------|--------------|----------|--------------------|
| id                         | BIGINT       | 主键       | PRIMARY KEY        |
| tenant_id                  | BIGINT       | 租户ID     | NOT NULL           |
| create_time                | DATETIME     | 创建时间     | NOT NULL           |
| update_time                | DATETIME     | 更新时间     |                    |
| created_by                 | BIGINT       | 创建人      | NOT NULL           |
| updated_by                 | BIGINT       | 更新人      |                    |
| deleted                    | TINYINT      | 删除标记     | NOT NULL DEFAULT 0 |
| customer_name              | VARCHAR(100) | 客户名称     | NOT NULL           |
| customer_code              | VARCHAR(50)  | 客户编码     | NOT NULL           |
| industry                   | VARCHAR(50)  | 所属行业     |                    |
| settlement_method          | VARCHAR(50)  | 结算方式     |                    |
| reconciliation_cycle       | VARCHAR(50)  | 对账周期     |                    |
| contact_person             | VARCHAR(50)  | 联系人      |                    |
| contact_phone              | VARCHAR(20)  | 联系方式     |                    |
| address                    | VARCHAR(200) | 地址       |                    |
| remark                     | VARCHAR(200) | 备注       |                    |
| credit_rating              | VARCHAR(20)  | 信用等级     |                    |
| unified_social_credit_code | VARCHAR(50)  | 统一社会信用代码 |                    |
| status                     | TINYINT      | 状态       |                    |

### 2.3 供应商表 (supplier)

#### 表说明：存储供应商基本信息

| 字段名                        | 类型           | 说明       | 约束                 |
|----------------------------|--------------|----------|--------------------|
| id                         | BIGINT       | 主键       | PRIMARY KEY        |
| tenant_id                  | BIGINT       | 租户ID     | NOT NULL           |
| create_time                | DATETIME     | 创建时间     | NOT NULL           |
| update_time                | DATETIME     | 更新时间     |                    |
| created_by                 | BIGINT       | 创建人      | NOT NULL           |
| updated_by                 | BIGINT       | 更新人      |                    |
| deleted                    | TINYINT      | 删除标记     | NOT NULL DEFAULT 0 |
| supplier_name              | VARCHAR(100) | 供应商名称    | NOT NULL           |
| supplier_code              | VARCHAR(50)  | 供应商编码    | NOT NULL           |
| main_category              | VARCHAR(50)  | 主营品类     |                    |
| settlement_method          | VARCHAR(50)  | 结算方式     |                    |
| supply_cycle               | VARCHAR(50)  | 供货周期     |                    |
| taxpayer_type              | VARCHAR(50)  | 纳税人类型    |                    |
| contact_person             | VARCHAR(50)  | 联系人      |                    |
| contact_phone              | VARCHAR(20)  | 联系方式     |                    |
| address                    | VARCHAR(200) | 地址       |                    |
| cooperation_status         | TINYINT      | 合作状态     |                    |
| credit_rating              | VARCHAR(20)  | 信用等级     |                    |
| unified_social_credit_code | VARCHAR(50)  | 统一社会信用代码 |                    |

### 2.4 仓库表 (warehouse)

#### 表说明：存储仓库基本信息

| 字段名                      | 类型            | 说明      | 约束                 |
|--------------------------|---------------|---------|--------------------|
| id                       | BIGINT        | 主键      | PRIMARY KEY        |
| tenant_id                | BIGINT        | 租户ID    | NOT NULL           |
| create_time              | DATETIME      | 创建时间    | NOT NULL           |
| update_time              | DATETIME      | 更新时间    |                    |
| created_by               | BIGINT        | 创建人     | NOT NULL           |
| updated_by               | BIGINT        | 更新人     |                    |
| deleted                  | TINYINT       | 删除标记    | NOT NULL DEFAULT 0 |
| warehouse_name           | VARCHAR(100)  | 仓库名称    | NOT NULL           |
| warehouse_code           | VARCHAR(50)   | 仓库编码    | NOT NULL           |
| region                   | VARCHAR(100)  | 所属区域    |                    |
| address                  | VARCHAR(200)  | 地址      |                    |
| manager                  | VARCHAR(50)   | 负责人     |                    |
| contact_phone            | VARCHAR(20)   | 联系方式    |                    |
| storage_capacity         | DECIMAL(10,2) | 库存容量    |                    |
| allow_negative_inventory | TINYINT       | 是否允许负库存 | NOT NULL DEFAULT 0 |
| status                   | TINYINT       | 状态      |                    |

### 2.5 物料-供应商关系表 (material_supplier_relation)

#### 表说明：存储物料与供应商的多对多关系及供应信息

| 字段名           | 类型            | 说明      | 约束                 |
|---------------|---------------|---------|--------------------|
| id            | BIGINT        | 主键      | PRIMARY KEY        |
| tenant_id     | BIGINT        | 租户ID    | NOT NULL           |
| create_time   | DATETIME      | 创建时间    | NOT NULL           |
| update_time   | DATETIME      | 更新时间    |                    |
| created_by    | BIGINT        | 创建人     | NOT NULL           |
| updated_by    | BIGINT        | 更新人     |                    |
| deleted       | TINYINT       | 删除标记    | NOT NULL DEFAULT 0 |
| material_id   | BIGINT        | 物料ID    | NOT NULL           |
| supplier_id   | BIGINT        | 供应商ID   | NOT NULL           |
| supply_price  | DECIMAL(10,2) | 供货价格    |                    |
| delivery_days | INT           | 交货天数    |                    |
| is_default    | TINYINT       | 是否默认供应商 | NOT NULL DEFAULT 0 |
| status        | TINYINT       | 状态      | NOT NULL DEFAULT 1 |

**约束**:

- uk_material_supplier: (material_id, supplier_id) 唯一约束

**索引**:

- idx_material_supplier_material_id: 基于 material_id 的索引
- idx_material_supplier_supplier_id: 基于 supplier_id 的索引

## 3. 采购上下文

### ER 图

```mermaid
erDiagram
    purchase_apply ||--o{ purchase_apply_item : contains
    purchase_order ||--o{ purchase_order_item : contains
    stock_in ||--o{ stock_in_item : contains
    purchase_order ||--|| stock_in : generates
    purchase_apply ||--|| purchase_order : converts_to
    
    purchase_apply {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR apply_no
        DATETIME apply_date
        VARCHAR applicant
        VARCHAR applicant_name
        TINYINT audit_status
        DECIMAL total_amount
    }
    purchase_apply_item {
        BIGINT id PK
        BIGINT purchase_apply_id FK
        BIGINT material_id FK
        DECIMAL apply_quantity
        VARCHAR purpose
    }
    purchase_order {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR order_no
        DATETIME purchase_date
        BIGINT supplier_id FK
        BIGINT source_apply_id FK
        VARCHAR supplier_name
        TINYINT status
        DECIMAL total_amount
    }
    purchase_order_item {
        BIGINT id PK
        BIGINT purchase_order_id FK
        BIGINT material_id FK
        DECIMAL quantity
        DECIMAL unit_price
        DECIMAL subtotal
    }
    stock_in {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR stock_in_no
        DATETIME stock_in_date
        BIGINT supplier_id FK
        BIGINT purchase_order_id FK
        BIGINT warehouse_id FK
        VARCHAR supplier_name
        VARCHAR purchase_order_no
        VARCHAR warehouse_name
        TINYINT status
        DECIMAL total_amount
    }
    stock_in_item {
        BIGINT id PK
        BIGINT stock_in_id FK
        BIGINT material_id FK
        DECIMAL stock_in_quantity
        DECIMAL unit_price
        DECIMAL subtotal
        VARCHAR batch_no
    }
```

### 3.1 采购订单表 (purchase_order)

#### 表说明：存储采购订单基本信息

| 字段名             | 类型            | 说明        | 约束                 |
|-----------------|---------------|-----------|--------------------|
| id              | BIGINT        | 主键        | PRIMARY KEY        |
| tenant_id       | BIGINT        | 租户ID      | NOT NULL           |
| create_time     | DATETIME      | 创建时间      | NOT NULL           |
| update_time     | DATETIME      | 更新时间      |                    |
| created_by      | BIGINT        | 创建人       | NOT NULL           |
| updated_by      | BIGINT        | 更新人       |                    |
| deleted         | TINYINT       | 删除标记      | NOT NULL DEFAULT 0 |
| order_no        | VARCHAR(50)   | 订单编号      | NOT NULL           |
| purchase_date   | DATETIME      | 采购日期      | NOT NULL           |
| supplier_id     | BIGINT        | 供应商ID     | NOT NULL           |
| status          | TINYINT       | 状态        | NOT NULL           |
| total_amount    | DECIMAL(10,2) | 总金额       | NOT NULL           |
| remark          | VARCHAR(200)  | 备注        |                    |
| source_apply_id | BIGINT        | 来源申请ID    |                    |
| supplier_name   | VARCHAR(100)  | 供应商名称（冗余） |                    |

### 3.2 采购订单明细表 (purchase_order_item)

#### 表说明：存储采购订单明细信息

| 字段名               | 类型            | 说明     | 约束                                                  |
|-------------------|---------------|--------|-----------------------------------------------------|
| id                | BIGINT        | 主键     | PRIMARY KEY                                         |
| tenant_id         | BIGINT        | 租户ID   | NOT NULL                                            |
| create_time       | DATETIME      | 创建时间   | NOT NULL                                            |
| update_time       | DATETIME      | 更新时间   |                                                     |
| created_by        | BIGINT        | 创建人    | NOT NULL                                            |
| updated_by        | BIGINT        | 更新人    |                                                     |
| deleted           | TINYINT       | 删除标记   | NOT NULL DEFAULT 0                                  |
| purchase_order_id | BIGINT        | 采购订单ID | NOT NULL, FOREIGN KEY REFERENCES purchase_order(id) |
| material_id       | BIGINT        | 物料ID   | NOT NULL                                            |
| quantity          | DECIMAL(10,2) | 数量     | NOT NULL                                            |
| unit_price        | DECIMAL(10,2) | 单价     | NOT NULL                                            |
| subtotal          | DECIMAL(10,2) | 小计     | NOT NULL                                            |

### 3.3 采购申请表 (purchase_apply)

#### 表说明：存储采购申请基本信息

| 字段名            | 类型            | 说明    | 约束                 |
|----------------|---------------|-------|--------------------|
| id             | BIGINT        | 主键    | PRIMARY KEY        |
| tenant_id      | BIGINT        | 租户ID  | NOT NULL           |
| create_time    | DATETIME      | 创建时间  | NOT NULL           |
| update_time    | DATETIME      | 更新时间  |                    |
| created_by     | BIGINT        | 创建人   | NOT NULL           |
| updated_by     | BIGINT        | 更新人   |                    |
| deleted        | TINYINT       | 删除标记  | NOT NULL DEFAULT 0 |
| apply_no       | VARCHAR(50)   | 申请编号  | NOT NULL           |
| apply_date     | DATETIME      | 申请日期  | NOT NULL           |
| applicant      | VARCHAR(50)   | 申请人   | NOT NULL           |
| applicant_name | VARCHAR(50)   | 申请人姓名 |                    |
| audit_status   | TINYINT       | 审核状态  | NOT NULL           |
| total_amount   | DECIMAL(10,2) | 总金额   | NOT NULL           |
| remark         | VARCHAR(200)  | 备注    |                    |
| execution_status | TINYINT     | 执行状态  | NOT NULL DEFAULT 1 |

### 3.4 采购申请明细表 (purchase_apply_item)

#### 表说明：存储采购申请明细信息

| 字段名               | 类型            | 说明     | 约束                                                  |
|-------------------|---------------|--------|-----------------------------------------------------|
| id                | BIGINT        | 主键     | PRIMARY KEY                                         |
| tenant_id         | BIGINT        | 租户ID   | NOT NULL                                            |
| create_time       | DATETIME      | 创建时间   | NOT NULL                                            |
| update_time       | DATETIME      | 更新时间   |                                                     |
| created_by        | BIGINT        | 创建人    | NOT NULL                                            |
| updated_by        | BIGINT        | 更新人    |                                                     |
| deleted           | TINYINT       | 删除标记   | NOT NULL DEFAULT 0                                  |
| purchase_apply_id | BIGINT        | 采购申请ID | NOT NULL, FOREIGN KEY REFERENCES purchase_apply(id) |
| material_id       | BIGINT        | 物料ID   | NOT NULL                                            |
| apply_quantity    | DECIMAL(10,2) | 申请数量   | NOT NULL                                            |
| purpose           | VARCHAR(200)  | 用途     |                                                     |

### 3.5 采购入库单表 (stock_in)

#### 表说明：存储采购入库单基本信息

| 字段名               | 类型            | 说明        | 约束                 |
|-------------------|---------------|-----------|--------------------|
| id                | BIGINT        | 主键        | PRIMARY KEY        |
| tenant_id         | BIGINT        | 租户ID      | NOT NULL           |
| create_time       | DATETIME      | 创建时间      | NOT NULL           |
| update_time       | DATETIME      | 更新时间      |                    |
| created_by        | BIGINT        | 创建人       | NOT NULL           |
| updated_by        | BIGINT        | 更新人       |                    |
| deleted           | TINYINT       | 删除标记      | NOT NULL DEFAULT 0 |
| stock_in_no       | VARCHAR(50)   | 入库单号      | NOT NULL           |
| stock_in_date     | DATETIME      | 入库日期      |                    |
| supplier_id       | BIGINT        | 供应商ID     | NOT NULL           |
| purchase_order_id | BIGINT        | 采购订单ID    |                    |
| warehouse_id      | BIGINT        | 仓库ID      | NOT NULL           |
| status            | TINYINT       | 状态        | NOT NULL           |
| total_amount      | DECIMAL(10,2) | 总金额       | NOT NULL           |
| remark            | VARCHAR(200)  | 备注        |                    |
| supplier_name     | VARCHAR(100)  | 供应商名称（冗余） |                    |
| purchase_order_no | VARCHAR(50)   | 采购订单号（冗余） |                    |
| warehouse_name    | VARCHAR(100)  | 仓库名称（冗余）  |                    |

### 3.6 采购入库单明细表 (stock_in_item)

#### 表说明：存储采购入库单明细信息

| 字段名               | 类型            | 说明    | 约束                                            |
|-------------------|---------------|-------|-----------------------------------------------|
| id                | BIGINT        | 主键    | PRIMARY KEY                                   |
| tenant_id         | BIGINT        | 租户ID  | NOT NULL                                      |
| create_time       | DATETIME      | 创建时间  | NOT NULL                                      |
| update_time       | DATETIME      | 更新时间  |                                               |
| created_by        | BIGINT        | 创建人   | NOT NULL                                      |
| updated_by        | BIGINT        | 更新人   |                                               |
| deleted           | TINYINT       | 删除标记  | NOT NULL DEFAULT 0                            |
| stock_in_id       | BIGINT        | 入库单ID | NOT NULL, FOREIGN KEY REFERENCES stock_in(id) |
| material_id       | BIGINT        | 物料ID  | NOT NULL                                      |
| stock_in_quantity | DECIMAL(10,2) | 入库数量  | NOT NULL                                      |
| unit_price        | DECIMAL(10,2) | 单价    | NOT NULL                                      |
| subtotal          | DECIMAL(10,2) | 小计    | NOT NULL                                      |
| batch_no          | VARCHAR(50)   | 批次号   |                                               |

## 4. 销售上下文

### ER 图

```mermaid
erDiagram
    sale_quote ||--o{ sale_quote_item : contains
    sale_order ||--o{ sale_order_item : contains
    stock_out ||--o{ stock_out_item : contains
    sale_order ||--|| stock_out : generates
    
    sale_quote {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR quote_no
        DATETIME quote_date
        BIGINT customer_id FK
        DATETIME validity_period
    }
    sale_quote_item {
        BIGINT id PK
        BIGINT sale_quote_id FK
        BIGINT material_id FK
        DECIMAL quantity
        DECIMAL quote_unit_price
        DECIMAL subtotal
    }
    sale_order {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR order_no
        DATETIME sale_date
        BIGINT customer_id FK
        TINYINT status
        DECIMAL total_amount
    }
    sale_order_item {
        BIGINT id PK
        BIGINT sale_order_id FK
        BIGINT material_id FK
        DECIMAL quantity
        DECIMAL unit_price
        DECIMAL subtotal
    }
    stock_out {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR stock_out_no
        DATETIME stock_out_date
        BIGINT customer_id FK
        BIGINT sale_order_id FK
        BIGINT warehouse_id FK
        TINYINT status
        DECIMAL total_amount
    }
    stock_out_item {
        BIGINT id PK
        BIGINT stock_out_id FK
        BIGINT material_id FK
        DECIMAL stock_out_quantity
        DECIMAL unit_price
        DECIMAL subtotal
        VARCHAR batch_no
        VARCHAR location_no
    }
```

### 4.1 销售订单表 (sale_order)

#### 表说明：存储销售订单基本信息

| 字段名          | 类型            | 说明   | 约束                 |
|--------------|---------------|------|--------------------|
| id           | BIGINT        | 主键   | PRIMARY KEY        |
| tenant_id    | BIGINT        | 租户ID | NOT NULL           |
| create_time  | DATETIME      | 创建时间 | NOT NULL           |
| update_time  | DATETIME      | 更新时间 |                    |
| created_by   | BIGINT        | 创建人  | NOT NULL           |
| updated_by   | BIGINT        | 更新人  |                    |
| deleted      | TINYINT       | 删除标记 | NOT NULL DEFAULT 0 |
| order_no     | VARCHAR(50)   | 订单编号 | NOT NULL           |
| sale_date    | DATETIME      | 销售日期 | NOT NULL           |
| customer_id  | BIGINT        | 客户ID | NOT NULL           |
| status       | TINYINT       | 状态   | NOT NULL           |
| total_amount | DECIMAL(10,2) | 总金额  | NOT NULL           |
| remark       | VARCHAR(200)  | 备注   |                    |
| customer_name | VARCHAR(100) | 客户名称（冗余） |                    |

### 4.2 销售订单明细表 (sale_order_item)

#### 表说明：存储销售订单明细信息

| 字段名           | 类型            | 说明     | 约束                                              |
|---------------|---------------|--------|-------------------------------------------------|
| id            | BIGINT        | 主键     | PRIMARY KEY                                     |
| tenant_id     | BIGINT        | 租户ID   | NOT NULL                                        |
| create_time   | DATETIME      | 创建时间   | NOT NULL                                        |
| update_time   | DATETIME      | 更新时间   |                                                 |
| created_by    | BIGINT        | 创建人    | NOT NULL                                        |
| updated_by    | BIGINT        | 更新人    |                                                 |
| deleted       | TINYINT       | 删除标记   | NOT NULL DEFAULT 0                              |
| sale_order_id | BIGINT        | 销售订单ID | NOT NULL, FOREIGN KEY REFERENCES sale_order(id) |
| material_id   | BIGINT        | 物料ID   | NOT NULL                                        |
| quantity      | DECIMAL(10,2) | 数量     | NOT NULL                                        |
| unit_price    | DECIMAL(10,2) | 单价     | NOT NULL                                        |
| subtotal      | DECIMAL(10,2) | 小计     | NOT NULL                                        |

### 4.3 销售报价表 (sale_quote)

#### 表说明：存储销售报价基本信息

| 字段名             | 类型           | 说明   | 约束                 |
|-----------------|--------------|------|--------------------|
| id              | BIGINT       | 主键   | PRIMARY KEY        |
| tenant_id       | BIGINT       | 租户ID | NOT NULL           |
| create_time     | DATETIME     | 创建时间 | NOT NULL           |
| update_time     | DATETIME     | 更新时间 |                    |
| created_by      | BIGINT       | 创建人  | NOT NULL           |
| updated_by      | BIGINT       | 更新人  |                    |
| deleted         | TINYINT      | 删除标记 | NOT NULL DEFAULT 0 |
| quote_no        | VARCHAR(50)  | 报价编号 | NOT NULL           |
| quote_date      | DATETIME     | 报价日期 | NOT NULL           |
| customer_id     | BIGINT       | 客户ID | NOT NULL           |
| validity_period | DATETIME     | 有效期  | NOT NULL           |
| remark          | VARCHAR(200) | 备注   |                    |
| customer_name   | VARCHAR(100) | 客户名称（冗余） |                    |
| status          | INT          | 状态   | NOT NULL DEFAULT 0 |

### 4.4 销售报价明细表 (sale_quote_item)

#### 表说明：存储销售报价明细信息

| 字段名              | 类型            | 说明    | 约束                                              |
|------------------|---------------|-------|-------------------------------------------------|
| id               | BIGINT        | 主键    | PRIMARY KEY                                     |
| tenant_id        | BIGINT        | 租户ID  | NOT NULL                                        |
| create_time      | DATETIME      | 创建时间  | NOT NULL                                        |
| update_time      | DATETIME      | 更新时间  |                                                 |
| created_by       | BIGINT        | 创建人   | NOT NULL                                        |
| updated_by       | BIGINT        | 更新人   |                                                 |
| deleted          | TINYINT       | 删除标记  | NOT NULL DEFAULT 0                              |
| sale_quote_id    | BIGINT        | 报价单ID | NOT NULL, FOREIGN KEY REFERENCES sale_quote(id) |
| material_id      | BIGINT        | 物料ID  | NOT NULL                                        |
| quantity         | DECIMAL(10,2) | 数量    | NOT NULL                                        |
| quote_unit_price | DECIMAL(10,2) | 报价单价  | NOT NULL                                        |
| subtotal         | DECIMAL(10,2) | 小计    | NOT NULL                                        |

### 4.5 销售出库单表 (stock_out)

#### 表说明：存储销售出库单基本信息

| 字段名            | 类型            | 说明     | 约束                 |
|----------------|---------------|--------|--------------------|
| id             | BIGINT        | 主键     | PRIMARY KEY        |
| tenant_id      | BIGINT        | 租户ID   | NOT NULL           |
| create_time    | DATETIME      | 创建时间   | NOT NULL           |
| update_time    | DATETIME      | 更新时间   |                    |
| created_by     | BIGINT        | 创建人    | NOT NULL           |
| updated_by     | BIGINT        | 更新人    |                    |
| deleted        | TINYINT       | 删除标记   | NOT NULL DEFAULT 0 |
| stock_out_no   | VARCHAR(50)   | 出库单号   | NOT NULL           |
| stock_out_date | DATETIME      | 出库日期   |                    |
| customer_id    | BIGINT        | 客户ID   | NOT NULL           |
| sale_order_id  | BIGINT        | 销售订单ID |                    |
| warehouse_id   | BIGINT        | 仓库ID   | NOT NULL           |
| status         | TINYINT       | 状态     | NOT NULL           |
| total_amount   | DECIMAL(10,2) | 总金额    | NOT NULL           |
| remark         | VARCHAR(200)  | 备注     |                    |
| customer_name  | VARCHAR(100)  | 客户名称（冗余） |                    |
| warehouse_name | VARCHAR(100)  | 仓库名称（冗余） |                    |
| order_no       | VARCHAR(50)   | 订单编号（冗余） |                    |

### 4.6 销售出库单明细表 (stock_out_item)

#### 表说明：存储销售出库单明细信息

| 字段名                | 类型            | 说明    | 约束                                             |
|--------------------|---------------|-------|------------------------------------------------|
| id                 | BIGINT        | 主键    | PRIMARY KEY                                    |
| tenant_id          | BIGINT        | 租户ID  | NOT NULL                                       |
| create_time        | DATETIME      | 创建时间  | NOT NULL                                       |
| update_time        | DATETIME      | 更新时间  |                                                |
| created_by         | BIGINT        | 创建人   | NOT NULL                                       |
| updated_by         | BIGINT        | 更新人   |                                                |
| deleted            | TINYINT       | 删除标记  | NOT NULL DEFAULT 0                             |
| stock_out_id       | BIGINT        | 出库单ID | NOT NULL, FOREIGN KEY REFERENCES stock_out(id) |
| material_id        | BIGINT        | 物料ID  | NOT NULL                                       |
| stock_out_quantity | DECIMAL(10,2) | 出库数量  | NOT NULL                                       |
| unit_price         | DECIMAL(10,2) | 单价    | NOT NULL                                       |
| subtotal           | DECIMAL(10,2) | 小计    | NOT NULL                                       |
| batch_no           | VARCHAR(50)   | 批次号   |                                                |
| location_no        | VARCHAR(50)   | 库位号   |                                                |

## 5. 库存上下文

### ER 图

```mermaid
erDiagram
    inbound_order ||--o{ inbound_order_item : contains
    outbound_order ||--o{ outbound_order_item : contains
    transfer_order ||--o{ transfer_order_item : contains
    inventory_check ||--o{ inventory_check_item : contains
    purchase_order ||--|| inbound_order : triggers
    sale_order ||--|| outbound_order : triggers
    
    inventory {
        BIGINT id PK
        BIGINT tenant_id FK
        BIGINT material_id FK
        BIGINT warehouse_id FK
        DECIMAL current_quantity
        DECIMAL safety_stock
        TINYINT inventory_status
        VARCHAR batch_no
        VARCHAR location_no
    }
    inbound_order {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR inbound_no
        DATETIME inbound_date
        BIGINT purchase_order_id FK
        BIGINT warehouse_id FK
        VARCHAR purchase_order_no
        VARCHAR warehouse_name
        DECIMAL total_amount
        TINYINT status
    }
    inbound_order_item {
        BIGINT id PK
        BIGINT inbound_order_id FK
        BIGINT material_id FK
        DECIMAL inbound_quantity
        DECIMAL actual_unit_price
        DECIMAL subtotal
        VARCHAR batch_no
        VARCHAR location_no
    }
    outbound_order {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR outbound_no
        DATETIME outbound_date
        BIGINT sale_order_id FK
        BIGINT warehouse_id FK
        DECIMAL total_amount
        TINYINT status
    }
    outbound_order_item {
        BIGINT id PK
        BIGINT outbound_order_id FK
        BIGINT material_id FK
        DECIMAL outbound_quantity
        DECIMAL unit_price
        DECIMAL subtotal
        VARCHAR batch_no
        VARCHAR location_no
    }
    transfer_order {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR transfer_no
        DATETIME transfer_date
        BIGINT source_warehouse_id FK
        BIGINT target_warehouse_id FK
        TINYINT status
    }
    transfer_order_item {
        BIGINT id PK
        BIGINT transfer_order_id FK
        BIGINT material_id FK
        DECIMAL transfer_quantity
        VARCHAR batch_no
        VARCHAR location_no
    }
    inventory_check {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR check_no
        DATETIME check_date
        BIGINT warehouse_id FK
        TINYINT status
    }
    inventory_check_item {
        BIGINT id PK
        BIGINT inventory_check_id FK
        BIGINT material_id FK
        DECIMAL system_inventory_quantity
        DECIMAL actual_inventory_quantity
        DECIMAL difference_quantity
        VARCHAR difference_reason
        VARCHAR batch_no
        VARCHAR location_no
    }
```

### 5.1 库存表 (inventory)

#### 表说明：存储库存基本信息

| 字段名              | 类型            | 说明     | 约束                 |
|------------------|---------------|--------|--------------------|
| id               | BIGINT        | 主键     | PRIMARY KEY        |
| tenant_id        | BIGINT        | 租户ID   | NOT NULL           |
| create_time      | DATETIME      | 创建时间   | NOT NULL           |
| update_time      | DATETIME      | 更新时间   |                    |
| created_by       | BIGINT        | 创建人    | NOT NULL           |
| updated_by       | BIGINT        | 更新人    |                    |
| deleted          | TINYINT       | 删除标记   | NOT NULL DEFAULT 0 |
| material_id      | BIGINT        | 物料ID   | NOT NULL           |
| warehouse_id     | BIGINT        | 仓库ID   | NOT NULL           |
| current_quantity | DECIMAL(10,2) | 当前库存数量 | NOT NULL           |
| safety_stock     | DECIMAL(10,2) | 安全库存   |                    |
| inventory_status | TINYINT       | 库存状态   |                    |
| batch_no         | VARCHAR(50)   | 批次号    |                    |
| location_no      | VARCHAR(50)   | 库位号    |                    |
| material_code    | VARCHAR(50)   | 物料编码（冗余） |                    |
| material_name    | VARCHAR(100)  | 物料名称（冗余） |                    |
| warehouse_code   | VARCHAR(50)   | 仓库编码（冗余） |                    |
| warehouse_name   | VARCHAR(100)  | 仓库名称（冗余） |                    |

### 5.2 入库单表 (inbound_order)

#### 表说明：存储入库单基本信息

| 字段名               | 类型            | 说明        | 约束                 |
|-------------------|---------------|-----------|--------------------|
| id                | BIGINT        | 主键        | PRIMARY KEY        |
| tenant_id         | BIGINT        | 租户ID      | NOT NULL           |
| create_time       | DATETIME      | 创建时间      | NOT NULL           |
| update_time       | DATETIME      | 更新时间      |                    |
| created_by        | BIGINT        | 创建人       | NOT NULL           |
| updated_by        | BIGINT        | 更新人       |                    |
| deleted           | TINYINT       | 删除标记      | NOT NULL DEFAULT 0 |
| inbound_no        | VARCHAR(50)   | 入库编号      | NOT NULL           |
| inbound_date      | DATETIME      | 入库日期      |                    |
| purchase_order_id | BIGINT        | 采购订单ID    |                    |
| warehouse_id      | BIGINT        | 仓库ID      | NOT NULL           |
| total_amount      | DECIMAL(10,2) | 总金额       | NOT NULL           |
| status            | TINYINT       | 状态        | NOT NULL           |
| remark            | VARCHAR(200)  | 备注        |                    |
| purchase_order_no | VARCHAR(50)   | 采购订单号（冗余） |                    |
| warehouse_name    | VARCHAR(100)  | 仓库名称（冗余）  |                    |

**约束**:

- inbound_order_unique: purchase_order_id 唯一约束

### 5.3 入库单明细表 (inbound_order_item)

#### 表说明：存储入库明细信息

| 字段名               | 类型            | 说明    | 约束                                                 |
|-------------------|---------------|-------|----------------------------------------------------|
| id                | BIGINT        | 主键    | PRIMARY KEY                                        |
| tenant_id         | BIGINT        | 租户ID  | NOT NULL                                           |
| create_time       | DATETIME      | 创建时间  | NOT NULL                                           |
| update_time       | DATETIME      | 更新时间  |                                                    |
| created_by        | BIGINT        | 创建人   | NOT NULL                                           |
| updated_by        | BIGINT        | 更新人   |                                                    |
| deleted           | TINYINT       | 删除标记  | NOT NULL DEFAULT 0                                 |
| inbound_order_id  | BIGINT        | 入库单ID | NOT NULL, FOREIGN KEY REFERENCES inbound_order(id) |
| material_id       | BIGINT        | 物料ID  | NOT NULL                                           |
| inbound_quantity  | DECIMAL(10,2) | 入库数量  | NOT NULL                                           |
| actual_unit_price | DECIMAL(10,2) | 实际单价  | NOT NULL                                           |
| subtotal          | DECIMAL(10,2) | 小计    | NOT NULL                                           |
| batch_no          | VARCHAR(50)   | 批次号   |                                                    |
| location_no       | VARCHAR(50)   | 库位号   |                                                    |

### 5.4 出库单表 (outbound_order)

#### 表说明：存储出库单基本信息

| 字段名           | 类型            | 说明     | 约束                 |
|---------------|---------------|--------|--------------------|
| id            | BIGINT        | 主键     | PRIMARY KEY        |
| tenant_id     | BIGINT        | 租户ID   | NOT NULL           |
| create_time   | DATETIME      | 创建时间   | NOT NULL           |
| update_time   | DATETIME      | 更新时间   |                    |
| created_by    | BIGINT        | 创建人    | NOT NULL           |
| updated_by    | BIGINT        | 更新人    |                    |
| deleted       | TINYINT       | 删除标记   | NOT NULL DEFAULT 0 |
| outbound_no   | VARCHAR(50)   | 出库编号   | NOT NULL           |
| outbound_date | DATETIME      | 出库日期   |                    |
| sale_order_id | BIGINT        | 销售订单ID |                    |
| warehouse_id  | BIGINT        | 仓库ID   | NOT NULL           |
| total_amount  | DECIMAL(10,2) | 总金额    | NOT NULL           |
| status        | TINYINT       | 状态     | NOT NULL           |
| remark        | VARCHAR(200)  | 备注     |                    |
| sale_order_no | VARCHAR(100)  | 销售订单号（冗余） |                    |
| warehouse_name | VARCHAR(100) | 仓库名称（冗余） |                    |

### 5.5 出库单明细表 (outbound_order_item)

#### 表说明：存储出库明细信息

| 字段名               | 类型            | 说明    | 约束                                                  |
|-------------------|---------------|-------|-----------------------------------------------------|
| id                | BIGINT        | 主键    | PRIMARY KEY                                         |
| tenant_id         | BIGINT        | 租户ID  | NOT NULL                                            |
| create_time       | DATETIME      | 创建时间  | NOT NULL                                            |
| update_time       | DATETIME      | 更新时间  |                                                     |
| created_by        | BIGINT        | 创建人   | NOT NULL                                            |
| updated_by        | BIGINT        | 更新人   |                                                     |
| deleted           | TINYINT       | 删除标记  | NOT NULL DEFAULT 0                                  |
| outbound_order_id | BIGINT        | 出库单ID | NOT NULL, FOREIGN KEY REFERENCES outbound_order(id) |
| material_id       | BIGINT        | 物料ID  | NOT NULL                                            |
| outbound_quantity | DECIMAL(10,2) | 出库数量  | NOT NULL                                            |
| unit_price        | DECIMAL(10,2) | 单价    | NOT NULL                                            |
| subtotal          | DECIMAL(10,2) | 小计    | NOT NULL                                            |
| batch_no          | VARCHAR(50)   | 批次号   |                                                     |
| location_no       | VARCHAR(50)   | 库位号   |                                                     |

### 5.6 库存调拨单表 (transfer_order)

#### 表说明：存储库存调拨单基本信息

| 字段名                 | 类型           | 说明     | 约束                 |
|---------------------|--------------|--------|--------------------|
| id                  | BIGINT       | 主键     | PRIMARY KEY        |
| tenant_id           | BIGINT       | 租户ID   | NOT NULL           |
| create_time         | DATETIME     | 创建时间   | NOT NULL           |
| update_time         | DATETIME     | 更新时间   |                    |
| created_by          | BIGINT       | 创建人    | NOT NULL           |
| updated_by          | BIGINT       | 更新人    |                    |
| deleted             | TINYINT      | 删除标记   | NOT NULL DEFAULT 0 |
| transfer_no         | VARCHAR(50)  | 调拨编号   | NOT NULL           |
| transfer_date       | DATETIME     | 调拨日期   | NOT NULL           |
| source_warehouse_id | BIGINT       | 源仓库ID  | NOT NULL           |
| target_warehouse_id | BIGINT       | 目标仓库ID | NOT NULL           |
| status              | TINYINT      | 状态     | NOT NULL           |
| remark              | VARCHAR(200) | 备注     |                    |
| source_warehouse_name | VARCHAR(100) | 源仓库名称（冗余） |                    |
| target_warehouse_name | VARCHAR(100) | 目标仓库名称（冗余） |                    |

### 5.7 库存调拨单明细表 (transfer_order_item)

#### 表说明：存储库存调拨明细信息

| 字段名               | 类型            | 说明    | 约束                                                  |
|-------------------|---------------|-------|-----------------------------------------------------|
| id                | BIGINT        | 主键    | PRIMARY KEY                                         |
| tenant_id         | BIGINT        | 租户ID  | NOT NULL                                            |
| create_time       | DATETIME      | 创建时间  | NOT NULL                                            |
| update_time       | DATETIME      | 更新时间  |                                                     |
| created_by        | BIGINT        | 创建人   | NOT NULL                                            |
| updated_by        | BIGINT        | 更新人   |                                                     |
| deleted           | TINYINT       | 删除标记  | NOT NULL DEFAULT 0                                  |
| transfer_order_id | BIGINT        | 调拨单ID | NOT NULL, FOREIGN KEY REFERENCES transfer_order(id) |
| material_id       | BIGINT        | 物料ID  | NOT NULL                                            |
| transfer_quantity | DECIMAL(10,2) | 调拨数量  | NOT NULL                                            |
| batch_no          | VARCHAR(50)   | 批次号   |                                                     |
| location_no       | VARCHAR(50)   | 库位号   |                                                     |

### 5.8 库存盘点单表 (inventory_check)

#### 表说明：存储库存盘点单基本信息

| 字段名          | 类型           | 说明   | 约束                 |
|--------------|--------------|------|--------------------|
| id           | BIGINT       | 主键   | PRIMARY KEY        |
| tenant_id    | BIGINT       | 租户ID | NOT NULL           |
| create_time  | DATETIME     | 创建时间 | NOT NULL           |
| update_time  | DATETIME     | 更新时间 |                    |
| created_by   | BIGINT       | 创建人  | NOT NULL           |
| updated_by   | BIGINT       | 更新人  |                    |
| deleted      | TINYINT      | 删除标记 | NOT NULL DEFAULT 0 |
| check_no     | VARCHAR(50)  | 盘点编号 | NOT NULL           |
| check_date   | DATETIME     | 盘点日期 | NOT NULL           |
| warehouse_id | BIGINT       | 仓库ID | NOT NULL           |
| status       | TINYINT      | 状态   | NOT NULL           |
| remark       | VARCHAR(200) | 备注   |                    |
| warehouse_name | VARCHAR(100) | 仓库名称（冗余） |                    |

### 5.9 库存盘点单明细表 (inventory_check_item)

#### 表说明：存储库存盘点明细信息

| 字段名                       | 类型            | 说明     | 约束                                                   |
|---------------------------|---------------|--------|------------------------------------------------------|
| id                        | BIGINT        | 主键     | PRIMARY KEY                                          |
| tenant_id                 | BIGINT        | 租户ID   | NOT NULL                                             |
| create_time               | DATETIME      | 创建时间   | NOT NULL                                             |
| update_time               | DATETIME      | 更新时间   |                                                      |
| created_by                | BIGINT        | 创建人    | NOT NULL                                             |
| updated_by                | BIGINT        | 更新人    |                                                      |
| deleted                   | TINYINT       | 删除标记   | NOT NULL DEFAULT 0                                   |
| inventory_check_id        | BIGINT        | 盘点单ID  | NOT NULL, FOREIGN KEY REFERENCES inventory_check(id) |
| material_id               | BIGINT        | 物料ID   | NOT NULL                                             |
| system_inventory_quantity | DECIMAL(10,2) | 系统库存数量 | NOT NULL                                             |
| actual_inventory_quantity | DECIMAL(10,2) | 实际库存数量 | NOT NULL                                             |
| difference_quantity       | DECIMAL(10,2) | 差异数量   | NOT NULL                                             |
| difference_reason         | VARCHAR(200)  | 差异原因   |                                                      |
| batch_no                  | VARCHAR(50)   | 批次号    |                                                      |
| location_no               | VARCHAR(50)   | 库位号    |                                                      |

## 6. 财务上下文

### ER 图

```mermaid
erDiagram
    accounts_payable ||--o{ payment_record : has
    accounts_receivable ||--o{ collection_record : has
    purchase_order ||--|| accounts_payable : generates
    sale_order ||--|| accounts_receivable : generates
    
    accounts_payable {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR payable_no
        BIGINT purchase_order_id FK
        BIGINT supplier_id FK
        VARCHAR purchase_order_no
        VARCHAR supplier_name
        DECIMAL payable_amount
        DECIMAL paid_amount
        DECIMAL unpaid_amount
        DATETIME due_date
        TINYINT status
    }
    payment_record {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR payment_no
        DATETIME payment_date
        BIGINT accounts_payable_id FK
        DECIMAL payment_amount
        VARCHAR payment_method
    }
    accounts_receivable {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR receivable_no
        BIGINT sale_order_id FK
        BIGINT customer_id FK
        DECIMAL receivable_amount
        DECIMAL collected_amount
        DECIMAL uncollected_amount
        DATETIME due_date
        TINYINT status
    }
    collection_record {
        BIGINT id PK
        BIGINT tenant_id FK
        VARCHAR collection_no
        DATETIME collection_date
        BIGINT accounts_receivable_id FK
        DECIMAL collection_amount
        VARCHAR collection_method
    }
```

### 6.1 应付账款表 (accounts_payable)

#### 表说明：存储应付账款基本信息

| 字段名               | 类型            | 说明        | 约束                 |
|-------------------|---------------|-----------|--------------------|
| id                | BIGINT        | 主键        | PRIMARY KEY        |
| tenant_id         | BIGINT        | 租户ID      | NOT NULL           |
| create_time       | DATETIME      | 创建时间      | NOT NULL           |
| update_time       | DATETIME      | 更新时间      |                    |
| created_by        | BIGINT        | 创建人       | NOT NULL           |
| updated_by        | BIGINT        | 更新人       |                    |
| deleted           | TINYINT       | 删除标记      | NOT NULL DEFAULT 0 |
| payable_no        | VARCHAR(50)   | 应付编号      | NOT NULL           |
| purchase_order_id | BIGINT        | 采购订单ID    |                    |
| supplier_id       | BIGINT        | 供应商ID     | NOT NULL           |
| payable_amount    | DECIMAL(10,2) | 应付金额      | NOT NULL           |
| paid_amount       | DECIMAL(10,2) | 已付金额      | NOT NULL DEFAULT 0 |
| unpaid_amount     | DECIMAL(10,2) | 未付金额      | NOT NULL           |
| due_date          | DATETIME      | 到期日期      | NOT NULL           |
| status            | TINYINT       | 状态        | NOT NULL           |
| purchase_order_no | VARCHAR(64)   | 采购订单号（冗余） |                    |
| supplier_name     | VARCHAR(128)  | 供应商名称（冗余） |                    |

**约束**:

- accounts_payable_unique: purchase_order_id 唯一约束

### 6.2 付款记录表 (payment_record)

#### 表说明：存储付款记录信息

| 字段名                 | 类型            | 说明   | 约束                                                    |
|---------------------|---------------|------|-------------------------------------------------------|
| id                  | BIGINT        | 主键   | PRIMARY KEY                                           |
| tenant_id           | BIGINT        | 租户ID | NOT NULL                                              |
| create_time         | DATETIME      | 创建时间 | NOT NULL                                              |
| update_time         | DATETIME      | 更新时间 |                                                       |
| created_by          | BIGINT        | 创建人  | NOT NULL                                              |
| updated_by          | BIGINT        | 更新人  |                                                       |
| deleted             | TINYINT       | 删除标记 | NOT NULL DEFAULT 0                                    |
| payment_no          | VARCHAR(50)   | 付款编号 | NOT NULL                                              |
| payment_date        | DATETIME      | 付款日期 | NOT NULL                                              |
| accounts_payable_id | BIGINT        | 应付ID | NOT NULL, FOREIGN KEY REFERENCES accounts_payable(id) |
| payment_amount      | DECIMAL(10,2) | 付款金额 | NOT NULL                                              |
| payment_method      | VARCHAR(50)   | 付款方式 | NOT NULL                                              |
| remark              | VARCHAR(200)  | 备注   |                                                       |

### 6.3 应收账款表 (accounts_receivable)

#### 表说明：存储应收账款基本信息

| 字段名                | 类型            | 说明     | 约束                 |
|--------------------|---------------|--------|--------------------|
| id                 | BIGINT        | 主键     | PRIMARY KEY        |
| tenant_id          | BIGINT        | 租户ID   | NOT NULL           |
| create_time        | DATETIME      | 创建时间   | NOT NULL           |
| update_time        | DATETIME      | 更新时间   |                    |
| created_by         | BIGINT        | 创建人    | NOT NULL           |
| updated_by         | BIGINT        | 更新人    |                    |
| deleted            | TINYINT       | 删除标记   | NOT NULL DEFAULT 0 |
| receivable_no      | VARCHAR(50)   | 应收编号   | NOT NULL           |
| sale_order_id      | BIGINT        | 销售订单ID |                    |
| customer_id        | BIGINT        | 客户ID   | NOT NULL           |
| receivable_amount  | DECIMAL(10,2) | 应收金额   | NOT NULL           |
| collected_amount   | DECIMAL(10,2) | 已收金额   | NOT NULL DEFAULT 0 |
| uncollected_amount | DECIMAL(10,2) | 未收金额   | NOT NULL           |
| due_date           | DATETIME      | 到期日期   | NOT NULL           |
| status             | TINYINT       | 状态     | NOT NULL           |
| sale_order_no      | VARCHAR(64)   | 销售订单号（冗余） |                    |
| customer_name      | VARCHAR(128)  | 客户名称（冗余） |                    |

**约束**:

- accounts_receivable_unique: sale_order_id 唯一约束

### 6.4 收款记录表 (collection_record)

#### 表说明：存储收款记录信息

| 字段名                    | 类型            | 说明   | 约束                                                       |
|------------------------|---------------|------|----------------------------------------------------------|
| id                     | BIGINT        | 主键   | PRIMARY KEY                                              |
| tenant_id              | BIGINT        | 租户ID | NOT NULL                                                 |
| create_time            | DATETIME      | 创建时间 | NOT NULL                                                 |
| update_time            | DATETIME      | 更新时间 |                                                          |
| created_by             | BIGINT        | 创建人  | NOT NULL                                                 |
| updated_by             | BIGINT        | 更新人  |                                                          |
| deleted                | TINYINT       | 删除标记 | NOT NULL DEFAULT 0                                       |
| collection_no          | VARCHAR(50)   | 收款编号 | NOT NULL                                                 |
| collection_date        | DATETIME      | 收款日期 | NOT NULL                                                 |
| accounts_receivable_id | BIGINT        | 应收ID | NOT NULL, FOREIGN KEY REFERENCES accounts_receivable(id) |
| collection_amount      | DECIMAL(10,2) | 收款金额 | NOT NULL                                                 |
| collection_method      | VARCHAR(50)   | 收款方式 | NOT NULL                                                 |
| remark                 | VARCHAR(200)  | 备注   |                                                          |

## 7. 采购业务流程 ER 图

### 完整采购流程关系图

本图展示从采购申请到入库、应付的完整业务流程中各表的关联关系。

```mermaid
erDiagram
    purchase_apply ||--o{ purchase_apply_item : "1.包含"
    purchase_apply ||--|| purchase_order : "2.审核通过后生成"
    purchase_order ||--o{ purchase_order_item : "3.包含"
    purchase_order ||--|| stock_in : "4.收货后生成"
    stock_in ||--o{ stock_in_item : "5.包含"
    stock_in ||--|| inbound_order : "6.同步生成库存入库单"
    inbound_order ||--o{ inbound_order_item : "7.包含"
    purchase_order ||--|| accounts_payable : "8.生成应付账款"
    accounts_payable ||--o{ payment_record : "9.付款记录"
    
    supplier ||--o{ purchase_order : "供应商"
    supplier ||--o{ stock_in : "供应商"
    supplier ||--o{ accounts_payable : "供应商"
    
    warehouse ||--o{ stock_in : "入库仓库"
    warehouse ||--o{ inbound_order : "入库仓库"
    
    material ||--o{ purchase_apply_item : "申请物料"
    material ||--o{ purchase_order_item : "采购物料"
    material ||--o{ stock_in_item : "入库物料"
    material ||--o{ inbound_order_item : "库存物料"
    
    inventory ||--o{ inbound_order_item : "更新库存"
    
    purchase_apply {
        BIGINT id PK
        VARCHAR apply_no "申请编号"
        DATETIME apply_date "申请日期"
        VARCHAR applicant "申请人ID"
        VARCHAR applicant_name "申请人姓名"
        TINYINT audit_status "0待审核/1通过/2拒绝"
        DECIMAL total_amount "总金额"
    }
    purchase_apply_item {
        BIGINT id PK
        BIGINT purchase_apply_id FK
        BIGINT material_id FK
        DECIMAL apply_quantity "申请数量"
        VARCHAR purpose "用途"
    }
    purchase_order {
        BIGINT id PK
        VARCHAR order_no "订单编号"
        DATETIME purchase_date "采购日期"
        BIGINT supplier_id FK
        BIGINT source_apply_id FK "来源申请ID"
        VARCHAR supplier_name "供应商名称(冗余)"
        TINYINT status "0草稿/1已提交/2已完成/3已取消"
        DECIMAL total_amount "总金额"
    }
    purchase_order_item {
        BIGINT id PK
        BIGINT purchase_order_id FK
        BIGINT material_id FK
        DECIMAL quantity "采购数量"
        DECIMAL unit_price "单价"
        DECIMAL subtotal "小计"
    }
    stock_in {
        BIGINT id PK
        VARCHAR stock_in_no "入库单号"
        DATETIME stock_in_date "入库日期"
        BIGINT supplier_id FK
        BIGINT purchase_order_id FK
        BIGINT warehouse_id FK
        VARCHAR supplier_name "供应商名称(冗余)"
        VARCHAR purchase_order_no "采购订单号(冗余)"
        VARCHAR warehouse_name "仓库名称(冗余)"
        TINYINT status "0待入库/1部分入库/2已完成"
        DECIMAL total_amount "总金额"
    }
    stock_in_item {
        BIGINT id PK
        BIGINT stock_in_id FK
        BIGINT material_id FK
        DECIMAL stock_in_quantity "入库数量"
        DECIMAL unit_price "单价"
        DECIMAL subtotal "小计"
        VARCHAR batch_no "批次号"
    }
    inbound_order {
        BIGINT id PK
        VARCHAR inbound_no "入库编号"
        DATETIME inbound_date "入库日期"
        BIGINT purchase_order_id FK "唯一关联"
        BIGINT warehouse_id FK
        VARCHAR purchase_order_no "采购订单号(冗余)"
        VARCHAR warehouse_name "仓库名称(冗余)"
        DECIMAL total_amount "总金额"
        TINYINT status "0待确认/1已确认"
    }
    inbound_order_item {
        BIGINT id PK
        BIGINT inbound_order_id FK
        BIGINT material_id FK
        DECIMAL inbound_quantity "入库数量"
        DECIMAL actual_unit_price "实际单价"
        DECIMAL subtotal "小计"
        VARCHAR batch_no "批次号"
        VARCHAR location_no "库位号"
    }
    accounts_payable {
        BIGINT id PK
        VARCHAR payable_no "应付编号"
        BIGINT purchase_order_id FK "唯一关联"
        BIGINT supplier_id FK
        VARCHAR purchase_order_no "采购订单号(冗余)"
        VARCHAR supplier_name "供应商名称(冗余)"
        DECIMAL payable_amount "应付金额"
        DECIMAL paid_amount "已付金额"
        DECIMAL unpaid_amount "未付金额"
        DATETIME due_date "到期日期"
        TINYINT status "0未付款/1部分付款/2已付清"
    }
    payment_record {
        BIGINT id PK
        VARCHAR payment_no "付款编号"
        DATETIME payment_date "付款日期"
        BIGINT accounts_payable_id FK
        DECIMAL payment_amount "付款金额"
        VARCHAR payment_method "付款方式"
    }
    supplier {
        BIGINT id PK
        VARCHAR supplier_code "供应商编码"
        VARCHAR supplier_name "供应商名称"
        VARCHAR contact_person "联系人"
        VARCHAR contact_phone "联系方式"
    }
    warehouse {
        BIGINT id PK
        VARCHAR warehouse_code "仓库编码"
        VARCHAR warehouse_name "仓库名称"
        VARCHAR manager "负责人"
    }
    material {
        BIGINT id PK
        VARCHAR material_code "物料编码"
        VARCHAR material_name "物料名称"
        VARCHAR unit "单位"
        DECIMAL price "单价"
    }
    inventory {
        BIGINT id PK
        BIGINT material_id FK
        BIGINT warehouse_id FK
        DECIMAL current_quantity "当前库存"
        DECIMAL safety_stock "安全库存"
        VARCHAR batch_no "批次号"
        VARCHAR location_no "库位号"
    }
```

### 采购业务流程说明

**流程步骤**:

1. **采购申请阶段**: 创建 `purchase_apply` 和 `purchase_apply_item`,状态为待审核
2. **申请审核**: 审核通过后,根据申请生成 `purchase_order` 和 `purchase_order_item`,记录 `source_apply_id`
3. **采购执行**: 采购订单状态流转(草稿→已提交→已完成)
4. **收货入库**: 根据采购订单生成 `stock_in` 和 `stock_in_item`,支持分批入库
5. **库存同步**: 采购入库单同步生成 `inbound_order` 和 `inbound_order_item`,并更新 `inventory` 库存
6. **应付生成**: 采购订单完成后自动生成 `accounts_payable`,与采购订单一一对应
7. **付款处理**: 对应付账款进行付款,生成 `payment_record`,更新已付/未付金额

**关键字段说明**:

- **冗余字段**: `supplier_name`、`purchase_order_no`、`warehouse_name` 等冗余字段用于减少关联查询,提升性能
- **唯一约束**: `inbound_order.purchase_order_id` 和 `accounts_payable.purchase_order_id` 都有唯一约束,确保一对一关系
- **状态管理**: 每个主表都有 `status` 字段,通过状态机控制业务流程流转
