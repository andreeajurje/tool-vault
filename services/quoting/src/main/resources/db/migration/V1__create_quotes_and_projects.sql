-- Everything a quote uses is copied here, so later changes of the catalogue or of the client don't
-- affect it. Amounts are in RON.

-- Calculated work: the content of a quote or of an addition. It is replaced, never changed.
CREATE TABLE work (
    id        uuid PRIMARY KEY,
    job_type  varchar(50)    NOT NULL,
    name_ro   varchar(200)   NOT NULL,
    name_en   varchar(200)   NOT NULL,
    total     numeric(19, 2) NOT NULL CHECK (total >= 0)
);

CREATE TABLE work_answer (
    work_id   uuid        NOT NULL REFERENCES work (id) ON DELETE CASCADE,
    question  varchar(50) NOT NULL,
    answer    varchar(50) NOT NULL,
    PRIMARY KEY (work_id, question)
);

CREATE TABLE work_operation (
    work_id   uuid           NOT NULL REFERENCES work (id) ON DELETE CASCADE,
    position  integer        NOT NULL,
    code      varchar(50)    NOT NULL,
    name_ro   varchar(200)   NOT NULL,
    name_en   varchar(200)   NOT NULL,
    unit      varchar(20)    NOT NULL,
    price     numeric(10, 2) NOT NULL CHECK (price >= 0),
    quantity  numeric(19, 3) NOT NULL CHECK (quantity > 0),
    total     numeric(19, 2) NOT NULL CHECK (total >= 0),
    PRIMARY KEY (work_id, position)
);

CREATE TABLE work_tool (
    work_id   uuid         NOT NULL REFERENCES work (id) ON DELETE CASCADE,
    position  integer      NOT NULL,
    code      varchar(50)  NOT NULL,
    name_ro   varchar(200) NOT NULL,
    name_en   varchar(200) NOT NULL,
    PRIMARY KEY (work_id, position)
);

CREATE TABLE work_material (
    work_id   uuid           NOT NULL REFERENCES work (id) ON DELETE CASCADE,
    position  integer        NOT NULL,
    code      varchar(50)    NOT NULL,
    name_ro   varchar(200)   NOT NULL,
    name_en   varchar(200)   NOT NULL,
    unit      varchar(20)    NOT NULL,
    quantity  numeric(19, 3) NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (work_id, position)
);

CREATE TABLE project (
    id          uuid PRIMARY KEY,
    owner_id    varchar(64) NOT NULL,
    created_at  timestamptz NOT NULL
);
CREATE INDEX project_owner ON project (owner_id, created_at DESC);

CREATE TABLE quote (
    id                 uuid PRIMARY KEY,
    owner_id           varchar(64)  NOT NULL,
    created_at         timestamptz  NOT NULL,
    document_language  varchar(2)   NOT NULL,
    client_id          uuid         NOT NULL,
    client_name        varchar(200) NOT NULL,
    client_phone       varchar(50),
    client_email       varchar(200),
    client_address     varchar(500),
    work_id            uuid         NOT NULL UNIQUE REFERENCES work (id),
    -- A quote is a draft until both of these are set
    accepted_at        timestamptz,
    project_id         uuid UNIQUE REFERENCES project (id),
    CHECK ((accepted_at IS NULL) = (project_id IS NULL))
);
CREATE INDEX quote_owner ON quote (owner_id, created_at DESC);

CREATE TABLE addition (
    id          uuid PRIMARY KEY,
    project_id  uuid        NOT NULL REFERENCES project (id),
    created_at  timestamptz NOT NULL,
    work_id     uuid        NOT NULL UNIQUE REFERENCES work (id)
);
CREATE INDEX addition_project ON addition (project_id, created_at);
