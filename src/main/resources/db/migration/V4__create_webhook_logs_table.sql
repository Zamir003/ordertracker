CREATE TABLE webhook_logs (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    provider    VARCHAR(20) NOT NULL,
    event_id    VARCHAR(100),
    event_type  VARCHAR(50),
    order_id    BIGINT,
    payload     TEXT,
    status      VARCHAR(20) NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_webhook_logs_provider_event_id UNIQUE (provider, event_id),
    CONSTRAINT ck_webhook_logs_provider CHECK (provider IN ('PAYMENT', 'SHIPMENT')),
    CONSTRAINT ck_webhook_logs_status CHECK (status IN
        ('REJECTED', 'RECEIVED', 'PROCESSED', 'IGNORED', 'FAILED')),
    CONSTRAINT ck_webhook_logs_event CHECK (status = 'REJECTED' OR
        (event_id IS NOT NULL AND event_type IS NOT NULL AND order_id IS NOT NULL AND payload IS NOT NULL))
);
