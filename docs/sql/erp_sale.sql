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


-- prod.sale_order definition

-- Drop table

-- DROP TABLE prod.sale_order;

CREATE TABLE prod.sale_order
(
    id            int8           NOT NULL,
    tenant_id     int8           NOT NULL,
    create_time   timestamp      NOT NULL,
    update_time   timestamp NULL,
    created_by    int8           NOT NULL,
    updated_by    int8 NULL,
    deleted       int2 DEFAULT 0 NOT NULL,
    order_no      varchar(50)    NOT NULL,
    sale_date     timestamp      NOT NULL,
    customer_id   int8           NOT NULL,
    status        int2           NOT NULL,
    total_amount  numeric(10, 2) NOT NULL,
    remark        varchar(200) NULL,
    customer_name varchar(100) NULL,
    CONSTRAINT sale_order_pkey PRIMARY KEY (id)
);


-- prod.sale_quote definition

-- Drop table

-- DROP TABLE prod.sale_quote;

CREATE TABLE prod.sale_quote
(
    id              int8           NOT NULL,
    tenant_id       int8           NOT NULL,
    create_time     timestamp      NOT NULL,
    update_time     timestamp NULL,
    created_by      int8           NOT NULL,
    updated_by      int8 NULL,
    deleted         int2 DEFAULT 0 NOT NULL,
    quote_no        varchar(50)    NOT NULL,
    quote_date      timestamp      NOT NULL,
    customer_id     int8           NOT NULL,
    validity_period timestamp      NOT NULL,
    remark          varchar(200) NULL,
    customer_name   varchar(100) NULL,
    status          int4 DEFAULT 0 NOT NULL,
    CONSTRAINT sale_quote_pkey PRIMARY KEY (id)
);


-- prod.stock_out definition

-- Drop table

-- DROP TABLE prod.stock_out;

CREATE TABLE prod.stock_out
(
    id             int8           NOT NULL,
    tenant_id      int8           NOT NULL,
    create_time    timestamp      NOT NULL,
    update_time    timestamp NULL,
    created_by     int8           NOT NULL,
    updated_by     int8 NULL,
    deleted        int2 DEFAULT 0 NOT NULL,
    stock_out_no   varchar(50)    NOT NULL,
    stock_out_date timestamp NULL,
    customer_id    int8           NOT NULL,
    sale_order_id  int8 NULL,
    warehouse_id   int8           NOT NULL,
    status         int2           NOT NULL,
    total_amount   numeric(10, 2) NOT NULL,
    remark         varchar(200) NULL,
    customer_name  varchar(100) NULL,
    warehouse_name varchar(100) NULL,
    order_no       varchar(50) NULL,
    CONSTRAINT stock_out_pkey PRIMARY KEY (id)
);


-- prod.sale_order_item definition

-- Drop table

-- DROP TABLE prod.sale_order_item;

CREATE TABLE prod.sale_order_item
(
    id            int8           NOT NULL,
    tenant_id     int8           NOT NULL,
    create_time   timestamp      NOT NULL,
    update_time   timestamp NULL,
    created_by    int8           NOT NULL,
    updated_by    int8 NULL,
    deleted       int2 DEFAULT 0 NOT NULL,
    sale_order_id int8           NOT NULL,
    material_id   int8           NOT NULL,
    quantity      numeric(10, 2) NOT NULL,
    unit_price    numeric(10, 2) NOT NULL,
    subtotal      numeric(10, 2) NOT NULL,
    CONSTRAINT sale_order_item_pkey PRIMARY KEY (id),
    CONSTRAINT sale_order_item_sale_order_id_fkey FOREIGN KEY (sale_order_id) REFERENCES prod.sale_order (id)
);


-- prod.sale_quote_item definition

-- Drop table

-- DROP TABLE prod.sale_quote_item;

CREATE TABLE prod.sale_quote_item
(
    id               int8           NOT NULL,
    tenant_id        int8           NOT NULL,
    create_time      timestamp      NOT NULL,
    update_time      timestamp NULL,
    created_by       int8           NOT NULL,
    updated_by       int8 NULL,
    deleted          int2 DEFAULT 0 NOT NULL,
    sale_quote_id    int8           NOT NULL,
    material_id      int8           NOT NULL,
    quantity         numeric(10, 2) NOT NULL,
    quote_unit_price numeric(10, 2) NOT NULL,
    subtotal         numeric(10, 2) NOT NULL,
    CONSTRAINT sale_quote_item_pkey PRIMARY KEY (id),
    CONSTRAINT sale_quote_item_sale_quote_id_fkey FOREIGN KEY (sale_quote_id) REFERENCES prod.sale_quote (id)
);


-- prod.stock_out_item definition

-- Drop table

-- DROP TABLE prod.stock_out_item;

CREATE TABLE prod.stock_out_item
(
    id                 int8           NOT NULL,
    tenant_id          int8           NOT NULL,
    create_time        timestamp      NOT NULL,
    update_time        timestamp NULL,
    created_by         int8           NOT NULL,
    updated_by         int8 NULL,
    deleted            int2 DEFAULT 0 NOT NULL,
    stock_out_id       int8           NOT NULL,
    material_id        int8           NOT NULL,
    stock_out_quantity numeric(10, 2) NOT NULL,
    unit_price         numeric(10, 2) NOT NULL,
    subtotal           numeric(10, 2) NOT NULL,
    batch_no           varchar(50) NULL,
    location_no        varchar(50) NULL,
    CONSTRAINT stock_out_item_pkey PRIMARY KEY (id),
    CONSTRAINT stock_out_item_stock_out_id_fkey FOREIGN KEY (stock_out_id) REFERENCES prod.stock_out (id)
);