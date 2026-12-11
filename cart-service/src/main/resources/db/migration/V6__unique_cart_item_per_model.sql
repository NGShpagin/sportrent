-- One row per model in a cart. A repeated add increases quantity instead of inserting another line.
-- A regular table, not TEMP: cart_svc cannot create temporary tables.

CREATE TABLE cart_item_rank AS
SELECT id,
       SUM(quantity) OVER (PARTITION BY cart_id, equipment_id) AS total,
       ROW_NUMBER() OVER (
           PARTITION BY cart_id, equipment_id
           ORDER BY added_at ASC, id ASC
       ) AS rn
FROM cart_items;

UPDATE cart_items item
SET quantity = ranked.total
FROM cart_item_rank ranked
WHERE item.id = ranked.id
  AND ranked.rn = 1
  AND item.quantity <> ranked.total;

DELETE FROM cart_items item
USING cart_item_rank ranked
WHERE item.id = ranked.id
  AND ranked.rn > 1;

DROP TABLE cart_item_rank;

ALTER TABLE cart_items
    ADD CONSTRAINT cart_items_cart_equipment_uk UNIQUE (cart_id, equipment_id);
