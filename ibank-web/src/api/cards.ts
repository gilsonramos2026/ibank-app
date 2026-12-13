import { api } from './client';
import type { Card, CardBrand, CardType } from '../types/card';

const data = <T>(promise: Promise<{ data: T }>): Promise<T> =>
  promise.then((res) => res.data);

export const cardsApi = {
  list: () => data<Card[]>(api.get('/cards')),
  issue: (accountId: number, type: CardType, brand: CardBrand) =>
    data<Card>(api.post('/cards', { accountId, type, brand })),
  lock: (id: number, locked: boolean) =>
    data<Card>(api.patch(`/cards/${id}/lock`, { locked })),
  repay: (id: number, accountId: number, amount: number) =>
    data<Card>(api.post(`/cards/${id}/repay`, { accountId, amount })),
};