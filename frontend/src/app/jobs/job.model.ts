export interface JobAd {
  id: string;
  title: string;
  company: string;
  city: string;
  published: string;
  url: string;
}

export interface JobDetail {
  id: string;
  title: string;
  company: string;
  address: string;
  employmentType: string;
  duration: string;
  workingHours: string;
  salary: string;
  published: string;
  deadline: string;
  description: string;
  applyEmail: string | null;
  applyUrl: string | null;
  requirements: string[];
  merits: string[];
  url: string;
}
