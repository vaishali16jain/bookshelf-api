-- US-103: Add status, createdAt, and categories support to Book entity
-- Migration to support reading status tracking, timestamps, and categories

-- Add status column with default
ALTER TABLE book ADD COLUMN status VARCHAR(10) DEFAULT 'UNREAD';

-- Add createdAt timestamp column
ALTER TABLE book ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- Update any NULL values (defensive, shouldn't be any with DEFAULT)
UPDATE book SET status = 'UNREAD' WHERE status IS NULL;
UPDATE book SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;

-- Create book_categories join table for many-to-many relationship
CREATE TABLE IF NOT EXISTS book_categories (
    book_id VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    CONSTRAINT fk_book_categories_book FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE
);

-- Add simple index on category column for filtering performance
-- Note: H2 doesn't support function-based indexes like LOWER(category)
-- Case-insensitive matching will still work via JPQL/Criteria LOWER() function
CREATE INDEX IF NOT EXISTS idx_book_categories_category ON book_categories(category);
