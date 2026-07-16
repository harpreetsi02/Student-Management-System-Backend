-- =============================================
-- ATTENDANCE
-- =============================================
CREATE TABLE attendance (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36)        NOT NULL,
    student_id      CHAR(36)        NOT NULL,
    batch_id        CHAR(36)        NOT NULL,
    date            DATE            NOT NULL,
    present         BOOLEAN         NOT NULL DEFAULT FALSE,
    marked_by       CHAR(36),
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_attendance (student_id, batch_id, date),
    FOREIGN KEY (coaching_id) REFERENCES coaching(id),
    FOREIGN KEY (student_id)  REFERENCES app_user(id),
    FOREIGN KEY (batch_id)    REFERENCES batch(id),
    FOREIGN KEY (marked_by)   REFERENCES app_user(id)
);

-- =============================================
-- FEES
-- =============================================
CREATE TABLE fees_payment (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36)        NOT NULL,
    student_id      CHAR(36)        NOT NULL,
    course_id       CHAR(36)        NOT NULL,
    amount          DECIMAL(10,2)   NOT NULL,
    payment_type    ENUM('REGISTRATION','MONTHLY','FULL','PARTIAL') NOT NULL,
    payment_date    DATE            NOT NULL,
    remarks         VARCHAR(300),
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id),
    FOREIGN KEY (student_id)  REFERENCES app_user(id),
    FOREIGN KEY (course_id)   REFERENCES course(id)
);

-- =============================================
-- RESULTS
-- =============================================
CREATE TABLE result (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36)        NOT NULL,
    student_id      CHAR(36)        NOT NULL,
    course_id       CHAR(36)        NOT NULL,
    test_name       VARCHAR(200)    NOT NULL,
    total_marks     DECIMAL(10,2)   NOT NULL,
    obtained_marks  DECIMAL(10,2)   NOT NULL,
    test_date       DATE            NOT NULL,
    remarks         VARCHAR(300),
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id),
    FOREIGN KEY (student_id)  REFERENCES app_user(id),
    FOREIGN KEY (course_id)   REFERENCES course(id)
);

-- =============================================
-- NOTICES
-- =============================================
CREATE TABLE notice (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36)        NOT NULL,
    title           VARCHAR(200)    NOT NULL,
    content         TEXT            NOT NULL,
    scope           ENUM('GENERAL','COURSE','BATCH') NOT NULL DEFAULT 'GENERAL',
    scope_id        CHAR(36),       -- course_id ya batch_id (GENERAL pe NULL)
    created_by      CHAR(36)        NOT NULL,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id),
    FOREIGN KEY (created_by)  REFERENCES app_user(id)
);