CREATE TABLE registration_outbox (
    event_id UUID PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id),
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    published_at TIMESTAMPTZ
);

CREATE INDEX pending_registrations ON registration_outbox(created_at)
    WHERE published_at IS NULL;

-- Inclui quem já fez o cadastro durante a Parte 1.
INSERT INTO registration_outbox(event_id, user_id, name, created_at)
SELECT gen_random_uuid(), id, name, created_at FROM users;
