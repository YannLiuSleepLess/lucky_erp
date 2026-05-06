-- prod.domain_event_outbox definition

-- Drop table

-- DROP TABLE prod.domain_event_outbox;

CREATE TABLE prod.domain_event_outbox
(
    id             int8                    NOT NULL,
    tenant_id      int8                    NOT NULL,
    event_id       varchar(64)             NOT NULL,
    event_type     varchar(100)            NOT NULL,
    aggregate_id   int8                    NOT NULL,
    aggregate_type varchar(100) NULL,
    event_data     text                    NOT NULL,
    routing_key    varchar(100)            NOT NULL,
    status         int2      DEFAULT 0     NOT NULL,
    retry_count    int4      DEFAULT 0 NULL,
    error_message  text NULL,
    sent_at        timestamp NULL,
    create_time    timestamp DEFAULT now() NOT NULL,
    update_time    timestamp NULL,
    created_by     int8 NULL,
    updated_by     int8 NULL,
    deleted        int2      DEFAULT 0     NOT NULL,
    CONSTRAINT domain_event_outbox_event_id_key UNIQUE (event_id),
    CONSTRAINT domain_event_outbox_pkey PRIMARY KEY (id)
);
CREATE INDEX idx_outbox_create_time ON prod.domain_event_outbox USING btree (create_time);
CREATE INDEX idx_outbox_status ON prod.domain_event_outbox USING btree (status);
CREATE INDEX idx_outbox_tenant ON prod.domain_event_outbox USING btree (tenant_id, status);


-- prod.inbound_order definition

-- Drop table

-- DROP TABLE prod.inbound_order;

CREATE TABLE prod.inbound_order
(
    id                int8           NOT NULL,
    tenant_id         int8           NOT NULL,
    create_time       timestamp      NOT NULL,
    update_time       timestamp NULL,
    created_by        int8           NOT NULL,
    updated_by        int8 NULL,
    deleted           int2 DEFAULT 0 NOT NULL,
    inbound_no        varchar(50)    NOT NULL,
    inbound_date      timestamp NULL,
    purchase_order_id int8 NULL,
    warehouse_id      int8           NOT NULL,
    total_amount      numeric(10, 2) NOT NULL,
    status            int2           NOT NULL,
    remark            varchar(200) NULL,
    purchase_order_no varchar(50) NULL,
    warehouse_name    varchar(100) NULL,
    CONSTRAINT inbound_order_pkey PRIMARY KEY (id),
    CONSTRAINT inbound_order_unique UNIQUE (purchase_order_id)
);


-- prod.inventory definition

-- Drop table

-- DROP TABLE prod.inventory;

CREATE TABLE prod.inventory
(
    id               int8           NOT NULL,
    tenant_id        int8           NOT NULL,
    create_time      timestamp      NOT NULL,
    update_time      timestamp NULL,
    created_by       int8           NOT NULL,
    updated_by       int8 NULL,
    deleted          int2 DEFAULT 0 NOT NULL,
    material_id      int8           NOT NULL,
    warehouse_id     int8           NOT NULL,
    current_quantity numeric(10, 2) NOT NULL,
    safety_stock     numeric(10, 2) NULL,
    inventory_status int2 NULL,
    batch_no         varchar(50) NULL,
    location_no      varchar(50) NULL,
    material_code    varchar(50) NULL,
    material_name    varchar(100) NULL,
    warehouse_code   varchar(50) NULL,
    warehouse_name   varchar(100) NULL,
    CONSTRAINT inventory_pkey PRIMARY KEY (id)
);


-- prod.inventory_check definition

-- Drop table

-- DROP TABLE prod.inventory_check;

CREATE TABLE prod.inventory_check
(
    id             int8           NOT NULL,
    tenant_id      int8           NOT NULL,
    create_time    timestamp      NOT NULL,
    update_time    timestamp NULL,
    created_by     int8           NOT NULL,
    updated_by     int8 NULL,
    deleted        int2 DEFAULT 0 NOT NULL,
    check_no       varchar(50)    NOT NULL,
    check_date     timestamp      NOT NULL,
    warehouse_id   int8           NOT NULL,
    status         int2           NOT NULL,
    remark         varchar(200) NULL,
    warehouse_name varchar(100) NULL,
    CONSTRAINT inventory_check_pkey PRIMARY KEY (id)
);


-- prod.outbound_order definition

-- Drop table

-- DROP TABLE prod.outbound_order;

CREATE TABLE prod.outbound_order
(
    id             int8           NOT NULL,
    tenant_id      int8           NOT NULL,
    create_time    timestamp      NOT NULL,
    update_time    timestamp NULL,
    created_by     int8           NOT NULL,
    updated_by     int8 NULL,
    deleted        int2 DEFAULT 0 NOT NULL,
    outbound_no    varchar(50)    NOT NULL,
    outbound_date  timestamp NULL,
    sale_order_id  int8 NULL,
    warehouse_id   int8           NOT NULL,
    total_amount   numeric(10, 2) NOT NULL,
    status         int2           NOT NULL,
    remark         varchar(200) NULL,
    sale_order_no  varchar(100) NULL,
    warehouse_name varchar(100) NULL,
    CONSTRAINT outbound_order_pkey PRIMARY KEY (id)
);


-- prod.transfer_order definition

-- Drop table

-- DROP TABLE prod.transfer_order;

CREATE TABLE prod.transfer_order
(
    id                    int8           NOT NULL,
    tenant_id             int8           NOT NULL,
    create_time           timestamp      NOT NULL,
    update_time           timestamp NULL,
    created_by            int8           NOT NULL,
    updated_by            int8 NULL,
    deleted               int2 DEFAULT 0 NOT NULL,
    transfer_no           varchar(50)    NOT NULL,
    transfer_date         timestamp      NOT NULL,
    source_warehouse_id   int8           NOT NULL,
    target_warehouse_id   int8           NOT NULL,
    status                int2           NOT NULL,
    remark                varchar(200) NULL,
    source_warehouse_name varchar(100) NULL,
    target_warehouse_name varchar(100) NULL,
    CONSTRAINT transfer_order_pkey PRIMARY KEY (id)
);


-- prod.inbound_order_item definition

-- Drop table

-- DROP TABLE prod.inbound_order_item;

CREATE TABLE prod.inbound_order_item
(
    id                int8           NOT NULL,
    tenant_id         int8           NOT NULL,
    create_time       timestamp      NOT NULL,
    update_time       timestamp NULL,
    created_by        int8           NOT NULL,
    updated_by        int8 NULL,
    deleted           int2 DEFAULT 0 NOT NULL,
    inbound_order_id  int8           NOT NULL,
    material_id       int8           NOT NULL,
    inbound_quantity  numeric(10, 2) NOT NULL,
    actual_unit_price numeric(10, 2) NOT NULL,
    subtotal          numeric(10, 2) NOT NULL,
    batch_no          varchar(50) NULL,
    location_no       varchar(50) NULL,
    CONSTRAINT inbound_order_item_pkey PRIMARY KEY (id),
    CONSTRAINT inbound_order_item_inbound_order_id_fkey FOREIGN KEY (inbound_order_id) REFERENCES prod.inbound_order (id)
);


-- prod.inventory_check_item definition

-- Drop table

-- DROP TABLE prod.inventory_check_item;

CREATE TABLE prod.inventory_check_item
(
    id                        int8           NOT NULL,
    tenant_id                 int8           NOT NULL,
    create_time               timestamp      NOT NULL,
    update_time               timestamp NULL,
    created_by                int8           NOT NULL,
    updated_by                int8 NULL,
    deleted                   int2 DEFAULT 0 NOT NULL,
    inventory_check_id        int8           NOT NULL,
    material_id               int8           NOT NULL,
    system_inventory_quantity numeric(10, 2) NOT NULL,
    actual_inventory_quantity numeric(10, 2) NOT NULL,
    difference_quantity       numeric(10, 2) NOT NULL,
    difference_reason         varchar(200) NULL,
    batch_no                  varchar(50) NULL,
    location_no               varchar(50) NULL,
    CONSTRAINT inventory_check_item_pkey PRIMARY KEY (id),
    CONSTRAINT inventory_check_item_inventory_check_id_fkey FOREIGN KEY (inventory_check_id) REFERENCES prod.inventory_check (id)
);


-- prod.outbound_order_item definition

-- Drop table

-- DROP TABLE prod.outbound_order_item;

CREATE TABLE prod.outbound_order_item
(
    id                int8           NOT NULL,
    tenant_id         int8           NOT NULL,
    create_time       timestamp      NOT NULL,
    update_time       timestamp NULL,
    created_by        int8           NOT NULL,
    updated_by        int8 NULL,
    deleted           int2 DEFAULT 0 NOT NULL,
    outbound_order_id int8           NOT NULL,
    material_id       int8           NOT NULL,
    outbound_quantity numeric(10, 2) NOT NULL,
    unit_price        numeric(10, 2) NOT NULL,
    subtotal          numeric(10, 2) NOT NULL,
    batch_no          varchar(50) NULL,
    location_no       varchar(50) NULL,
    CONSTRAINT outbound_order_item_pkey PRIMARY KEY (id),
    CONSTRAINT outbound_order_item_outbound_order_id_fkey FOREIGN KEY (outbound_order_id) REFERENCES prod.outbound_order (id)
);


-- prod.transfer_order_item definition

-- Drop table

-- DROP TABLE prod.transfer_order_item;

CREATE TABLE prod.transfer_order_item
(
    id                int8           NOT NULL,
    tenant_id         int8           NOT NULL,
    create_time       timestamp      NOT NULL,
    update_time       timestamp NULL,
    created_by        int8           NOT NULL,
    updated_by        int8 NULL,
    deleted           int2 DEFAULT 0 NOT NULL,
    transfer_order_id int8           NOT NULL,
    material_id       int8           NOT NULL,
    transfer_quantity numeric(10, 2) NOT NULL,
    batch_no          varchar(50) NULL,
    location_no       varchar(50) NULL,
    CONSTRAINT transfer_order_item_pkey PRIMARY KEY (id),
    CONSTRAINT transfer_order_item_transfer_order_id_fkey FOREIGN KEY (transfer_order_id) REFERENCES prod.transfer_order (id)
);