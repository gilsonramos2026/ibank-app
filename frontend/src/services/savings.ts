import { api } from '../api';
import type { CloseSavingsResult, InterestRate, Savings } from '../types';
import { extractData } from './http';

export const savingsApi = {
  rates: () => extractData<InterestRate[]>(api.get('/interest-rates')),
  list: () => extractData<Savings[]>(api.get('/savings')),
  open: (body: { accountId: number; name: string; amount: number; termMonths: number }) =>
    extractData<Savings>(api.post('/savings', body)),
  close: (id: number) => extractData<CloseSavingsResult>(api.post(`/savings/${id}/close`)),
};