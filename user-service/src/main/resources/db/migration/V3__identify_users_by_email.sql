-- Identify users by email and add balance history and employees.
-- Widen email before backfill: "<uuid>@migrated.local" is 51 characters
-- and does not fit in the original varchar(50).

ALTER TABLE users
    ALTER COLUMN password_hash TYPE varchar(60),
    ALTER COLUMN email TYPE varchar(255),
    ALTER COLUMN first_name TYPE varchar(100),
    ALTER COLUMN last_name TYPE varchar(100),
    ALTER COLUMN middle_name TYPE varchar(100);

UPDATE users
SET email = id::text || '@migrated.local'
WHERE email IS NULL OR btrim(email) = '';

ALTER TABLE users
    ALTER COLUMN email SET NOT NULL;

-- The unique constraint on username is uk_users_username when V1 created the table,
-- and a Hibernate-generated name when the schema was baselined from an existing
-- database. Drop whichever single-column unique constraint is on username.
DO $drop_username_unique$
DECLARE
    constraint_name text;
BEGIN
    SELECT c.conname
      INTO constraint_name
      FROM pg_constraint c
      JOIN pg_class t ON t.oid = c.conrelid
      JOIN pg_namespace n ON n.oid = t.relnamespace
      JOIN pg_attribute a ON a.attrelid = t.oid AND a.attnum = ANY (c.conkey)
     WHERE n.nspname = current_schema()
       AND t.relname = 'users'
       AND c.contype = 'u'
       AND a.attname = 'username'
       AND cardinality(c.conkey) = 1;

    IF constraint_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE users DROP CONSTRAINT %I', constraint_name);
    END IF;
END
$drop_username_unique$;

ALTER TABLE users DROP COLUMN username;

ALTER TABLE users
    ADD COLUMN phone_number varchar(15),
    ADD COLUMN current_balance_points integer NOT NULL DEFAULT 0,
    ADD COLUMN sex varchar(10);

UPDATE users SET sex = 'male' WHERE sex IS NULL;

ALTER TABLE users ALTER COLUMN sex SET NOT NULL;

COMMENT ON COLUMN users.email IS 'Идентификатор пользователя';
COMMENT ON COLUMN users.phone_number IS 'Телефон';
COMMENT ON COLUMN users.current_balance_points IS 'Текущий баланс баллов';
COMMENT ON COLUMN users.sex IS 'Пол: male или female';

CREATE TABLE balance_history (
    operation_id           uuid        NOT NULL,
    user_id                uuid        NOT NULL,
    order_id               uuid,
    change_balance_points  integer     NOT NULL,
    type                   varchar(10) NOT NULL,
    balance_after          integer     NOT NULL,
    created_at             timestamptz NOT NULL,
    CONSTRAINT balance_history_pkey PRIMARY KEY (operation_id),
    CONSTRAINT fk_balance_history_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

COMMENT ON COLUMN balance_history.user_id IS 'Ссылка на пользователя';
COMMENT ON COLUMN balance_history.order_id IS 'ID заказа, в рамках которого произошла транзакция';
COMMENT ON COLUMN balance_history.change_balance_points IS 'Сумма транзакции';
COMMENT ON COLUMN balance_history.type IS 'Тип транзакции';
COMMENT ON COLUMN balance_history.balance_after IS 'Сумма баллов после транзакции';
COMMENT ON COLUMN balance_history.created_at IS 'Время совершения транзакции';

CREATE TABLE employees (
    user_id    uuid         NOT NULL,
    work_email varchar(255),
    position   varchar(20) NOT NULL,
    date_in    date,
    date_out   date,
    CONSTRAINT employees_pkey PRIMARY KEY (user_id),
    CONSTRAINT fk_employees_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

COMMENT ON COLUMN employees.user_id IS 'Ссылка на пользователя';
COMMENT ON COLUMN employees.work_email IS 'Рабочая почта';
COMMENT ON COLUMN employees.position IS 'Должность сотрудника';
COMMENT ON COLUMN employees.date_in IS 'Дата трудоустройства';
COMMENT ON COLUMN employees.date_out IS 'Дата увольнения';
