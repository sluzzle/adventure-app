package com.adventurebook.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adventurebook.dto.request.ChoiceRequest;
import com.adventurebook.dto.request.StartGameRequest;
import com.adventurebook.dto.response.GameStateDto;
import com.adventurebook.dto.response.GameSummaryDto;
import com.adventurebook.service.GameService;

@RestController
@RequestMapping("/api/games")
public class GameController {

    
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping
    public ResponseEntity<GameStateDto> startGame(@Valid @RequestBody StartGameRequest request) {
        GameStateDto state = gameService.startGame(request.getBookId(), request.getPlayerId());
        return ResponseEntity.status(HttpStatus.CREATED).body(state);
    }

    @GetMapping
    public List<GameSummaryDto> listGames(@RequestParam String playerId) {
        return gameService.listGamesForPlayer(playerId);
    }

    @GetMapping("/{gameId}")
    public GameStateDto getGame(@PathVariable String gameId) {
        return gameService.getGame(gameId);
    }

    @PostMapping("/{gameId}/choices")
    public GameStateDto choose(@PathVariable String gameId, @Valid @RequestBody ChoiceRequest request) {
        return gameService.choose(gameId, request.getOptionIndex());
    }

    @PostMapping("/{gameId}/pause")
    public GameStateDto pause(@PathVariable String gameId) {
        return gameService.pause(gameId);
    }

    @PostMapping("/{gameId}/stop")
    public GameStateDto stop(@PathVariable String gameId) {
        return gameService.stop(gameId);
    }

    @PostMapping("/{gameId}/resume")
    public GameStateDto resume(@PathVariable String gameId) {
        return gameService.resume(gameId);
    }
}
