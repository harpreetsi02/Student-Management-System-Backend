-- Naya column add karo
ALTER TABLE pdf
ADD COLUMN locked BOOLEAN NOT NULL DEFAULT TRUE;

-- Purane data ko copy karo
UPDATE pdf SET locked = is_locked;

-- Purana column hata do
ALTER TABLE pdf DROP COLUMN is_locked;