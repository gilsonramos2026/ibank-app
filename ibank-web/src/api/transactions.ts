import { api } from './client';
import type { Page } from '../types/common';
import type { Transaction, TransactionFilter } from '../types/transaction';

const data = <T>(promise: Promise<{ data: T }>): Promise<T> =>
  promise.then((res) => res.data);

export const transactionsApi = {
  search: (f: TransactionFilter) => {
    const params: Record<string, string | number> = {};
    Object.entries(f).forEach(([k, v]) => {
      if (v !== undefined && v !== '' && v !== null) {
        params[k] = v as string | number;
      }
    });
    return data<Page<Transaction>>(api.get('/transactions', { params }));
  },
  get: (id: number) => data<Transaction>(api.get(`/transactions/${id}`)),
};