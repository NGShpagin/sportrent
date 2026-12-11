-- One cart per user. Extra rows made GET /v1/cart fail with a non-unique query result.
-- A regular table, not TEMP: cart_svc cannot create temporary tables.

CREATE TABLE cart_rank AS
SELECT c.id,
       c.user_id,
       ROW_NUMBER() OVER (
           PARTITION BY c.user_id
           ORDER BY (SELECT count(*) FROM cart_items i WHERE i.cart_id = c.id) DESC,
                    c.created_at ASC,
                    c.id ASC
       ) AS rn
FROM carts c;

UPDATE cart_items i
SET cart_id = keeper.id
FROM cart_rank loser
JOIN cart_rank keeper
  ON keeper.user_id = loser.user_id
 AND keeper.rn = 1
WHERE i.cart_id = loser.id
  AND loser.rn > 1;

UPDATE carts kept
SET rental_start = donor.rental_start,
    rent_duration_hours = donor.rent_duration_hours,
    pickup_point_id = donor.pickup_point_id,
    updated_at = now()
FROM cart_rank keeper
JOIN LATERAL (
    SELECT c.rental_start, c.rent_duration_hours, c.pickup_point_id
    FROM carts c
    JOIN cart_rank r ON r.id = c.id
    WHERE r.user_id = keeper.user_id
      AND r.rn > 1
      AND (c.rental_start IS NOT NULL
           OR c.rent_duration_hours IS NOT NULL
           OR c.pickup_point_id IS NOT NULL)
    ORDER BY c.updated_at DESC NULLS LAST, c.created_at DESC
    LIMIT 1
) donor ON true
WHERE kept.id = keeper.id
  AND keeper.rn = 1
  AND kept.rental_start IS NULL
  AND kept.rent_duration_hours IS NULL
  AND kept.pickup_point_id IS NULL;

DELETE FROM carts c
USING cart_rank r
WHERE c.id = r.id
  AND r.rn > 1;

DROP TABLE cart_rank;

ALTER TABLE carts ADD CONSTRAINT carts_user_id_uk UNIQUE (user_id);
