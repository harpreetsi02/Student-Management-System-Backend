-- student_pdf_access cascade fix
ALTER TABLE student_pdf_access
DROP FOREIGN KEY student_pdf_access_ibfk_1;

ALTER TABLE student_pdf_access
ADD CONSTRAINT student_pdf_access_student_fk
FOREIGN KEY (student_id) REFERENCES app_user(id) ON DELETE CASCADE;

-- fees_payment student cascade fix
ALTER TABLE fees_payment
DROP FOREIGN KEY fees_payment_ibfk_2;

ALTER TABLE fees_payment
ADD CONSTRAINT fees_payment_student_fk
FOREIGN KEY (student_id) REFERENCES app_user(id) ON DELETE CASCADE;

-- fees_payment course cascade fix
ALTER TABLE fees_payment
DROP FOREIGN KEY fees_payment_ibfk_3;

ALTER TABLE fees_payment
ADD CONSTRAINT fees_payment_course_fk
FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE;

-- result cascade fix
ALTER TABLE result
DROP FOREIGN KEY IF EXISTS result_ibfk_2;

ALTER TABLE result
ADD CONSTRAINT result_student_fk
FOREIGN KEY (student_id) REFERENCES app_user(id) ON DELETE CASCADE;

ALTER TABLE result
DROP FOREIGN KEY IF EXISTS result_ibfk_3;

ALTER TABLE result
ADD CONSTRAINT result_course_fk
FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE;

-- attendance cascade fix
ALTER TABLE attendance
DROP FOREIGN KEY IF EXISTS attendance_ibfk_2;

ALTER TABLE attendance
ADD CONSTRAINT attendance_student_fk
FOREIGN KEY (student_id) REFERENCES app_user(id) ON DELETE CASCADE;

-- enrollment cascade fix
ALTER TABLE enrollment
DROP FOREIGN KEY IF EXISTS enrollment_ibfk_2;

ALTER TABLE enrollment
ADD CONSTRAINT enrollment_student_fk
FOREIGN KEY (student_id) REFERENCES app_user(id) ON DELETE CASCADE;