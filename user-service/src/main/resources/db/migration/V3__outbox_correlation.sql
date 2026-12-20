ALTER TABLE registration_outbox ADD COLUMN correlation_id VARCHAR(64);
UPDATE registration_outbox SET correlation_id = event_id::text;
ALTER TABLE registration_outbox ALTER COLUMN correlation_id SET NOT NULL;
