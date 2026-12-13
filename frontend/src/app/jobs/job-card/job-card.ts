import { Component, input } from '@angular/core';
import { JobAd } from '../job.model';

@Component({
  imports: [],
  selector: 'app-job-card',
  styleUrl: './job-card.scss',
  templateUrl: './job-card.html',
})
export class JobCard {
  job = input.required<JobAd>();
}
