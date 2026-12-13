export type FavoriteStatus =
  'SAVED' | 'APPLIED' | 'ASSESSMENT' | 'INTERVIEW' | 'OFFER' | 'REJECTED';

export interface Favorite {
  id: number;
  jobId: string;
  title: string;
  company: string;
  url: string;
  status: FavoriteStatus;
  notes: string | null;
}
