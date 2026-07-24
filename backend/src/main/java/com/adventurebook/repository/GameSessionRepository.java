package com.adventurebook.repository;

import com.adventurebook.model.GameSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameSessionRepository extends JpaRepository<GameSession, String> {

    List<GameSession> findByPlayerIdOrderByUpdatedAtDesc(String playerId);
}
