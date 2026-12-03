-- JSON conditions for a promocode. Hibernate maps SqlTypes.JSON to jsonb.

ALTER TABLE promocodes
    ADD COLUMN conditions jsonb;

COMMENT ON COLUMN promocodes.conditions IS 'Условия промокода';
