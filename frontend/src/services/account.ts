import { api } from '../api';
import type {
  Account,
  AccountLookup,
  AccountType,
  Card,
  CardBrand,
  CardType,
  Page,
  Transaction,
  TransactionFilter,
} from '../types';
import { cleanParams, extractData } from './http';

export const accountsApi = {
  list: () => extractData<Account[]>(api.get('/accounts')),
  create: (type: AccountType, currency: string) =>
    extractData<Account>(api.post('/accounts', { type, currency })),
  close: (id: number) => extractData<Account>(api.post(`/accounts/${id}/close`)),
  lookup: (accountNumber: string) =>
    extractData<AccountLookup>(api.get(`/accounts/lookup/${accountNumber}`)),
};

export const cardsApi = {
  list: () => extractData<Card[]>(api.get('/cards')),
  issue: (accountId: number, type: CardType, brand: CardBrand) =>
    extractData<Card>(api.post('/cards', { accountId, type, brand })),
  lock: (id: number, locked: boolean) =>
    extractData<Card>(api.patch(`/cards/${id}/lock`, { locked })),
  repay: (id: number, accountId: number, amount: number) =>
    extractData<Card>(api.post(`/cards/${id}/repay`, { accountId, amount })),
};

export const transactionsApi = {
  search: (filters: TransactionFilter) =>
    extractData<Page<Transaction>>(api.get('/transactions', { params: cleanParams(filters) })),
  get: (id: number) => extractData<Transaction>(api.get(`/transactions/${id}`)),
};