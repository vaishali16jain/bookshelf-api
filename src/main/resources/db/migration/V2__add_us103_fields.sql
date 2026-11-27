-- US-103: Add status, createdAt, and categories support to Book entity
-- Migration to support reading status tracking, timestamps, and categories

-- Add status column with default value
ALTER TABLE book ADD COLUMN IF NOT EXISTS status VARCHAR(10) NOT NULL DEFAULT 'UNREAD';

-- Add createdAt timestamp column with default value
ALTER TABLE book ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

-- Create book_categories join table for many-to-many relationship
CREATE TABLE IF NOT EXISTS book_categories (
    book_id VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    CONSTRAINT fk_book_categories_book FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE
);

-- Add index on category for case-insensitive filtering performance
CREATE INDEX IF NOT EXISTS idx_book_categories_lower_category ON book_categories(LOWER(category));

-- Backfill existing records with defaults (in case schema existed before migration)
-- Set status to UNREAD for any existing books that might have NULL (defensive)
UPDATE book SET status = 'UNREAD' WHERE status IS NULL;

-- Set createdAt to current timestamp for existing books that might have NULL (defensive)
UPDATE book SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
