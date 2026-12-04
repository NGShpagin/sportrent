-- The entity identifies a promocode by code. V1 created the column as name.

ALTER TABLE promocodes RENAME COLUMN name TO code;

ALTER TABLE promocodes
    ADD CONSTRAINT uk_promocodes_code UNIQUE (code);

COMMENT ON COLUMN promocodes.code IS 'Код промокода';
