import { api } from '../api';
import type { ExchangeResult, Quote, Rate } from '../types';
import { extractData } from './http';

export const exchangeApi = {
  rates: () => extractData<Rate[]>(api.get('/exchange/rates')),
  quote: (from: string, to: string, amount: number) =>
    extractData<Quote>(api.post('/exchange/quote', { from, to, amount })),
  exchange: (fromAccountId: number, toAccountId: number, amount: number) =>
    extractData<ExchangeResult>(api.post('/exchange', { fromAccountId, toAccountId, amount })),
};