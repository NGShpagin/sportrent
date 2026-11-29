-- Align users with the entity: hashed password column and required updated_at.

ALTER TABLE users RENAME COLUMN password TO password_hash;

UPDATE users
SET updated_at = COALESCE(updated_at, created_at, now())
WHERE updated_at IS NULL;

ALTER TABLE users ALTER COLUMN updated_at SET NOT NULL;
