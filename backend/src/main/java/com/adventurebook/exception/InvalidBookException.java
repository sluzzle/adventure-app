package com.adventurebook.exception;

import java.util.List;

public class InvalidBookException extends RuntimeException {

    private final List<String> errors;

    public InvalidBookException(String bookTitleOrId, List<String> errors) {
        super("Book '" + bookTitleOrId + "' is invalid and cannot be played.");
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
