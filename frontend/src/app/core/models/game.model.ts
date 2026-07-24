export type GameStatus = 'IN_PROGRESS' | 'STOPPED' | 'WON' | 'DEAD';
export type SectionType = 'BEGIN' | 'NODE' | 'END';

export interface OptionView {
  index: number;
  description: string;
}

export interface SectionView {
  id: string;
  text: string;
  type: SectionType;
  options: OptionView[];
}

export interface GameState {
  gameId: string;
  playerId: string;
  bookId: string;
  bookTitle: string;
  health: number;
  maxHealth: number;
  status: GameStatus;
  currentSection: SectionView | null;
  visitedCount: number;
  totalSections: number;
  lastMessage: string | null;
}

export interface GameSummary {
  gameId: string;
  playerId: string;
  bookId: string;
  bookTitle: string;
  health: number;
  status: GameStatus;
  updatedAt: string;
}
