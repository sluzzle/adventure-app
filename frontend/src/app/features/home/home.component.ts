
import { Component, OnInit, inject, signal, computed, ChangeDetectionStrategy } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { BookService } from '../../core/services/book.service';
import { GameService } from '../../core/services/game.service';
import { PlayerService } from '../../core/services/player.service';
import { BookSummary, Difficulty } from '../../core/models/book.model';
import { GameSummary } from '../../core/models/game.model';

const DIFFICULTIES: Difficulty[] = ['EASY', 'MEDIUM', 'HARD'];

@Component({
    selector: 'app-home',
    imports: [FormsModule],
    templateUrl: './home.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrl: './home.component.scss'
})
export class HomeComponent implements OnInit {
  private readonly bookService = inject(BookService);
  private readonly gameService = inject(GameService);
  private readonly playerService = inject(PlayerService);
  private readonly router = inject(Router);

  readonly difficulties = DIFFICULTIES;

  readonly books = signal<BookSummary[]>([]);
  readonly savedGames = signal<GameSummary[]>([]);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly startingBookId = signal<string | null>(null);

  readonly searchTerm = signal('');
  readonly selectedDifficulty = signal<Difficulty | null>(null);
  readonly selectedCategory = signal<string | null>(null);

  readonly allCategories = computed(() => {
    const set = new Set<string>();
    for (const b of this.books()) {
      for (const c of b.categories) set.add(c);
    }
    return Array.from(set).sort();
  });

  private searchDebounce?: ReturnType<typeof setTimeout>;

  ngOnInit(): void {
    this.loadBooks();
    this.loadSavedGames();
  }

  onSearchInput(value: string): void {
    this.searchTerm.set(value);
    clearTimeout(this.searchDebounce);
    this.searchDebounce = setTimeout(() => this.loadBooks(), 300);
  }

  toggleDifficulty(d: Difficulty): void {
    this.selectedDifficulty.set(this.selectedDifficulty() === d ? null : d);
    this.loadBooks();
  }

  toggleCategory(c: string): void {
    this.selectedCategory.set(this.selectedCategory() === c ? null : c);
    this.loadBooks();
  }

  clearFilters(): void {
    this.searchTerm.set('');
    this.selectedDifficulty.set(null);
    this.selectedCategory.set(null);
    this.loadBooks();
  }

  loadBooks(): void {
    this.loading.set(true);
    this.errorMessage.set(null);
    this.bookService
      .list({
        search: this.searchTerm() || undefined,
        difficulty: this.selectedDifficulty() ?? undefined,
        category: this.selectedCategory() ?? undefined
      })
      .subscribe({
        next: books => {
          this.books.set(books);
          this.loading.set(false);
        },
        error: () => {
          this.errorMessage.set(
            'Could not reach the backend. Is the Spring Boot server running on http://localhost:8080?'
          );
          this.loading.set(false);
        }
      });
  }

  loadSavedGames(): void {
    this.gameService.listForPlayer(this.playerService.getPlayerId()).subscribe({
      next: games => this.savedGames.set(games.filter(g => g.status === 'IN_PROGRESS' || g.status === 'STOPPED')),
      error: () => this.savedGames.set([])
    });
  }

  beginQuest(book: BookSummary): void {
    if (!book.valid || this.startingBookId()) {
      return;
    }
    this.startingBookId.set(book.id);
    this.gameService.start(book.id, this.playerService.getPlayerId()).subscribe({
      next: state => this.router.navigate(['/game', state.gameId]),
      error: () => {
        this.errorMessage.set('Could not start the game. Please try again.');
        this.startingBookId.set(null);
      }
    });
  }

  resumeGame(game: GameSummary): void {
    this.router.navigate(['/game', game.gameId]);
  }
}
