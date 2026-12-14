import type { Dashboard } from '../types/dashboard';
import { api} from './client';

async function data<T>(request: Promise<{ data: T }>): Promise<T> {
  const response = await request;
  return response.data;
}

export const reportsApi = {
  dashboard: () => data<Dashboard>(api.get('/dashboard')),
  report: (months: number) => data<Report>(api.get('/reports', { params: { months } })),
};