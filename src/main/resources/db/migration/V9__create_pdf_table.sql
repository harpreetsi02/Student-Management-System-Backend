CREATE TABLE pdf (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    module_id       CHAR(36)        NOT NULL,
    coaching_id     CHAR(36)        NOT NULL,
    title           VARCHAR(200)    NOT NULL,
    s3_key          VARCHAR(500)    NOT NULL,
    file_size       BIGINT          DEFAULT 0,
    is_locked       BOOLEAN         NOT NULL DEFAULT FALSE,
    upload_order    INT             NOT NULL DEFAULT 0,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (module_id)   REFERENCES module(id) ON DELETE CASCADE,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id)
);