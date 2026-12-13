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
    this.jobService.search('frontend').subscribe((results) => {
      this.jobs.set(results);
    });
  }
}
