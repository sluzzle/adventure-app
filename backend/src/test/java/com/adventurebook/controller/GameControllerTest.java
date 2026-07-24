package com.adventurebook.controller;

import com.adventurebook.dto.response.GameStateDto;
import com.adventurebook.dto.request.StartGameRequest;
import com.adventurebook.exception.GameNotFoundException;
import com.adventurebook.exception.InvalidGameActionException;
import com.adventurebook.model.Book;
import com.adventurebook.model.GameSession;
import com.adventurebook.model.GameStatus;
import com.adventurebook.model.Section;
import com.adventurebook.model.SectionType;
import com.adventurebook.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
@ImportAutoConfiguration(JacksonAutoConfiguration.class)
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GameService gameService;

    private GameStateDto sampleState(String gameId, GameStatus status) {
        GameSession session = new GameSession();
        session.setId(gameId);
        session.setPlayerId("player-1");
        session.setBookId("book-1");
        session.setHealth(10);
        session.setStatus(status);
        session.setCreatedAt(Instant.now());
        session.setUpdatedAt(Instant.now());

        Book book = new Book();
        book.setId("book-1");
        book.setTitle("Test Book");

        Section begin = new Section();
        begin.setId("1");
        begin.setType(SectionType.BEGIN);
        begin.setOptions(Collections.emptyList());
        book.setSections(List.of(begin));
        session.setCurrentSectionId("1");
        session.getVisitedSectionIds().add("1");

        return GameStateDto.build(session, book, begin, 10);
    }

    @Test
    void startGameReturns201WithValidBody() throws Exception {
        when(gameService.startGame(eq("book-1"), eq("player-1")))
                .thenReturn(sampleState("game-1", GameStatus.IN_PROGRESS));

        StartGameRequest request = new StartGameRequest();
        request.setBookId("book-1");
        request.setPlayerId("player-1");

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gameId").value("game-1"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void startGameReturns400WhenBookIdBlank() throws Exception {
        StartGameRequest request = new StartGameRequest();
        request.setBookId("");
        request.setPlayerId("player-1");

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void listGamesReturns200() throws Exception {
        when(gameService.listGamesForPlayer("player-1")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/games").param("playerId", "player-1"))
                .andExpect(status().isOk());
    }

    @Test
    void getGameReturns200WhenFound() throws Exception {
        when(gameService.getGame("game-1")).thenReturn(sampleState("game-1", GameStatus.IN_PROGRESS));

        mockMvc.perform(get("/api/games/game-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("game-1"));
    }

    @Test
    void getGameReturns404WhenMissing() throws Exception {
        when(gameService.getGame("missing")).thenThrow(new GameNotFoundException("missing"));

        mockMvc.perform(get("/api/games/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void chooseReturns200WithValidOptionIndex() throws Exception {
        when(gameService.choose(eq("game-1"), eq(0))).thenReturn(sampleState("game-1", GameStatus.WON));

        mockMvc.perform(post("/api/games/game-1/choices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionIndex\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WON"));
    }

    @Test
    void chooseReturns400WhenOptionIndexNegative() throws Exception {
        mockMvc.perform(post("/api/games/game-1/choices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionIndex\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void chooseReturns400WhenGameAlreadyEnded() throws Exception {
        when(gameService.choose(eq("game-1"), eq(0)))
                .thenThrow(new InvalidGameActionException("This game has already ended (status=WON)."));

        mockMvc.perform(post("/api/games/game-1/choices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"optionIndex\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_ACTION"));
    }

    @Test
    void pauseReturns200() throws Exception {
        when(gameService.pause("game-1")).thenReturn(sampleState("game-1", GameStatus.STOPPED));

        mockMvc.perform(post("/api/games/game-1/pause"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("STOPPED"));
    }

    @Test
    void stopReturns200() throws Exception {
        when(gameService.stop("game-1")).thenReturn(sampleState("game-1", GameStatus.STOPPED));

        mockMvc.perform(post("/api/games/game-1/stop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("STOPPED"));
    }

    @Test
    void resumeReturns200() throws Exception {
        when(gameService.resume("game-1")).thenReturn(sampleState("game-1", GameStatus.IN_PROGRESS));

        mockMvc.perform(post("/api/games/game-1/resume"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }
}
