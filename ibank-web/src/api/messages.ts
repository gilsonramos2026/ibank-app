import { api } from './client';

export const messagesApi = {
  unread: (): Promise<{ count: number }> =>
    api.get('/messages/unread-count').then((res) => res.data),
};