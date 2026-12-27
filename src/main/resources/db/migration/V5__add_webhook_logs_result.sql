ALTER TABLE webhook_logs
    ADD COLUMN reason       VARCHAR(255),
    ADD COLUMN processed_at TIMESTAMPTZ;
