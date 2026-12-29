-- Köhnə sətirlərə qaytarılan cavab kodu statusdan məlumdur
ALTER TABLE webhook_logs ADD COLUMN response_status INTEGER;
UPDATE webhook_logs SET response_status = CASE WHEN status = 'REJECTED' THEN 401 ELSE 202 END;
ALTER TABLE webhook_logs ALTER COLUMN response_status SET NOT NULL;

ALTER TABLE webhook_logs DROP CONSTRAINT ck_webhook_logs_status;
ALTER TABLE webhook_logs ADD CONSTRAINT ck_webhook_logs_status CHECK (status IN
    ('REJECTED', 'INVALID', 'DUPLICATE', 'RECEIVED', 'PROCESSED', 'IGNORED', 'FAILED'));

ALTER TABLE webhook_logs DROP CONSTRAINT ck_webhook_logs_event;
ALTER TABLE webhook_logs ADD CONSTRAINT ck_webhook_logs_event CHECK (status = 'REJECTED' OR
    (status = 'INVALID' AND payload IS NOT NULL) OR
    (event_id IS NOT NULL AND event_type IS NOT NULL AND order_id IS NOT NULL AND payload IS NOT NULL));

ALTER TABLE webhook_logs DROP CONSTRAINT uk_webhook_logs_provider_event_id;
CREATE UNIQUE INDEX uk_webhook_logs_provider_event_id ON webhook_logs (provider, event_id)
    WHERE status <> 'DUPLICATE';
