import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { GameState, GameSummary } from '../models/game.model';

@Injectable({ providedIn: 'root' })
export class GameService {
  private readonly http = inject(HttpClient);

  start(bookId: string, playerId: string): Observable<GameState> {
    return this.http.post<GameState>(`${API_BASE_URL}/games`, { bookId, playerId });
  }

  get(gameId: string): Observable<GameState> {
    return this.http.get<GameState>(`${API_BASE_URL}/games/${gameId}`);
  }

  listForPlayer(playerId: string): Observable<GameSummary[]> {
    return this.http.get<GameSummary[]>(`${API_BASE_URL}/games`, { params: { playerId } });
  }

  choose(gameId: string, optionIndex: number): Observable<GameState> {
    return this.http.post<GameState>(`${API_BASE_URL}/games/${gameId}/choices`, { optionIndex });
  }

  pause(gameId: string): Observable<GameState> {
    return this.http.post<GameState>(`${API_BASE_URL}/games/${gameId}/pause`, {});
  }

  stop(gameId: string): Observable<GameState> {
    return this.http.post<GameState>(`${API_BASE_URL}/games/${gameId}/stop`, {});
  }

  resume(gameId: string): Observable<GameState> {
    return this.http.post<GameState>(`${API_BASE_URL}/games/${gameId}/resume`, {});
  }
}
