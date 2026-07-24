export type Difficulty = 'EASY' | 'MEDIUM' | 'HARD';

export interface BookSummary {
  id: string;
  title: string;
  author: string;
  difficulty: Difficulty;
  categories: string[];
  sectionCount: number;
  valid: boolean;
}

export type BookDetail = BookSummary;
