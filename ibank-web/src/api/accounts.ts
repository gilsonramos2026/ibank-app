import { api } from './client';
import type { Account, AccountLookup, AccountType } from '../types/account';

const data = <T>(promise: Promise<{ data: T }>): Promise<T> =>
  promise.then((res) => res.data);

export const accountsApi = {
  list: () => data<Account[]>(api.get('/accounts')),
  create: (type: AccountType, currency: string) =>
    data<Account>(api.post('/accounts', { type, currency })),
  close: (id: number) => data<Account>(api.post(`/accounts/${id}/close`)),
  lookup: (accountNumber: string) =>
    data<AccountLookup>(api.get(`/accounts/lookup/${accountNumber}`)),
};