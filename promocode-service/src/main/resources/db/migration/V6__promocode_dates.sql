-- Promocode validity is a calendar date. Seed timestamps are +03, so the calendar
-- day is taken in that offset and a UTC cast does not shift 2026-12-01 back a day.

ALTER TABLE promocodes DROP CONSTRAINT IF EXISTS promocodes_period_chk;

ALTER TABLE promocodes
    ALTER COLUMN start_date TYPE date USING (timezone('Europe/Moscow', start_date))::date,
    ALTER COLUMN end_date TYPE date USING (timezone('Europe/Moscow', end_date))::date;

ALTER TABLE promocodes
    ADD CONSTRAINT promocodes_period_chk CHECK (start_date <= end_date);
