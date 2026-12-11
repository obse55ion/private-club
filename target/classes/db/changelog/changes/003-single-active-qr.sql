ALTER TABLE qr_code ADD COLUMN token UUID;
UPDATE qr_code SET token = gen_random_uuid();
ALTER TABLE qr_code ALTER COLUMN token SET NOT NULL;
ALTER TABLE qr_code ADD CONSTRAINT uq_qr_token UNIQUE (token);

WITH ranked AS (
    SELECT id, row_number() OVER (
        PARTITION BY guest_id ORDER BY created_at DESC, id DESC
    ) AS position
    FROM qr_code
    WHERE active
)
UPDATE qr_code SET active = FALSE
WHERE id IN (SELECT id FROM ranked WHERE position > 1);

CREATE UNIQUE INDEX uq_active_qr_per_guest ON qr_code (guest_id) WHERE active;
