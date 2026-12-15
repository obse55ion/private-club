WITH new_guests AS (
    INSERT INTO guest (name)
    VALUES
    ('Иванов Иван Иванович'),
    ('Петров Пётр Петрович'),
    ('Сидорова Анна Сергеевна')
    RETURNING id, name
)
INSERT INTO qr_code (id, token, active, created_at, guest_id)
SELECT
    seed.qr_id,
    gen_random_uuid(),
    TRUE,
    CURRENT_TIMESTAMP,
    guest.id
FROM (
    VALUES
    (
        'Иванов Иван Иванович',
        '11111111-1111-4111-8111-111111111111'::UUID
    ),
    (
        'Петров Пётр Петрович',
        '22222222-2222-4222-8222-222222222222'::UUID
    ),
    (
        'Сидорова Анна Сергеевна',
        '33333333-3333-4333-8333-333333333333'::UUID
    )
) AS seed(guest_name, qr_id)
JOIN new_guests AS guest
ON guest.name = seed.guest_name;
