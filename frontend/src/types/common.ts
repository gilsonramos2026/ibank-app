export type Direction = 'DEBIT' | 'CREDIT';
export type Language = 'en' | 'pt' | 'es';

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface ApiErrorBody {
  timestamp?: string;
  status: number;
  error?: string;
  message: string;
  path?: string;
  violations?: { field: string; message: string }[];
}