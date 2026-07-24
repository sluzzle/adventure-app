package com.adventurebook.service;

import com.adventurebook.dto.response.GameStateDto;
import com.adventurebook.exception.InvalidGameActionException;
import com.adventurebook.model.Book;
import com.adventurebook.model.Consequence;
import com.adventurebook.model.ConsequenceType;
import com.adventurebook.model.Difficulty;
import com.adventurebook.model.GameSession;
import com.adventurebook.model.GameStatus;
import com.adventurebook.model.Option;
import com.adventurebook.model.Section;
import com.adventurebook.model.SectionType;
import com.adventurebook.repository.BookRepository;
import com.adventurebook.repository.GameSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameServiceTest {

    private static final String BOOK_ID = "test-book";

    private BookRepository bookRepository;
    private GameSessionRepository gameSessionRepository;
    private GameService gameService;
    private final Map<String, GameSession> sessions = new HashMap<>();

    private Section section(String id, SectionType type, Option... options) {
        Section s = new Section();
        s.setId(id);
        s.setText("text-" + id);
        s.setType(type);
        s.setOptions(new ArrayList<>(Arrays.asList(options)));
        return s;
    }

    @BeforeEach
    void setUp() {
        Consequence fatal = new Consequence(ConsequenceType.LOSE_HEALTH, 15, "A trap kills you.");
        Consequence heal = new Consequence(ConsequenceType.GAIN_HEALTH, 3, "You feel better.");

        Option safeChoice = new Option("Take the safe path", "3", null);
        Option fatalChoice = new Option("Take the deadly path", "2", fatal);
        Section begin = section("1", SectionType.BEGIN, safeChoice, fatalChoice);
        Section middle = section("2", SectionType.NODE, new Option("heal up", "3", heal));
        Section end = section("3", SectionType.END);

        Book book = new Book();
        book.setId(BOOK_ID);
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setDifficulty(Difficulty.EASY);
        book.setSections(Arrays.asList(begin, middle, end));
        book.setValid(true);
        book.setValidationErrors(new ArrayList<>());

        bookRepository = mock(BookRepository.class);
        when(bookRepository.findById(BOOK_ID)).thenReturn(book);

        gameSessionRepository = mock(GameSessionRepository.class);
        when(gameSessionRepository.save(any(GameSession.class))).thenAnswer(invocation -> {
            GameSession s = invocation.getArgument(0);
            sessions.put(s.getId(), s);
            return s;
        });
        when(gameSessionRepository.findById(any(String.class))).thenAnswer(invocation -> {
            String id = invocation.getArgument(0);
            return Optional.ofNullable(sessions.get(id));
        });

        gameService = new GameService(bookRepository, gameSessionRepository);
    }

    @Test
    void startGamePlacesPlayerAtBeginWithFullHealth() {
        GameStateDto state = gameService.startGame(BOOK_ID, "player-1");
        assertEquals(GameService.STARTING_HEALTH, state.getHealth());
        assertEquals("1", state.getCurrentSection().getId());
        assertEquals(GameStatus.IN_PROGRESS, state.getStatus());
    }

    @Test
    void reachingAnEndSectionWins() {
        GameStateDto started = gameService.startGame(BOOK_ID, "player-1");
        GameStateDto after = gameService.choose(started.getGameId(), 0);
        assertEquals(GameStatus.WON, after.getStatus());
        assertEquals("3", after.getCurrentSection().getId());
        assertEquals(GameService.STARTING_HEALTH, after.getHealth());
    }

    @Test
    void fatalConsequenceKillsThePlayerBeforeMoving() {
        GameStateDto started = gameService.startGame(BOOK_ID, "player-1");
        GameStateDto after = gameService.choose(started.getGameId(), 1);
        assertEquals(GameStatus.DEAD, after.getStatus());
        assertEquals(0, after.getHealth());
        assertEquals("1", after.getCurrentSection().getId());
    }

    @Test
    void cannotChooseAfterGameHasEnded() {
        GameStateDto started = gameService.startGame(BOOK_ID, "player-1");
        gameService.choose(started.getGameId(), 0);
        assertThrows(InvalidGameActionException.class,
                () -> gameService.choose(started.getGameId(), 0));
    }

    @Test
    void healthNeverExceedsStartingMax() {
        GameStateDto started = gameService.startGame(BOOK_ID, "player-1");
        GameSession session = sessions.get(started.getGameId());
        session.setCurrentSectionId("2");
        session.setHealth(9);
        GameStateDto after = gameService.choose(started.getGameId(), 0);
        assertEquals(GameService.STARTING_HEALTH, after.getHealth());
    }
}
