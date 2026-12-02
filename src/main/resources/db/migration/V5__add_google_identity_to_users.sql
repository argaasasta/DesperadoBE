-- User yang dibuat lewat Google tidak punya password (mereka login lewat Google).
ALTER TABLE users
    ALTER COLUMN password_hash DROP NOT NULL;

-- Identitas Google. `sub` = id unik akun Google: stabil, tidak berubah walau email diganti.
-- (Email bisa berubah; `sub` tidak. Makanya kita simpan ini, bukan cuma email.)
ALTER TABLE users
    ADD COLUMN google_sub TEXT UNIQUE;