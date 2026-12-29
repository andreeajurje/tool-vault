CREATE TABLE tool (
    id                    uuid PRIMARY KEY,
    owner_id              varchar(64)   NOT NULL,
    created_at            timestamptz   NOT NULL,
    brand                 varchar(100)  NOT NULL,
    name                  varchar(200)  NOT NULL,
    code                  varchar(100),
    category              varchar(100)  NOT NULL,
    tool_type             varchar(50)   NOT NULL,
    battery_platform      varchar(100),
    image                 varchar(2000),
    description           varchar(2000),
    manual_url            varchar(2000),
    serial_number         varchar(100),
    purchase_date         date,
    warranty_months       integer CHECK (warranty_months >= 0),
    maintenance_status    varchar(20)   NOT NULL,
    maintenance_drop_off  date,
    maintenance_pick_up   date,
    CHECK (maintenance_pick_up >= maintenance_drop_off)
);
CREATE INDEX tool_owner ON tool (owner_id, created_at DESC);

CREATE TABLE tool_compatible_accessory (
    tool_id   uuid          NOT NULL REFERENCES tool (id) ON DELETE CASCADE,
    position  integer       NOT NULL,
    name      varchar(200)  NOT NULL,
    code      varchar(100),
    PRIMARY KEY (tool_id, position)
);

CREATE TABLE accessory (
    id               uuid PRIMARY KEY,
    owner_id         varchar(64)   NOT NULL,
    created_at       timestamptz   NOT NULL,
    brand            varchar(100),
    name             varchar(200)  NOT NULL,
    code             varchar(100),
    category         varchar(100)  NOT NULL,
    stock            integer       NOT NULL CHECK (stock >= 0),
    min_stock        integer       NOT NULL CHECK (min_stock >= 0),
    compatible_with  varchar(200),
    price            numeric(10, 2) CHECK (price >= 0),
    description      varchar(2000),
    image            varchar(2000)
);
CREATE INDEX accessory_owner ON accessory (owner_id, created_at DESC);
