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

  constructor() {
    this.search('frontend');
  }

  search(q: string, city?: string) {
    this.jobService.search(q, city || undefined).subscribe((results) => {
      this.jobs.set(results);
    });
  }

  onSubmit(event: Event, q: string, city: string) {
    event.preventDefault();
    this.search(q.trim() || 'frontend', city.trim());
  }
}
