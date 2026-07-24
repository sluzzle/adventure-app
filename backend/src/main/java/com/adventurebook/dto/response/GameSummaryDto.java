package com.adventurebook.dto.response;

import com.adventurebook.model.GameSession;
import com.adventurebook.model.GameStatus;

import java.time.Instant;

public class GameSummaryDto {

    private String gameId;
    private String playerId;
    private String bookId;
    private String bookTitle;
    private int health;
    private GameStatus status;
    private Instant updatedAt;

    public static GameSummaryDto build(GameSession session, String bookTitle) {
        GameSummaryDto dto = new GameSummaryDto();
        dto.gameId = session.getId();
        dto.playerId = session.getPlayerId();
        dto.bookId = session.getBookId();
        dto.bookTitle = bookTitle;
        dto.health = Math.max(session.getHealth(), 0);
        dto.status = session.getStatus();
        dto.updatedAt = session.getUpdatedAt();
        return dto;
    }

    public String getGameId() {
        return gameId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public int getHealth() {
        return health;
    }

    public GameStatus getStatus() {
        return status;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
