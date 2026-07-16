-- Attendance records mein batch_id ka constraint hatao ON DELETE CASCADE
ALTER TABLE attendance
DROP FOREIGN KEY attendance_ibfk_3;

ALTER TABLE attendance
ADD CONSTRAINT attendance_batch_fk
FOREIGN KEY (batch_id) REFERENCES batch(id) ON DELETE CASCADE;

-- Enrollment mein bhi
ALTER TABLE enrollment
DROP FOREIGN KEY enrollment_ibfk_4;

ALTER TABLE enrollment
ADD CONSTRAINT enrollment_batch_fk
FOREIGN KEY (batch_id) REFERENCES batch(id) ON DELETE CASCADE;