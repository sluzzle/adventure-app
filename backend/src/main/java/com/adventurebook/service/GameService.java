package com.adventurebook.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.adventurebook.dto.response.GameStateDto;
import com.adventurebook.dto.response.GameSummaryDto;
import com.adventurebook.exception.BookNotFoundException;
import com.adventurebook.exception.GameNotFoundException;
import com.adventurebook.exception.InvalidBookException;
import com.adventurebook.exception.InvalidGameActionException;
import com.adventurebook.model.Book;
import com.adventurebook.model.Consequence;
import com.adventurebook.model.GameSession;
import com.adventurebook.model.GameStatus;
import com.adventurebook.model.Option;
import com.adventurebook.model.Section;
import com.adventurebook.model.SectionType;
import com.adventurebook.repository.BookRepository;
import com.adventurebook.repository.GameSessionRepository;

@Service
public class GameService {

    private static final Logger log = LoggerFactory.getLogger(GameService.class);

    public static final int STARTING_HEALTH = 10;

    private final BookRepository bookRepository;
    private final GameSessionRepository gameSessionRepository;

    public GameService(BookRepository bookRepository, GameSessionRepository gameSessionRepository) {
        this.bookRepository = bookRepository;
        this.gameSessionRepository = gameSessionRepository;
    }

    public GameStateDto startGame(String bookId, String playerId) {
        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new BookNotFoundException(bookId);
        }
        if (!book.isValid()) {
            throw new InvalidBookException(book.getTitle(), book.getValidationErrors());
        }
        Section begin = book.findBeginSection();
        if (begin == null) {
            throw new InvalidBookException(book.getTitle(), book.getValidationErrors());
        }

        GameSession session = new GameSession();
        session.setId(UUID.randomUUID().toString());
        session.setPlayerId(playerId);
        session.setBookId(bookId);
        session.setCurrentSectionId(begin.getId());
        session.setHealth(STARTING_HEALTH);
        session.setStatus(GameStatus.IN_PROGRESS);
        session.getVisitedSectionIds().add(begin.getId());
        Instant now = Instant.now();
        session.setCreatedAt(now);
        session.setUpdatedAt(now);
        gameSessionRepository.save(session);
        log.info("Started a game {}", session.getId());

        return GameStateDto.build(session, book, begin, STARTING_HEALTH);
    }

    public GameStateDto getGame(String gameId) {
        GameSession session = getSessionOrThrow(gameId);
        Book book = bookRepository.findById(session.getBookId());
        Section current = book == null ? null : book.findSection(session.getCurrentSectionId());
        return GameStateDto.build(session, book, current, STARTING_HEALTH);
    }

    public List<GameSummaryDto> listGamesForPlayer(String playerId) {
        return gameSessionRepository.findByPlayerIdOrderByUpdatedAtDesc(playerId).stream()
                .map(session -> {
                    Book book = bookRepository.findById(session.getBookId());
                    String title = book == null ? session.getBookId() : book.getTitle();
                    return GameSummaryDto.build(session, title);
                })
                .collect(Collectors.toList());
    }

    public GameStateDto choose(String gameId, int optionIndex) {
        GameSession session = getSessionOrThrow(gameId);
        if (session.getStatus() != GameStatus.IN_PROGRESS) {
            throw new InvalidGameActionException("This game has already ended (status=" + session.getStatus() + ").");
        }

        Book book = bookRepository.findById(session.getBookId());
        if (book == null) {
            throw new BookNotFoundException(session.getBookId());
        }

        Section current = book.findSection(session.getCurrentSectionId());
        if (current == null) {
            throw new InvalidGameActionException("Current section no longer exists in the book.");
        }

        List<Option> options = current.getOptions();
        if (optionIndex < 0 || optionIndex >= options.size()) {
            throw new InvalidGameActionException(
                    "optionIndex " + optionIndex + " is out of range (section has " + options.size() + " option(s)).");
        }

        Option chosen = options.get(optionIndex);
        Consequence consequence = chosen.getConsequence();
        String message = consequence == null ? null : consequence.getText();

        int newHealth = session.getHealth();
        if (consequence != null) {
            newHealth = Math.min(STARTING_HEALTH, newHealth + consequence.healthDelta());
        }
        session.setHealth(newHealth);
        session.setLastMessage(message);

        if (newHealth <= 0) {
            session.setHealth(0);
            session.setStatus(GameStatus.DEAD);
            session.setUpdatedAt(Instant.now());
            gameSessionRepository.save(session);
            log.info("Game {}: player died at section '{}' choosing option {}", gameId, current.getId(), optionIndex);
            return GameStateDto.build(session, book, current, STARTING_HEALTH);
        }

        Section next = book.findSection(chosen.getGotoId());
        if (next == null) {
            throw new InvalidGameActionException("Destination section '" + chosen.getGotoId() + "' does not exist.");
        }

        session.setCurrentSectionId(next.getId());
        session.getVisitedSectionIds().add(next.getId());
        session.setStatus(next.getType() == SectionType.END ? GameStatus.WON : GameStatus.IN_PROGRESS);
        session.setUpdatedAt(Instant.now());
        gameSessionRepository.save(session);
        if (session.getStatus() == GameStatus.WON) {
            log.info("Game {}: player won, reached ending section '{}'", gameId, next.getId());
        } else {
            log.debug("Game {}: player moved from '{}' to '{}'", gameId, current.getId(), next.getId());
        }

        return GameStateDto.build(session, book, next, STARTING_HEALTH);
    }

    public GameStateDto pause(String gameId) {
        return setStatus(gameId, GameStatus.STOPPED);
    }

    public GameStateDto stop(String gameId) {
        return setStatus(gameId, GameStatus.STOPPED);
    }

    private GameStateDto setStatus(String gameId, GameStatus status) {
        GameSession session = getSessionOrThrow(gameId);
        if (session.getStatus() == GameStatus.IN_PROGRESS) {
            session.setStatus(status);
            session.setUpdatedAt(Instant.now());
            gameSessionRepository.save(session);
            log.info("Game {}: status changed to {}", gameId, status);
        }
        Book book = bookRepository.findById(session.getBookId());
        Section current = book == null ? null : book.findSection(session.getCurrentSectionId());
        return GameStateDto.build(session, book, current, STARTING_HEALTH);
    }

    public GameStateDto resume(String gameId) {
        GameSession session = getSessionOrThrow(gameId);
        if (session.getStatus() == GameStatus.STOPPED) {
            session.setStatus(GameStatus.IN_PROGRESS);
            session.setUpdatedAt(Instant.now());
            gameSessionRepository.save(session);
            log.info("Game {}: resumed", gameId);
        }
        Book book = bookRepository.findById(session.getBookId());
        Section current = book == null ? null : book.findSection(session.getCurrentSectionId());
        return GameStateDto.build(session, book, current, STARTING_HEALTH);
    }

    private GameSession getSessionOrThrow(String gameId) {
        return gameSessionRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));
    }
}
