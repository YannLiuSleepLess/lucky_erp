-- prod.customer definition

-- Drop table

-- DROP TABLE prod.customer;

CREATE TABLE prod.customer
(
    id                         int8           NOT NULL,
    tenant_id                  int8           NOT NULL,
    create_time                timestamp      NOT NULL,
    update_time                timestamp NULL,
    created_by                 int8           NOT NULL,
    updated_by                 int8 NULL,
    deleted                    int2 DEFAULT 0 NOT NULL,
    customer_name              varchar(100)   NOT NULL,
    customer_code              varchar(50)    NOT NULL,
    industry                   varchar(50) NULL,
    settlement_method          varchar(50) NULL,
    reconciliation_cycle       varchar(50) NULL,
    contact_person             varchar(50) NULL,
    contact_phone              varchar(20) NULL,
    address                    varchar(200) NULL,
    remark                     varchar(200) NULL,
    credit_rating              varchar(20) NULL,
    unified_social_credit_code varchar(50) NULL,
    status                     int2 NULL,
    CONSTRAINT customer_pkey PRIMARY KEY (id)
);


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


-- prod.material definition

-- Drop table

-- DROP TABLE prod.material;

CREATE TABLE prod.material
(
    id                       int8           NOT NULL,
    tenant_id                int8           NOT NULL,
    create_time              timestamp      NOT NULL,
    update_time              timestamp NULL,
    created_by               int8           NOT NULL,
    updated_by               int8 NULL,
    deleted                  int2 DEFAULT 0 NOT NULL,
    material_name            varchar(100)   NOT NULL,
    material_code            varchar(50)    NOT NULL,
    spec                     varchar(100) NULL,
    unit                     varchar(20)    NOT NULL,
    price                    numeric(10, 2) NULL,
    category                 varchar(50) NULL,
    brand                    varchar(50) NULL,
    purchase_reference_price numeric(10, 2) NULL,
    sale_reference_price     numeric(10, 2) NULL,
    remark                   varchar(200) NULL,
    status                   int2 NULL,
    CONSTRAINT material_pkey PRIMARY KEY (id)
);


-- prod.material_supplier_relation definition

-- Drop table

-- DROP TABLE prod.material_supplier_relation;

CREATE TABLE prod.material_supplier_relation
(
    id            int8           NOT NULL,
    tenant_id     int8           NOT NULL,
    create_time   timestamp      NOT NULL,
    update_time   timestamp NULL,
    created_by    int8           NOT NULL,
    updated_by    int8 NULL,
    deleted       int2 DEFAULT 0 NOT NULL,
    material_id   int8           NOT NULL,
    supplier_id   int8           NOT NULL,
    supply_price  numeric(10, 2) NULL,
    delivery_days int4 NULL,
    is_default    int2 DEFAULT 0 NOT NULL,
    status        int2 DEFAULT 1 NOT NULL,
    CONSTRAINT material_supplier_relation_pkey PRIMARY KEY (id),
    CONSTRAINT uk_material_supplier UNIQUE (material_id, supplier_id)
);
CREATE INDEX idx_material_supplier_material_id ON prod.material_supplier_relation USING btree (material_id);
CREATE INDEX idx_material_supplier_supplier_id ON prod.material_supplier_relation USING btree (supplier_id);


-- prod.supplier definition

-- Drop table

-- DROP TABLE prod.supplier;

CREATE TABLE prod.supplier
(
    id                         int8           NOT NULL,
    tenant_id                  int8           NOT NULL,
    create_time                timestamp      NOT NULL,
    update_time                timestamp NULL,
    created_by                 int8           NOT NULL,
    updated_by                 int8 NULL,
    deleted                    int2 DEFAULT 0 NOT NULL,
    supplier_name              varchar(100)   NOT NULL,
    supplier_code              varchar(50)    NOT NULL,
    main_category              varchar(50) NULL,
    settlement_method          varchar(50) NULL,
    supply_cycle               varchar(50) NULL,
    taxpayer_type              varchar(50) NULL,
    contact_person             varchar(50) NULL,
    contact_phone              varchar(20) NULL,
    address                    varchar(200) NULL,
    cooperation_status         int2 NULL,
    credit_rating              varchar(20) NULL,
    unified_social_credit_code varchar(50) NULL,
    status                     int2 NULL,
    CONSTRAINT supplier_pkey PRIMARY KEY (id)
);


-- prod.warehouse definition

-- Drop table

-- DROP TABLE prod.warehouse;

CREATE TABLE prod.warehouse
(
    id                       int8           NOT NULL,
    tenant_id                int8           NOT NULL,
    create_time              timestamp      NOT NULL,
    update_time              timestamp NULL,
    created_by               int8           NOT NULL,
    updated_by               int8 NULL,
    deleted                  int2 DEFAULT 0 NOT NULL,
    warehouse_name           varchar(100)   NOT NULL,
    warehouse_code           varchar(50)    NOT NULL,
    region                   varchar(100) NULL,
    address                  varchar(200) NULL,
    manager                  varchar(50) NULL,
    contact_phone            varchar(20) NULL,
    storage_capacity         numeric(10, 2) NULL,
    allow_negative_inventory int2 DEFAULT 0 NOT NULL,
    status                   int2 NULL,
    CONSTRAINT warehouse_pkey PRIMARY KEY (id)
);