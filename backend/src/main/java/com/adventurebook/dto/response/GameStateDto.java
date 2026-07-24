package com.adventurebook.dto.response;

import com.adventurebook.model.Book;
import com.adventurebook.model.GameSession;
import com.adventurebook.model.GameStatus;
import com.adventurebook.model.Section;

public class GameStateDto {

    private String gameId;
    private String playerId;
    private String bookId;
    private String bookTitle;
    private int health;
    private int maxHealth;
    private GameStatus status;
    private SectionView currentSection;
    private int visitedCount;
    private int totalSections;
    private String lastMessage;

    public static GameStateDto build(GameSession session, Book book, Section currentSection, int maxHealth) {
        GameStateDto dto = new GameStateDto();
        dto.gameId = session.getId();
        dto.playerId = session.getPlayerId();
        dto.bookId = book.getId();
        dto.bookTitle = book.getTitle();
        dto.health = Math.max(session.getHealth(), 0);
        dto.maxHealth = maxHealth;
        dto.status = session.getStatus();
        dto.currentSection = currentSection == null ? null : SectionView.from(currentSection);
        dto.visitedCount = session.getVisitedSectionIds().size();
        dto.totalSections = book.getSections().size();
        dto.lastMessage = session.getLastMessage();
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

    public int getMaxHealth() {
        return maxHealth;
    }

    public GameStatus getStatus() {
        return status;
    }

    public SectionView getCurrentSection() {
        return currentSection;
    }

    public int getVisitedCount() {
        return visitedCount;
    }

    public int getTotalSections() {
        return totalSections;
    }

    public String getLastMessage() {
        return lastMessage;
    }
}
