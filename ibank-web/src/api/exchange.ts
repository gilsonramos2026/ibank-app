import { api } from './client';
import type { ExchangeResult, Quote, Rate } from '../types';

async function data<T>(request: Promise<{ data: T }>): Promise<T> {
  const response = await request;
  return response.data;
}

export const exchangeApi = {
  rates: () => data<Rate[]>(api.get('/exchange/rates')),
  quote: (from: string, to: string, amount: number) =>
    data<Quote>(api.post('/exchange/quote', { from, to, amount })),
  exchange: (fromAccountId: number, toAccountId: number, amount: number) =>
    data<ExchangeResult>(api.post('/exchange', { fromAccountId, toAccountId, amount })),
};