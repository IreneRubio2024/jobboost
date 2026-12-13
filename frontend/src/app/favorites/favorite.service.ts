import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Favorite, FavoriteStatus } from './favorite.model';
import { JobAd } from '../jobs/job.model';

@Injectable({ providedIn: 'root' })
export class FavoriteService {
  private http = inject(HttpClient);

  getAll(): Observable<Favorite[]> {
    return this.http.get<Favorite[]>('/api/favorites');
  }

  add(job: JobAd): Observable<Favorite> {
    return this.http.post<Favorite>('/api/favorites', {
      jobId: job.id,
      title: job.title,
      company: job.company,
      url: job.url,
    });
  }

  update(id: number, status: FavoriteStatus, notes: string | null): Observable<Favorite> {
    return this.http.put<Favorite>(`/api/favorites/${id}`, { status, notes });
  }

  remove(id: number): Observable<void> {
    return this.http.delete<void>(`/api/favorites/${id}`);
  }
}
