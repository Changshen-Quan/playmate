CREATE TABLE user_event
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT       NOT NULL,
    event_id      BIGINT       NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    registered_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    CONSTRAINT chk_user_event_status
        CHECK (status IN ('CONFIRMED', 'WAITLISTED', 'CANCELLED')),

    CONSTRAINT fk_user_event_user
        FOREIGN KEY (user_id) REFERENCES users (id)
            ON DELETE RESTRICT,

    CONSTRAINT fk_user_event_event
        FOREIGN KEY (event_id) REFERENCES events (id)
            ON DELETE CASCADE
);

CREATE UNIQUE INDEX idx_user_event_unique
    ON user_event (user_id, event_id);

CREATE INDEX idx_event_status_registered_at
    ON user_event (event_id, status, registered_at, user_id);