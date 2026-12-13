import { Component, inject, signal } from '@angular/core';
import { JobService } from '../job.service';
import { JobAd } from '../job.model';
import { JobCard } from '../job-card/job-card';

@Component({
  imports: [JobCard],
  selector: 'app-job-search',
  styleUrl: './job-search.scss',
  templateUrl: './job-search.html',
})
export class JobSearch {
  private jobService = inject(JobService);

  jobs = signal<JobAd[]>([]);
  query = signal('');
  city = signal('');
  loading = signal(false);
  error = signal(false);
  searched = signal(false);

  search(q: string, city?: string) {
    this.query.set(q);
    this.city.set(city ?? '');
    this.loading.set(true);
    this.error.set(false);
    this.searched.set(true);

    this.jobService.search(q, city || undefined).subscribe({
      next: (results) => {
        this.jobs.set(results);
        this.loading.set(false);
      },
      error: () => {
        this.jobs.set([]);
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  onSubmit(event: Event, q: string, city: string) {
    event.preventDefault();
    const query = q.trim();
    if (!query) return;
    this.search(query, city.trim());
  }
}
