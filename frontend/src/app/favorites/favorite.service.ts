import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Favorite, FavoriteStatus } from './favorite.model';
import { JobAd } from '../jobs/job.model';

@Injectable({ providedIn: 'root' })
export class FavoriteService {
  private http = inject(HttpClient);

  /** Saved favorites, shared by the search page and the favorites page. */
  favorites = signal<Favorite[]>([]);

  constructor() {
    this.reload();
  }

  reload(): void {
    this.getAll().subscribe({
      next: (list) => this.favorites.set(list),
      error: (err) => console.error('Could not load favorites', err),
    });
  }

  getAll(): Observable<Favorite[]> {
    return this.http.get<Favorite[]>('/api/favorites');
  }

  add(job: JobAd): Observable<Favorite> {
    return this.http
      .post<Favorite>('/api/favorites', {
        jobId: job.id,
        title: job.title,
        company: job.company,
        url: job.url,
      })
      .pipe(tap((fav) => this.favorites.update((list) => [...list, fav])));
  }

  update(id: number, status: FavoriteStatus, notes: string | null): Observable<Favorite> {
    return this.http
      .put<Favorite>(`/api/favorites/${id}`, { status, notes })
      .pipe(
        tap((updated) =>
          this.favorites.update((list) => list.map((f) => (f.id === id ? updated : f))),
        ),
      );
  }

  remove(id: number): Observable<void> {
    return this.http
      .delete<void>(`/api/favorites/${id}`)
      .pipe(tap(() => this.favorites.update((list) => list.filter((f) => f.id !== id))));
  }
}
