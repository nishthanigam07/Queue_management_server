DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'appointment_status') THEN
        CREATE TYPE appointment_status AS ENUM ('waiting', 'completed', 'cancelled');
    END IF;
END$$;

CREATE TABLE IF NOT EXISTS appointments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    token_number INTEGER NOT NULL,
    patient_name TEXT NOT NULL,
    appointment_at TIMESTAMPTZ NOT NULL,
    status appointment_status DEFAULT 'waiting',
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    archived_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS appointments_date_idx ON appointments(appointment_at);
CREATE INDEX IF NOT EXISTS appointments_status_idx ON appointments(status);
CREATE INDEX IF NOT EXISTS appointments_archived_idx ON appointments(archived_at);

CREATE UNIQUE INDEX IF NOT EXISTS unique_token_per_day_idx ON appointments (
    (CAST(appointment_at AT TIME ZONE 'UTC' AS date)), token_number
) WHERE archived_at IS NULL AND status != 'cancelled';
