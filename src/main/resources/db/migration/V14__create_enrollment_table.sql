CREATE TABLE enrollment (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36)        NOT NULL,
    student_id      CHAR(36)        NOT NULL,
    course_id       CHAR(36)        NOT NULL,
    batch_id        CHAR(36)        NOT NULL,
    enrolled_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_enrollment (student_id, course_id),
    FOREIGN KEY (coaching_id) REFERENCES coaching(id),
    FOREIGN KEY (student_id)  REFERENCES app_user(id),
    FOREIGN KEY (course_id)   REFERENCES course(id),
    FOREIGN KEY (batch_id)    REFERENCES batch(id)
);