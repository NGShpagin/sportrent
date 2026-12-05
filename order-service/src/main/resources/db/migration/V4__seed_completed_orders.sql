-- Five completed (RETURNED) orders for one regular user.
-- Catalog model and pickup point ids match catalog V2 seed.
-- user_id is an existing regular user.

INSERT INTO orders (
    id, order_number, user_id, customer_name, customer_phone, pickup_point_id,
    planned_rent_start_date, planned_rental_duration_hours,
    actual_issued_at, actual_end_at,
    order_status, fixed_total_price, discount_amount, used_points, amount_to_pay,
    added_price, accrued_points, created_at, updated_at
) VALUES
    (
        '60000000-0000-4000-8000-000000000001', 'P-10001',
        'f48a7be1-4bb3-4d85-a3b7-7f9dc7a468ac', 'Иван Петров', '+79001110001',
        '20000000-0000-4000-8000-000000000001',
        DATE '2026-11-02', 4,
        TIMESTAMPTZ '2026-11-02 10:00:00+03', TIMESTAMPTZ '2026-11-02 14:00:00+03',
        'RETURNED', 1400.00, 0.00, 0, 1400.00,
        0.00, 140, TIMESTAMPTZ '2026-11-01 18:00:00+03', TIMESTAMPTZ '2026-11-02 14:05:00+03'
    ),
    (
        '60000000-0000-4000-8000-000000000002', 'P-10002',
        'f48a7be1-4bb3-4d85-a3b7-7f9dc7a468ac', 'Иван Петров', '+79001110001',
        '20000000-0000-4000-8000-000000000003',
        DATE '2026-11-08', 3,
        TIMESTAMPTZ '2026-11-08 12:00:00+03', TIMESTAMPTZ '2026-11-08 15:00:00+03',
        'RETURNED', 1200.00, 0.00, 0, 1200.00,
        0.00, 120, TIMESTAMPTZ '2026-11-07 09:30:00+03', TIMESTAMPTZ '2026-11-08 15:10:00+03'
    ),
    (
        '60000000-0000-4000-8000-000000000003', 'P-10003',
        'f48a7be1-4bb3-4d85-a3b7-7f9dc7a468ac', 'Иван Петров', '+79001110001',
        '20000000-0000-4000-8000-000000000002',
        DATE '2026-11-15', 2,
        TIMESTAMPTZ '2026-11-15 11:00:00+03', TIMESTAMPTZ '2026-11-15 13:00:00+03',
        'RETURNED', 500.00, 0.00, 0, 500.00,
        0.00, 50, TIMESTAMPTZ '2026-11-14 20:00:00+03', TIMESTAMPTZ '2026-11-15 13:05:00+03'
    ),
    (
        '60000000-0000-4000-8000-000000000004', 'P-10004',
        'f48a7be1-4bb3-4d85-a3b7-7f9dc7a468ac', 'Иван Петров', '+79001110001',
        '20000000-0000-4000-8000-000000000001',
        DATE '2026-11-22', 5,
        TIMESTAMPTZ '2026-11-22 09:00:00+03', TIMESTAMPTZ '2026-11-22 14:00:00+03',
        'RETURNED', 1000.00, 100.00, 0, 900.00,
        0.00, 90, TIMESTAMPTZ '2026-11-21 16:00:00+03', TIMESTAMPTZ '2026-11-22 14:10:00+03'
    ),
    (
        '60000000-0000-4000-8000-000000000005', 'P-10005',
        'f48a7be1-4bb3-4d85-a3b7-7f9dc7a468ac', 'Иван Петров', '+79001110001',
        '20000000-0000-4000-8000-000000000003',
        DATE '2026-11-29', 2,
        TIMESTAMPTZ '2026-11-29 15:00:00+03', TIMESTAMPTZ '2026-11-29 17:00:00+03',
        'RETURNED', 460.00, 0.00, 0, 460.00,
        0.00, 46, TIMESTAMPTZ '2026-11-28 12:00:00+03', TIMESTAMPTZ '2026-11-29 17:05:00+03'
    )
ON CONFLICT (id) DO NOTHING;

INSERT INTO order_items (
    order_id, catalog_model_id, planned_quantity, issued_quantity, returned_quantity, item_include
) VALUES
    (
        '60000000-0000-4000-8000-000000000001',
        '30000000-0000-4000-8000-000000000001',
        1, 1, 1,
        '{"item_name":"Fischer RC4 Race","price_per_hour":350.00}'::jsonb
    ),
    (
        '60000000-0000-4000-8000-000000000002',
        '30000000-0000-4000-8000-000000000002',
        1, 1, 1,
        '{"item_name":"Atomic Bent 90","price_per_hour":400.00}'::jsonb
    ),
    (
        '60000000-0000-4000-8000-000000000003',
        '30000000-0000-4000-8000-000000000003',
        1, 1, 1,
        '{"item_name":"Bauer Supreme M5","price_per_hour":250.00}'::jsonb
    ),
    (
        '60000000-0000-4000-8000-000000000004',
        '30000000-0000-4000-8000-000000000004',
        1, 1, 1,
        '{"item_name":"Stels Navigator 500","price_per_hour":200.00}'::jsonb
    ),
    (
        '60000000-0000-4000-8000-000000000005',
        '30000000-0000-4000-8000-000000000005',
        2, 2, 2,
        '{"item_name":"Mikasa V200W","price_per_hour":80.00}'::jsonb
    ),
    (
        '60000000-0000-4000-8000-000000000005',
        '30000000-0000-4000-8000-000000000006',
        1, 1, 1,
        '{"item_name":"Select Futsal Super","price_per_hour":70.00}'::jsonb
    )
ON CONFLICT (order_id, catalog_model_id) DO NOTHING;
