import { api } from '../api';
import type { Beneficiary, BeneficiaryInput, Transfer, TransferRequest } from '../types';
import { extractData } from './http';

export const transfersApi = {
  initiate: (body: TransferRequest) => extractData<Transfer>(api.post('/transfers', body)),
  confirm: (id: number, otp: string) => extractData<Transfer>(api.post(`/transfers/${id}/confirm`, { otp })),
  resendOtp: (id: number) => extractData<Transfer>(api.post(`/transfers/${id}/resend-otp`)),
  cancel: (id: number) => extractData<Transfer>(api.post(`/transfers/${id}/cancel`)),
};

export const beneficiariesApi = {
  list: () => extractData<Beneficiary[]>(api.get('/beneficiaries')),
  create: (body: BeneficiaryInput) => extractData<Beneficiary>(api.post('/beneficiaries', body)),
  update: (id: number, body: BeneficiaryInput) =>
    extractData<Beneficiary>(api.put(`/beneficiaries/${id}`, body)),
  remove: (id: number) => api.delete(`/beneficiaries/${id}`).then(() => undefined),
};