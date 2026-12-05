-- The entity requires orders.order_number. Existing rows get a stable number from the id.

ALTER TABLE orders
    ADD COLUMN order_number varchar(255);

UPDATE orders
SET order_number = 'P-' || substr(replace(id::text, '-', ''), 1, 8)
WHERE order_number IS NULL;

ALTER TABLE orders
    ALTER COLUMN order_number SET NOT NULL;

COMMENT ON COLUMN orders.order_number IS 'Номер заказа';
