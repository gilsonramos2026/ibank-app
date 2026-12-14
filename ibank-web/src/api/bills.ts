import type {
  BillType,
  BillTypeInfo,
  Carrier,
  Invoice,
  PayBillResult,
  TopupResult,
} from "../types";
import { api } from "./client";

const data = <T>(promise: Promise<{ data: T }>): Promise<T> =>
  promise.then((res) => res.data);

export const billsApi = {
  types: () => data<BillTypeInfo[]>(api.get('/bills/types')),
  lookup: (type: BillType, customerCode: string) =>
    data<Invoice>(api.get('/bills/lookup', { params: { type, customerCode } })),
  pay: (invoiceId: number, accountId: number) =>
    data<PayBillResult>(api.post('/bills/pay', { invoiceId, accountId })),
};

export const topupApi = {
  carriers: () => data<Carrier[]>(api.get('/topups/carriers')),
  topup: (body: { accountId: number; phoneNumber: string; carrier: string; amount: number }) =>
    data<TopupResult>(api.post('/topups', body)),
};