CREATE TABLE activity_log (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36),
    actor_id        CHAR(36)        NOT NULL,
    actor_name      VARCHAR(100)    NOT NULL,
    event_type      VARCHAR(100)    NOT NULL,
    description     VARCHAR(500)    NOT NULL,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP
);