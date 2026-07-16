ALTER TABLE batch
ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

-- purana is_active ka data copy karo
UPDATE batch SET active = is_active;

-- purana column hatao
ALTER TABLE batch DROP COLUMN is_active;