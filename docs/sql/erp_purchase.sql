-- dev.domain_event_outbox definition

-- Drop table

-- DROP TABLE domain_event_outbox;

CREATE TABLE domain_event_outbox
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
CREATE INDEX idx_outbox_create_time ON dev.domain_event_outbox USING btree (create_time);
CREATE INDEX idx_outbox_status ON dev.domain_event_outbox USING btree (status);
CREATE INDEX idx_outbox_tenant ON dev.domain_event_outbox USING btree (tenant_id, status);


-- dev.purchase_apply definition

-- Drop table

-- DROP TABLE purchase_apply;

CREATE TABLE purchase_apply
(
    id             int8           NOT NULL,
    tenant_id      int8           NOT NULL,
    create_time    timestamp      NOT NULL,
    update_time    timestamp NULL,
    created_by     int8           NOT NULL,
    updated_by     int8 NULL,
    deleted        int2 DEFAULT 0 NOT NULL,
    apply_no       varchar(50)    NOT NULL,
    apply_date     timestamp      NOT NULL,
    applicant      varchar(50)    NOT NULL,
    audit_status   int2           NOT NULL,
    total_amount   numeric(10, 2) NOT NULL,
    remark         varchar(200) NULL,
    applicant_name varchar(50) NULL,
    CONSTRAINT purchase_apply_pkey PRIMARY KEY (id)
);


-- dev.purchase_order definition

-- Drop table

-- DROP TABLE purchase_order;

CREATE TABLE purchase_order
(
    id              int8           NOT NULL,
    tenant_id       int8           NOT NULL,
    create_time     timestamp      NOT NULL,
    update_time     timestamp NULL,
    created_by      int8           NOT NULL,
    updated_by      int8 NULL,
    deleted         int2 DEFAULT 0 NOT NULL,
    order_no        varchar(50)    NOT NULL,
    purchase_date   timestamp      NOT NULL,
    supplier_id     int8           NOT NULL,
    status          int2           NOT NULL,
    total_amount    numeric(10, 2) NOT NULL,
    remark          varchar(200) NULL,
    source_apply_id int8 NULL,
    supplier_name   varchar(100) NULL,
    CONSTRAINT purchase_order_pkey PRIMARY KEY (id)
);


-- dev.stock_in definition

-- Drop table

-- DROP TABLE stock_in;

CREATE TABLE stock_in
(
    id                int8           NOT NULL,
    tenant_id         int8           NOT NULL,
    create_time       timestamp      NOT NULL,
    update_time       timestamp NULL,
    created_by        int8           NOT NULL,
    updated_by        int8 NULL,
    deleted           int2 DEFAULT 0 NOT NULL,
    stock_in_no       varchar(50)    NOT NULL,
    stock_in_date     timestamp NULL,
    supplier_id       int8           NOT NULL,
    purchase_order_id int8 NULL,
    warehouse_id      int8           NOT NULL,
    status            int2           NOT NULL,
    total_amount      numeric(10, 2) NOT NULL,
    remark            varchar(200) NULL,
    supplier_name     varchar(100) NULL,
    purchase_order_no varchar(50) NULL,
    warehouse_name    varchar(100) NULL,
    CONSTRAINT stock_in_pkey PRIMARY KEY (id)
);


-- dev.purchase_apply_item definition

-- Drop table

-- DROP TABLE purchase_apply_item;

CREATE TABLE purchase_apply_item
(
    id                int8           NOT NULL,
    tenant_id         int8           NOT NULL,
    create_time       timestamp      NOT NULL,
    update_time       timestamp NULL,
    created_by        int8           NOT NULL,
    updated_by        int8 NULL,
    deleted           int2 DEFAULT 0 NOT NULL,
    purchase_apply_id int8           NOT NULL,
    material_id       int8           NOT NULL,
    apply_quantity    numeric(10, 2) NOT NULL,
    purpose           varchar(200) NULL,
    CONSTRAINT purchase_apply_item_pkey PRIMARY KEY (id),
    CONSTRAINT purchase_apply_item_purchase_apply_id_fkey FOREIGN KEY (purchase_apply_id) REFERENCES purchase_apply (id)
);


-- dev.purchase_order_item definition

-- Drop table

-- DROP TABLE purchase_order_item;

CREATE TABLE purchase_order_item
(
    id                int8           NOT NULL,
    tenant_id         int8           NOT NULL,
    create_time       timestamp      NOT NULL,
    update_time       timestamp NULL,
    created_by        int8           NOT NULL,
    updated_by        int8 NULL,
    deleted           int2 DEFAULT 0 NOT NULL,
    purchase_order_id int8           NOT NULL,
    material_id       int8           NOT NULL,
    quantity          numeric(10, 2) NOT NULL,
    unit_price        numeric(10, 2) NOT NULL,
    subtotal          numeric(10, 2) NOT NULL,
    CONSTRAINT purchase_order_item_pkey PRIMARY KEY (id),
    CONSTRAINT purchase_order_item_purchase_order_id_fkey FOREIGN KEY (purchase_order_id) REFERENCES purchase_order (id)
);


-- dev.stock_in_item definition

-- Drop table

-- DROP TABLE stock_in_item;

CREATE TABLE stock_in_item
(
    id                int8           NOT NULL,
    tenant_id         int8           NOT NULL,
    create_time       timestamp      NOT NULL,
    update_time       timestamp NULL,
    created_by        int8           NOT NULL,
    updated_by        int8 NULL,
    deleted           int2 DEFAULT 0 NOT NULL,
    stock_in_id       int8           NOT NULL,
    material_id       int8           NOT NULL,
    stock_in_quantity numeric(10, 2) NOT NULL,
    unit_price        numeric(10, 2) NOT NULL,
    subtotal          numeric(10, 2) NOT NULL,
    batch_no          varchar(50) NULL,
    CONSTRAINT stock_in_item_pkey PRIMARY KEY (id),
    CONSTRAINT stock_in_item_stock_in_id_fkey FOREIGN KEY (stock_in_id) REFERENCES stock_in (id)
);