CREATE TABLE notes (
    id         UUID         PRIMARY KEY     DEFAULT gen_random_uuid(),
    title      TEXT         NOT NULL,
    content    TEXT,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);