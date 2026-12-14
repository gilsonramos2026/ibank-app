import type { Branch, BranchType, Withdrawal, WithdrawalMethod } from "../types/branch";
import { api } from "./client";

async function data<T>(request: Promise<{ data: T }>): Promise<T> {
  const res = await request;
  return res.data;
}

export const branchesApi = {
  search: (params: { type?: BranchType | ''; q?: string }) =>
    data<Branch[]>(api.get('/branches', { params: { type: params.type || undefined, q: params.q || undefined } })),
};

export const withdrawalsApi = {
  list: () => data<Withdrawal[]>(api.get('/withdrawals')),
  create: (body: { accountId: number; amount: number; method: WithdrawalMethod; branchId?: number }) =>
    data<Withdrawal>(api.post('/withdrawals', body)),
  cancel: (id: number) => data<Withdrawal>(api.post(`/withdrawals/${id}/cancel`)),
};