import { api } from '../api';
import type { Branch, BranchType, Dashboard, Message, Report } from '../types';
import { extractData } from './http';

export const branchesApi = {
  search: (params: { type?: BranchType | ''; q?: string }) =>
    extractData<Branch[]>(
      api.get('/branches', {
        params: { type: params.type || undefined, q: params.q || undefined },
      }),
    ),
};

export const messagesApi = {
  list: () => extractData<Message[]>(api.get('/messages')),
  unread: () => extractData<{ count: number }>(api.get('/messages/unread-count')),
  send: (body: string) => extractData<Message[]>(api.post('/messages', { body })),
  readAll: () => extractData<{ message: string }>(api.post('/messages/read-all')),
  read: (id: number) => extractData<{ message: string }>(api.post(`/messages/${id}/read`)),
};

export const reportsApi = {
  dashboard: () => extractData<Dashboard>(api.get('/dashboard')),
  report: (months: number) => extractData<Report>(api.get('/reports', { params: { months } })),
};