CREATE TABLE client (
    id                 uuid PRIMARY KEY,
    owner_id           varchar(64)  NOT NULL,
    created_at         timestamptz  NOT NULL,
    name               varchar(200) NOT NULL,
    phone              varchar(50),
    email              varchar(200),
    address            varchar(500),
    document_language  varchar(2)   NOT NULL
);
CREATE INDEX client_owner ON client (owner_id, name);
