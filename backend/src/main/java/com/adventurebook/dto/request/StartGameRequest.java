package com.adventurebook.dto.request;

import jakarta.validation.constraints.NotBlank;

public class StartGameRequest {

    @NotBlank(message = "bookId is required")
    private String bookId;

    @NotBlank(message = "playerId is required")
    private String playerId;

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
}
