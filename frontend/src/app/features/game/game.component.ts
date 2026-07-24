
import { Component, OnInit, inject, signal, computed, ChangeDetectionStrategy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { GameService } from '../../core/services/game.service';
import { GameState } from '../../core/models/game.model';

@Component({
    selector: 'app-game',
    imports: [],
    templateUrl: './game.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrl: './game.component.scss'
})
export class GameComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly gameService = inject(GameService);

  readonly game = signal<GameState | null>(null);
  readonly loading = signal(true);
  readonly errorMessage = signal<string | null>(null);
  readonly choosingIndex = signal<number | null>(null);
  readonly savedNotice = signal(false);

  readonly healthPercent = computed(() => {
    const g = this.game();
    if (!g) return 0;
    return Math.max(0, Math.min(100, Math.round((g.health / g.maxHealth) * 100)));
  });

  readonly healthTier = computed<'critical' | 'low' | 'normal'>(() => {
    const percent = this.healthPercent();
    if (percent <= 20) return 'critical';
    if (percent <= 40) return 'low';
    return 'normal';
  });

  readonly progressPercent = computed(() => {
    const g = this.game();
    if (!g || g.totalSections === 0) return 0;
    return Math.max(0, Math.min(100, Math.round((g.visitedCount / g.totalSections) * 100)));
  });

  private gameId!: string;

  ngOnInit(): void {
    this.gameId = this.route.snapshot.paramMap.get('gameId')!;
    this.loadGame();
  }

  loadGame(): void {
    this.loading.set(true);
    this.errorMessage.set(null);
    this.gameService.get(this.gameId).subscribe({
      next: state => {
        this.game.set(state);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('This game could not be found.');
        this.loading.set(false);
      }
    });
  }

  choose(optionIndex: number): void {
    if (this.choosingIndex() !== null) return;
    this.choosingIndex.set(optionIndex);
    this.gameService.choose(this.gameId, optionIndex).subscribe({
      next: state => {
        this.game.set(state);
        this.choosingIndex.set(null);
      },
      error: () => {
        this.errorMessage.set('That choice could not be applied. Please retry.');
        this.choosingIndex.set(null);
      }
    });
  }

  pauseAndExit(): void {
    this.gameService.pause(this.gameId).subscribe({
      next: () => this.router.navigate(['/']),
      error: () => this.router.navigate(['/'])
    });
  }

  resumeGame(): void {
    this.gameService.resume(this.gameId).subscribe({
      next: state => this.game.set(state)
    });
  }

  saveProgress(): void {
    // Progress is already persisted server-side after every choice; this is
    // a reassuring confirmation for the player rather than a new API call.
    this.savedNotice.set(true);
    setTimeout(() => this.savedNotice.set(false), 2000);
  }

  backToLibrary(): void {
    this.router.navigate(['/']);
  }
}
