-- Operational idempotency table for Kafka event delivery.
-- It does not alter the official cities/routes/travels/outbox domain model.
CREATE TABLE processed_kafka_events (
    event_id VARCHAR(255) PRIMARY KEY,
    event_type VARCHAR(255) NOT NULL,
    processed_at TIMESTAMP NOT NULL
);
