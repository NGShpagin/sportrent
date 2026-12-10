-- Sample promocodes. Category and model ids match the catalog seed.
-- Empty conditions apply to every line. A personal code is limited to one user.
-- Fixed ids keep the script safe to re-run (ON CONFLICT DO NOTHING).

INSERT INTO promocodes (
    id, code, start_date, end_date, user_id, percent, is_active, max_total_users,
    conditions, created_at, updated_at
) VALUES
    (
        '70000000-0000-4000-8000-000000000001',
        'WINTER10',
        TIMESTAMPTZ '2026-12-01 00:00:00+03',
        TIMESTAMPTZ '2027-03-31 23:59:59+03',
        NULL,
        10, true, 100,
        NULL,
        TIMESTAMPTZ '2026-12-01 10:00:00+03',
        TIMESTAMPTZ '2026-12-01 10:00:00+03'
    ),
    (
        '70000000-0000-4000-8000-000000000002',
        'SKI20',
        TIMESTAMPTZ '2026-12-01 00:00:00+03',
        TIMESTAMPTZ '2027-03-31 23:59:59+03',
        NULL,
        20, true, 50,
        '{"categoryIds":["10000000-0000-4000-8000-000000000001"]}'::jsonb,
        TIMESTAMPTZ '2026-12-01 10:00:00+03',
        TIMESTAMPTZ '2026-12-01 10:00:00+03'
    ),
    (
        '70000000-0000-4000-8000-000000000003',
        'FISCHER15',
        TIMESTAMPTZ '2026-12-01 00:00:00+03',
        TIMESTAMPTZ '2027-03-31 23:59:59+03',
        NULL,
        15, true, NULL,
        '{"modelIds":["30000000-0000-4000-8000-000000000001"]}'::jsonb,
        TIMESTAMPTZ '2026-12-01 10:00:00+03',
        TIMESTAMPTZ '2026-12-01 10:00:00+03'
    ),
    (
        '70000000-0000-4000-8000-000000000004',
        'GAME12',
        TIMESTAMPTZ '2026-12-01 00:00:00+03',
        TIMESTAMPTZ '2027-06-30 23:59:59+03',
        NULL,
        12, true, 20,
        '{"categoryIds":["10000000-0000-4000-8000-000000000002"],"modelIds":["30000000-0000-4000-8000-000000000005"]}'::jsonb,
        TIMESTAMPTZ '2026-12-01 10:00:00+03',
        TIMESTAMPTZ '2026-12-01 10:00:00+03'
    ),
    (
        '70000000-0000-4000-8000-000000000005',
        'IVAN25',
        TIMESTAMPTZ '2026-12-01 00:00:00+03',
        TIMESTAMPTZ '2027-12-31 23:59:59+03',
        'f48a7be1-4bb3-4d85-a3b7-7f9dc7a468ac',
        25, true, NULL,
        '{"categoryIds":["10000000-0000-4000-8000-000000000003"]}'::jsonb,
        TIMESTAMPTZ '2026-12-01 10:00:00+03',
        TIMESTAMPTZ '2026-12-01 10:00:00+03'
    )
ON CONFLICT (id) DO NOTHING;
