CREATE TABLE users
(
    id         UUID         PRIMARY KEY     DEFAULT gen_random_uuid(),
    email      TEXT         NOT NULL UNIQUE,
    name       TEXT         NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

ALTER TABLE notes
    ADD COLUMN user_id UUID REFERENCES users (id);