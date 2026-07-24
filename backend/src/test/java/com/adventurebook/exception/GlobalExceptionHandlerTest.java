package com.adventurebook.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void bookNotFoundMapsTo404() {
        ResponseEntity<ApiError> response = handler.handleNotFound(new BookNotFoundException("missing-book"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("NOT_FOUND", response.getBody().getError());
        assertTrue(response.getBody().getMessage().contains("missing-book"));
    }

    @Test
    void gameNotFoundMapsTo404() {
        ResponseEntity<ApiError> response = handler.handleNotFound(new GameNotFoundException("missing-game"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("NOT_FOUND", response.getBody().getError());
    }

    @Test
    void invalidBookMapsTo400() {
        ResponseEntity<ApiError> response = handler.handleInvalidBook(
                new InvalidBookException("Some Book", Collections.singletonList("Book has no BEGIN section.")));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("INVALID_BOOK", response.getBody().getError());
    }

    @Test
    void invalidGameActionMapsTo400() {
        ResponseEntity<ApiError> response = handler.handleInvalidGameAction(
                new InvalidGameActionException("This game has already ended."));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("INVALID_ACTION", response.getBody().getError());
        assertEquals("This game has already ended.", response.getBody().getMessage());
    }

    @Test
    void illegalArgumentMapsTo400() {
        ResponseEntity<ApiError> response = handler.handleIllegalArgument(new IllegalArgumentException("bad input"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("BAD_REQUEST", response.getBody().getError());
    }

    @Test
    void genericExceptionMapsTo500AndIncludesMessage() {
        ResponseEntity<ApiError> response = handler.handleGeneric(new RuntimeException("boom"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("INTERNAL_ERROR", response.getBody().getError());
        assertTrue(response.getBody().getMessage().contains("boom"));
    }

    @Test
    void invalidBookExceptionMessageDoesNotLeakValidationReasons() {
        InvalidBookException ex = new InvalidBookException("Some Book",
                Arrays.asList("Book has no BEGIN section.", "Book has no END section."));

        assertEquals("Book 'Some Book' is invalid and cannot be played.", ex.getMessage());
    }
}
