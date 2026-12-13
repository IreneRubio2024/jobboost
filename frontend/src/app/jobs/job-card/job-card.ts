import { Component, computed, inject, input, signal } from '@angular/core';
import { Observable, finalize } from 'rxjs';
import { JobAd } from '../job.model';
import { FavoriteService } from '../../favorites/favorite.service';

@Component({
  imports: [],
  selector: 'app-job-card',
  styleUrl: './job-card.scss',
  templateUrl: './job-card.html',
})
export class JobCard {
  job = input.required<JobAd>();
  private favoriteService = inject(FavoriteService);

  favorite = computed(() =>
    this.favoriteService.favorites().find((f) => f.jobId === this.job().id),
  );
  saved = computed(() => !!this.favorite());

  /** True while a save/remove request is in flight, to block double clicks. */
  busy = signal(false);

  toggle() {
    if (this.busy()) return;
    this.busy.set(true);

    const fav = this.favorite();
    const request: Observable<unknown> = fav
      ? this.favoriteService.remove(fav.id)
      : this.favoriteService.add(this.job());

    request.pipe(finalize(() => this.busy.set(false))).subscribe({
      error: (err) => {
        console.error('Could not update favorite', err);
        // Server and UI may be out of sync (e.g. 409 Conflict): reload the truth.
        this.favoriteService.reload();
      },
    });
  }
}
