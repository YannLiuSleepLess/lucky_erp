-- dev.dept definition

-- Drop table

-- DROP TABLE dept;

CREATE TABLE dept
(
    id          int8           NOT NULL,
    tenant_id   int8           NOT NULL,
    create_time timestamp      NOT NULL,
    update_time timestamp NULL,
    created_by  int8           NOT NULL,
    updated_by  int8 NULL,
    deleted     int2 DEFAULT 0 NOT NULL,
    dept_name   varchar(50)    NOT NULL,
    manager     varchar(50) NULL,
    contact     varchar(20) NULL,
    parent_id   int8 NULL,
    CONSTRAINT dept_pkey PRIMARY KEY (id)
);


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


-- dev.menu definition

-- Drop table

-- DROP TABLE menu;

CREATE TABLE menu
(
    id              int8           NOT NULL,
    tenant_id       int8           NOT NULL,
    create_time     timestamp      NOT NULL,
    update_time     timestamp NULL,
    created_by      int8           NOT NULL,
    updated_by      int8 NULL,
    deleted         int2 DEFAULT 0 NOT NULL,
    menu_name       varchar(50)    NOT NULL,
    menu_type       int2           NOT NULL,
    permission_flag varchar(100) NULL,
    "path"          varchar(200) NULL,
    icon            varchar(50) NULL,
    sort            int4 NULL,
    parent_id       int8 NULL,
    CONSTRAINT menu_pkey PRIMARY KEY (id)
);


-- dev."role" definition

-- Drop table

-- DROP TABLE "role";

CREATE TABLE "role"
(
    id              int8           NOT NULL,
    tenant_id       int8           NOT NULL,
    create_time     timestamp      NOT NULL,
    update_time     timestamp NULL,
    created_by      int8           NOT NULL,
    updated_by      int8 NULL,
    deleted         int2 DEFAULT 0 NOT NULL,
    role_code       varchar(50)    NOT NULL,
    role_name       varchar(50)    NOT NULL,
    role_desc       varchar(200) NULL,
    permission_flag varchar(100) NULL,
    status          int2 NULL,
    CONSTRAINT role_pkey PRIMARY KEY (id)
);


-- dev.tenant definition

-- Drop table

-- DROP TABLE tenant;

CREATE TABLE tenant
(
    id               int8           NOT NULL,
    tenant_id        int8           NOT NULL,
    create_time      timestamp      NOT NULL,
    update_time      timestamp NULL,
    created_by       int8           NOT NULL,
    updated_by       int8 NULL,
    deleted          int2 DEFAULT 0 NOT NULL,
    tenant_custom_id varchar(50) NULL,
    tenant_name      varchar(100)   NOT NULL,
    tenant_code      varchar(50)    NOT NULL,
    contact          varchar(50) NULL,
    contact_phone    varchar(20) NULL,
    status           int2 NULL,
    CONSTRAINT tenant_pkey PRIMARY KEY (id)
);


-- dev."user" definition

-- Drop table

-- DROP TABLE "user";

CREATE TABLE "user"
(
    id           int8           NOT NULL,
    tenant_id    int8           NOT NULL,
    create_time  timestamp      NOT NULL,
    update_time  timestamp NULL,
    created_by   int8           NOT NULL,
    updated_by   int8 NULL,
    deleted      int2 DEFAULT 0 NOT NULL,
    "name"       varchar(50)    NOT NULL,
    phone        varchar(20) NULL,
    email        varchar(100) NULL,
    gender       int2 NULL,
    status       int2 NULL,
    dept_id      int8 NULL,
    account      varchar(50)    NOT NULL,
    "password"   varchar(100)   NOT NULL,
    login_status int2 NULL,
    CONSTRAINT user_pkey PRIMARY KEY (id)
);


-- dev.role_menu definition

-- Drop table

-- DROP TABLE role_menu;

CREATE TABLE role_menu
(
    id          int8           NOT NULL,
    tenant_id   int8           NOT NULL,
    create_time timestamp      NOT NULL,
    update_time timestamp NULL,
    created_by  int8           NOT NULL,
    updated_by  int8 NULL,
    deleted     int2 DEFAULT 0 NOT NULL,
    role_id     int8           NOT NULL,
    menu_id     int8           NOT NULL,
    CONSTRAINT role_menu_pkey PRIMARY KEY (id),
    CONSTRAINT role_menu_menu_id_fkey FOREIGN KEY (menu_id) REFERENCES menu (id),
    CONSTRAINT role_menu_role_id_fkey FOREIGN KEY (role_id) REFERENCES "role" (id)
);


-- dev.user_role definition

-- Drop table

-- DROP TABLE user_role;

CREATE TABLE user_role
(
    id          int8           NOT NULL,
    tenant_id   int8           NOT NULL,
    create_time timestamp      NOT NULL,
    update_time timestamp NULL,
    created_by  int8           NOT NULL,
    updated_by  int8 NULL,
    deleted     int2 DEFAULT 0 NOT NULL,
    user_id     int8           NOT NULL,
    role_id     int8           NOT NULL,
    CONSTRAINT user_role_pkey PRIMARY KEY (id),
    CONSTRAINT user_role_role_id_fkey FOREIGN KEY (role_id) REFERENCES "role" (id),
    CONSTRAINT user_role_user_id_fkey FOREIGN KEY (user_id) REFERENCES "user" (id)
);