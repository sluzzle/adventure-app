import { Injectable } from '@angular/core';

const STORAGE_KEY = 'adventure-book-player-id';

@Injectable({ providedIn: 'root' })
export class PlayerService {
  private readonly playerId: string;

  constructor() {
    let id = localStorage.getItem(STORAGE_KEY);
    if (!id) {
      id = this.generateId();
      localStorage.setItem(STORAGE_KEY, id);
    }
    this.playerId = id;
  }

  getPlayerId(): string {
    return this.playerId;
  }

  private generateId(): string {
    if (typeof crypto !== 'undefined' && 'randomUUID' in crypto) {
      return crypto.randomUUID();
    }
    return 'player-' + Math.random().toString(36).slice(2) + Date.now().toString(36);
  }
}
