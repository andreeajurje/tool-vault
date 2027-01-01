-- The content comes from catalogue.yaml, which the service loads each time it starts.

CREATE TABLE tool_type (
    id        uuid PRIMARY KEY,
    owner_id  varchar(64)  NOT NULL,
    code      varchar(50)  NOT NULL,
    name_ro   varchar(200) NOT NULL,
    name_en   varchar(200) NOT NULL,
    UNIQUE (owner_id, code)
);

CREATE TABLE material (
    id        uuid PRIMARY KEY,
    owner_id  varchar(64)  NOT NULL,
    code      varchar(50)  NOT NULL,
    name_ro   varchar(200) NOT NULL,
    name_en   varchar(200) NOT NULL,
    unit      varchar(20)  NOT NULL,
    UNIQUE (owner_id, code)
);

CREATE TABLE operation (
    id        uuid PRIMARY KEY,
    owner_id  varchar(64)    NOT NULL,
    code      varchar(50)    NOT NULL,
    name_ro   varchar(200)   NOT NULL,
    name_en   varchar(200)   NOT NULL,
    unit      varchar(20)    NOT NULL,
    price     numeric(10, 2) NOT NULL CHECK (price >= 0),
    UNIQUE (owner_id, code)
);

CREATE TABLE operation_tool_type (
    operation_id  uuid    NOT NULL REFERENCES operation (id) ON DELETE CASCADE,
    position      integer NOT NULL,
    tool_type_id  uuid    NOT NULL REFERENCES tool_type (id),
    PRIMARY KEY (operation_id, position)
);

CREATE TABLE operation_material (
    operation_id  uuid           NOT NULL REFERENCES operation (id) ON DELETE CASCADE,
    position      integer        NOT NULL,
    material_id   uuid           NOT NULL REFERENCES material (id),
    quantity      numeric(12, 3) NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (operation_id, position)
);

CREATE TABLE job_type (
    id        uuid PRIMARY KEY,
    owner_id  varchar(64)  NOT NULL,
    position  integer      NOT NULL,
    code      varchar(50)  NOT NULL,
    name_ro   varchar(200) NOT NULL,
    name_en   varchar(200) NOT NULL,
    UNIQUE (owner_id, code)
);

CREATE TABLE question (
    id                 uuid PRIMARY KEY,
    job_type_id        uuid         NOT NULL REFERENCES job_type (id) ON DELETE CASCADE,
    position           integer      NOT NULL,
    code               varchar(50)  NOT NULL,
    name_ro            varchar(200) NOT NULL,
    name_en            varchar(200) NOT NULL,
    type               varchar(20)  NOT NULL,
    required           boolean      NOT NULL,
    unit               varchar(20),
    min_value          numeric(12, 3),
    max_value          numeric(12, 3),
    decimals           integer,
    -- Asked only after one of these choices of an earlier question
    show_when_question varchar(50),
    show_when_choices  varchar(50)[],
    UNIQUE (job_type_id, code)
);

CREATE TABLE question_choice (
    question_id  uuid         NOT NULL REFERENCES question (id) ON DELETE CASCADE,
    position     integer      NOT NULL,
    code         varchar(50)  NOT NULL,
    name_ro      varchar(200) NOT NULL,
    name_en      varchar(200) NOT NULL,
    PRIMARY KEY (question_id, position)
);

-- An operation that an answer adds. The quantity is multiplied by the numbers the user entered for the
-- questions in times.
CREATE TABLE question_rule (
    question_id   uuid           NOT NULL REFERENCES question (id) ON DELETE CASCADE,
    position      integer        NOT NULL,
    choice        varchar(50),
    operation_id  uuid           NOT NULL REFERENCES operation (id),
    quantity      numeric(14, 6) NOT NULL CHECK (quantity > 0),
    times         varchar(50)[]  NOT NULL,
    PRIMARY KEY (question_id, position)
);
