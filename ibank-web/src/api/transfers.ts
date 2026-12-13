import { api } from './client';
import type { Transfer, TransferRequest } from '../types/transfer';

export const transfersApi = {
  initiate: async (body: TransferRequest): Promise<Transfer> => {
    const { data } = await api.post<Transfer>('/transfers', body);
    return data;
  },

  confirm: async (id: number, otp: string): Promise<Transfer> => {
    const { data } = await api.post<Transfer>(`/transfers/${id}/confirm`, { otp });
    return data;
  },

  resendOtp: async (id: number): Promise<Transfer> => {
    const { data } = await api.post<Transfer>(`/transfers/${id}/resend-otp`);
    return data;
  },

  cancel: async (id: number): Promise<Transfer> => {
    const { data } = await api.post<Transfer>(`/transfers/${id}/cancel`);
    return data;
  },

  get: async (id: number): Promise<Transfer> => {
    const { data } = await api.get<Transfer>(`/transfers/${id}`);
    return data;
  },
};