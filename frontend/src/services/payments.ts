import { api } from '../api';
import type {
  BillType,
  BillTypeInfo,
  Carrier,
  Deposit,
  DepositInput,
  Invoice,
  PayBillResult,
  TopupResult,
  Withdrawal,
  WithdrawalMethod,
} from '../types';
import { extractData } from './http';

export const billsApi = {
  types: () => extractData<BillTypeInfo[]>(api.get('/bills/types')),
  lookup: (type: BillType, customerCode: string) =>
    extractData<Invoice>(api.get('/bills/lookup', { params: { type, customerCode } })),
  pay: (invoiceId: number, accountId: number) =>
    extractData<PayBillResult>(api.post('/bills/pay', { invoiceId, accountId })),
};

export const depositsApi = {
  create: (body: DepositInput) => extractData<Deposit>(api.post('/deposits', body)),
  list: () => extractData<Deposit[]>(api.get('/deposits')),
};

export const topupApi = {
  carriers: () => extractData<Carrier[]>(api.get('/topups/carriers')),
  topup: (body: { accountId: number; phoneNumber: string; carrier: string; amount: number }) =>
    extractData<TopupResult>(api.post('/topups', body)),
};

export const withdrawalsApi = {
  list: () => extractData<Withdrawal[]>(api.get('/withdrawals')),
  create: (body: { accountId: number; amount: number; method: WithdrawalMethod; branchId?: number }) =>
    extractData<Withdrawal>(api.post('/withdrawals', body)),
  cancel: (id: number) => extractData<Withdrawal>(api.post(`/withdrawals/${id}/cancel`)),
};