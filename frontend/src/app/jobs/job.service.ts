import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { JobAd, JobDetail } from './job.model';

@Injectable({ providedIn: 'root' })
export class JobService {
  private http = inject(HttpClient);

  search(q: string, city?: string): Observable<JobAd[]> {
    let params = new HttpParams().set('q', q);
    if (city) params = params.set('city', city);
    return this.http.get<JobAd[]>('/api/jobs', { params });
  }

  getById(id: string): Observable<JobDetail> {
    return this.http.get<JobDetail>(`/api/jobs/${id}`);
  }
}
