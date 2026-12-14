import { api } from './client';
import type { Message } from '../types/message';

const data = <T>(promise: Promise<{ data: T }>): Promise<T> =>
  promise.then((res) => res.data);

export const messagesApi = {
  list: () => data<Message[]>(api.get('/messages')),
  unread: () => data<{ count: number }>(api.get('/messages/unread-count')),
  send: (body: string) => data<Message[]>(api.post('/messages', { body })),
  readAll: () => data<{ message: string }>(api.post('/messages/read-all')),
  read: (id: number) => data<{ message: string }>(api.post(`/messages/${id}/read`)),
};