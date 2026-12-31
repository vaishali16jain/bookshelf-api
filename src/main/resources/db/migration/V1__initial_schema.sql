-- US-101 baseline: Initial Book table schema
-- This represents the baseline schema before US-103 enhancements

CREATE TABLE IF NOT EXISTS book (
    id VARCHAR(255) NOT NULL PRIMARY KEY,
    title VARCHAR(255),
    author VARCHAR(255)
);
