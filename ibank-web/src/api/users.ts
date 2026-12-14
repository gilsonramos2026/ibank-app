import { api } from './client';
import type { Language, User } from '../types';

const data = <T>(promise: Promise<{ data: T }>): Promise<T> =>
  promise.then((res) => res.data);

export const userApi = {
  me: () => data<User>(api.get('/users/me')),
  update: (body: { fullName: string; phone?: string; avatarUrl?: string }) =>
    data<User>(api.put('/users/me', body)),
  changePassword: (currentPassword: string, newPassword: string) =>
    data<{ message: string }>(api.post('/users/me/change-password', { currentPassword, newPassword })),
  setLanguage: (language: Language) =>
    data<User>(api.patch('/users/me/language', { language })),
};