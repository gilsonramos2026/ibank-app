import type { CloseSavingsResult, InterestRate, Savings } from '../types/savingsStatus';
import { api } from './client';

async function data<T>(request: Promise<{ data: T }>): Promise<T> {
  const res = await request;
  return res.data;
}

export const savingsApi = {
  rates: () => data<InterestRate[]>(api.get('/interest-rates')),
  list: () => data<Savings[]>(api.get('/savings')),
  open: (body: { accountId: number; name: string; amount: number; termMonths: number }) =>
    data<Savings>(api.post('/savings', body)),
  close: (id: number) => data<CloseSavingsResult>(api.post(`/savings/${id}/close`)),
};