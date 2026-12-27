ALTER TABLE events
    ADD COLUMN creator_id BIGINT NOT NULL,
    ADD CONSTRAINT fk_events_creator
        FOREIGN KEY (creator_id) REFERENCES users(id)
        ON DELETE RESTRICT;