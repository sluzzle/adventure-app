package com.adventurebook.exception;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(String bookId) {
        super("No book found with id '" + bookId + "'.");
    }
}
