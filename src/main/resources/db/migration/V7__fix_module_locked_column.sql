ALTER TABLE module
ADD COLUMN locked BOOLEAN NOT NULL DEFAULT TRUE;

-- Purane column ka data copy karo
UPDATE module SET locked = is_locked;

-- Purana column hata do
ALTER TABLE module DROP COLUMN is_locked;