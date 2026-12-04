CREATE TABLE IF NOT EXISTS notifications (
    id UUID PRIMARY KEY,
    event_key VARCHAR(255) NOT NULL UNIQUE,
    type VARCHAR(50) NOT NULL,
    routing_key VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    read BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS idx_notifications_type ON notifications(type);
CREATE INDEX IF NOT EXISTS idx_notifications_created_at ON notifications(created_at DESC);

CREATE TABLE IF NOT EXISTS statistics (
    id BIGINT PRIMARY KEY,
    competitions_created BIGINT NOT NULL DEFAULT 0,
    registrations_created BIGINT NOT NULL DEFAULT 0,
    registrations_rejected BIGINT NOT NULL DEFAULT 0,
    matches_finished BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

INSERT INTO statistics (id, competitions_created, registrations_created, registrations_rejected, matches_finished, updated_at)
VALUES (1, 0, 0, 0, 0, NOW())
ON CONFLICT (id) DO NOTHING;
