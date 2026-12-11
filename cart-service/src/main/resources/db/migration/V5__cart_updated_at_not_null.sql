-- updated_at is required. A native insert that leaves it empty is rejected even when
-- ON CONFLICT would have skipped the row: PostgreSQL checks NOT NULL first.

UPDATE carts
SET updated_at = created_at
WHERE updated_at IS NULL;

ALTER TABLE carts
    ALTER COLUMN updated_at SET NOT NULL;
