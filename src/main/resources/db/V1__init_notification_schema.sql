-- Notification Service Schema
-- Run against: notification_db

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE notifications (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id       UUID,
    type          VARCHAR(30) NOT NULL,
    channel       VARCHAR(10) NOT NULL,
    recipient     VARCHAR(255) NOT NULL,
    subject       VARCHAR(500),
    content       TEXT,
    template_id   VARCHAR(100),
    variables     JSONB,
    status        VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    sent_at       TIMESTAMP,
    error_message TEXT,
    created_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_user ON notifications(user_id);
CREATE INDEX idx_notifications_status ON notifications(status);
CREATE INDEX idx_notifications_type ON notifications(type);
