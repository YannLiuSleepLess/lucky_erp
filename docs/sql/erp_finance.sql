-- prod.accounts_payable definition

-- Drop table

-- DROP TABLE prod.accounts_payable;

CREATE TABLE prod.accounts_payable
(
    id                int8                     NOT NULL,
    tenant_id         int8                     NOT NULL,
    create_time       timestamp                NOT NULL,
    update_time       timestamp NULL,
    created_by        int8                     NOT NULL,
    updated_by        int8 NULL,
    deleted           int2           DEFAULT 0 NOT NULL,
    payable_no        varchar(50)              NOT NULL,
    purchase_order_id int8 NULL,
    supplier_id       int8                     NOT NULL,
    payable_amount    numeric(10, 2)           NOT NULL,
    paid_amount       numeric(10, 2) DEFAULT 0 NOT NULL,
    unpaid_amount     numeric(10, 2)           NOT NULL,
    due_date          timestamp                NOT NULL,
    status            int2                     NOT NULL,
    purchase_order_no varchar(64) NULL,
    supplier_name     varchar(128) NULL,
    CONSTRAINT accounts_payable_pkey PRIMARY KEY (id),
    CONSTRAINT accounts_payable_unique UNIQUE (purchase_order_id)
);


-- prod.accounts_receivable definition

-- Drop table

-- DROP TABLE prod.accounts_receivable;

CREATE TABLE prod.accounts_receivable
(
    id                 int8                     NOT NULL,
    tenant_id          int8                     NOT NULL,
    create_time        timestamp                NOT NULL,
    update_time        timestamp NULL,
    created_by         int8                     NOT NULL,
    updated_by         int8 NULL,
    deleted            int2           DEFAULT 0 NOT NULL,
    receivable_no      varchar(50)              NOT NULL,
    sale_order_id      int8 NULL,
    customer_id        int8                     NOT NULL,
    receivable_amount  numeric(10, 2)           NOT NULL,
    collected_amount   numeric(10, 2) DEFAULT 0 NOT NULL,
    uncollected_amount numeric(10, 2)           NOT NULL,
    due_date           timestamp                NOT NULL,
    status             int2                     NOT NULL,
    sale_order_no      varchar(64) NULL,
    customer_name      varchar(128) NULL,
    CONSTRAINT accounts_receivable_pkey PRIMARY KEY (id),
    CONSTRAINT accounts_receivable_unique UNIQUE (sale_order_id)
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


-- prod.collection_record definition

-- Drop table

-- DROP TABLE prod.collection_record;

CREATE TABLE prod.collection_record
(
    id                     int8           NOT NULL,
    tenant_id              int8           NOT NULL,
    create_time            timestamp      NOT NULL,
    update_time            timestamp NULL,
    created_by             int8           NOT NULL,
    updated_by             int8 NULL,
    deleted                int2 DEFAULT 0 NOT NULL,
    collection_no          varchar(50)    NOT NULL,
    collection_date        timestamp      NOT NULL,
    accounts_receivable_id int8           NOT NULL,
    collection_amount      numeric(10, 2) NOT NULL,
    collection_method      varchar(50)    NOT NULL,
    remark                 varchar(200) NULL,
    CONSTRAINT collection_record_pkey PRIMARY KEY (id),
    CONSTRAINT collection_record_accounts_receivable_id_fkey FOREIGN KEY (accounts_receivable_id) REFERENCES prod.accounts_receivable (id)
);


-- prod.payment_record definition

-- Drop table

-- DROP TABLE prod.payment_record;

CREATE TABLE prod.payment_record
(
    id                  int8           NOT NULL,
    tenant_id           int8           NOT NULL,
    create_time         timestamp      NOT NULL,
    update_time         timestamp NULL,
    created_by          int8           NOT NULL,
    updated_by          int8 NULL,
    deleted             int2 DEFAULT 0 NOT NULL,
    payment_no          varchar(50)    NOT NULL,
    payment_date        timestamp      NOT NULL,
    accounts_payable_id int8           NOT NULL,
    payment_amount      numeric(10, 2) NOT NULL,
    payment_method      varchar(50)    NOT NULL,
    remark              varchar(200) NULL,
    CONSTRAINT payment_record_pkey PRIMARY KEY (id),
    CONSTRAINT payment_record_accounts_payable_id_fkey FOREIGN KEY (accounts_payable_id) REFERENCES prod.accounts_payable (id)
);