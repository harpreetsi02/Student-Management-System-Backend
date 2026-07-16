CREATE TABLE student_pdf_access (
    id          CHAR(36)  NOT NULL PRIMARY KEY,
    student_id  CHAR(36)  NOT NULL,
    pdf_id      CHAR(36)  NOT NULL,
    coaching_id CHAR(36)  NOT NULL,
    granted_at  DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_pdf (student_id, pdf_id),
    FOREIGN KEY (student_id)  REFERENCES app_user(id),
    FOREIGN KEY (pdf_id)      REFERENCES pdf(id) ON DELETE CASCADE,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id)
);