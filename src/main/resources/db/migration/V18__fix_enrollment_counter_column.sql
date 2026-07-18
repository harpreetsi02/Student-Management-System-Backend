ALTER TABLE enrollment_counter
CHANGE COLUMN `last_value` sequence_value BIGINT NOT NULL DEFAULT 0;