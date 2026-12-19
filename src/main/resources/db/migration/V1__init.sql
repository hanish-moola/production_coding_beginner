-- Flyway runs every V<n>__*.sql file once, in order, and records it in flyway_schema_history.
-- Never edit a migration that has already run: add V2__... instead.

CREATE TABLE stored_files (
    id          BIGSERIAL PRIMARY KEY,
    name        TEXT        NOT NULL UNIQUE,
    content     BYTEA       NOT NULL,
    size_bytes  BIGINT      NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE transfers (
    id           BIGSERIAL PRIMARY KEY,
    source       TEXT        NOT NULL,
    destination  TEXT        NOT NULL,
    status       TEXT        NOT NULL,
    size_bytes   BIGINT,
    sha256       TEXT,
    error        TEXT,
    created_at   TIMESTAMPTZ NOT NULL,
    updated_at   TIMESTAMPTZ NOT NULL
);
