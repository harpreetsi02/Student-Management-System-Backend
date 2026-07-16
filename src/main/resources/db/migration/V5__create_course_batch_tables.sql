CREATE TABLE course (
    id                  CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id         CHAR(36)        NOT NULL,
    name                VARCHAR(150)    NOT NULL,
    description         TEXT,
    thumbnail_url       VARCHAR(500),
    category            VARCHAR(100),
    duration            VARCHAR(100),
    total_fees          DECIMAL(10,2)   DEFAULT 0,
    registration_fees   DECIMAL(10,2)   DEFAULT 0,
    monthly_fees        DECIMAL(10,2)   DEFAULT 0,
    discount            DECIMAL(10,2)   DEFAULT 0,
    start_date          DATE,
    end_date            DATE,
    max_students        INT             DEFAULT 0,
    status              ENUM('ACTIVE','INACTIVE','COMPLETED') NOT NULL DEFAULT 'ACTIVE',
    certificate_available BOOLEAN       DEFAULT FALSE,
    course_language     VARCHAR(50)     DEFAULT 'Hindi',
    prerequisites       TEXT,
    short_code          VARCHAR(10),
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id)
);

CREATE TABLE batch (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36)        NOT NULL,
    course_id       CHAR(36)        NOT NULL,
    teacher_id      CHAR(36),
    name            VARCHAR(100)    NOT NULL,
    start_time      TIME,
    end_time        TIME,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id),
    FOREIGN KEY (course_id)   REFERENCES course(id),
    FOREIGN KEY (teacher_id)  REFERENCES app_user(id)
);

CREATE TABLE module (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    course_id       CHAR(36)        NOT NULL,
    name            VARCHAR(150)    NOT NULL,
    description     TEXT,
    order_index     INT             NOT NULL DEFAULT 0,
    unlock_type     ENUM('MANUAL','DATE','ATTENDANCE','FEES') NOT NULL DEFAULT 'MANUAL',
    unlock_date     DATE,
    is_locked       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
);