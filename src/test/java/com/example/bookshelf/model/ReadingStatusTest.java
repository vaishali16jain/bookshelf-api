package com.example.bookshelf.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ReadingStatus enum.
 * Task 6.1: Verify enum contract and parsing.
 */
class ReadingStatusTest {

    @Test
    void testEnumValues() {
        assertEquals(3, ReadingStatus.values().length);
        assertEquals(ReadingStatus.UNREAD, ReadingStatus.valueOf("UNREAD"));
        assertEquals(ReadingStatus.READING, ReadingStatus.valueOf("READING"));
        assertEquals(ReadingStatus.READ, ReadingStatus.valueOf("READ"));
    }

    @Test
    void testCaseInsensitiveParsing() {
        // Controller handles case-insensitive parsing with toUpperCase()
        assertEquals(ReadingStatus.READ, ReadingStatus.valueOf("READ".toUpperCase()));
        assertEquals(ReadingStatus.READ, ReadingStatus.valueOf("read".toUpperCase()));
        assertEquals(ReadingStatus.READING, ReadingStatus.valueOf("reading".toUpperCase()));
    }

    @Test
    void testInvalidValueThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            ReadingStatus.valueOf("INVALID");
        });
    }
}
