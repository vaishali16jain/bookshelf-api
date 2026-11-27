package com.example.bookshelf.model;

/**
 * Reading status for a book.
 * Represents the user's progress through a book.
 */
public enum ReadingStatus {
    /**
     * Book has not been started.
     */
    UNREAD,

    /**
     * Book is currently being read.
     */
    READING,

    /**
     * Book has been completed.
     */
    READ
}
