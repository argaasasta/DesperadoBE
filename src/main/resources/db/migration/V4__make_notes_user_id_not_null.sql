-- Note lama belum punya pemilik. Ini data dev, jadi dibuang supaya kolom
-- bisa dijadikan NOT NULL.
-- Di PRODUKSI: jangan DELETE -- backfill dulu (mis. assign ke user default),
-- baru jalankan ALTER ... SET NOT NULL.
DELETE FROM notes WHERE user_id IS NULL;

ALTER TABLE notes
    ALTER COLUMN user_id SET NOT NULL;