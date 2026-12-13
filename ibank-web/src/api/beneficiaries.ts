import { api } from './client';
import type { Beneficiary, BeneficiaryInput } from '../types/beneficiary';

export const beneficiariesApi = {
  list: async (): Promise<Beneficiary[]> => {
    const { data } = await api.get<Beneficiary[]>('/beneficiaries');
    return data;
  },

  create: async (b: BeneficiaryInput): Promise<Beneficiary> => {
    const { data } = await api.post<Beneficiary>('/beneficiaries', b);
    return data;
  },

  update: async (id: number, b: BeneficiaryInput): Promise<Beneficiary> => {
    const { data } = await api.put<Beneficiary>(`/beneficiaries/${id}`, b);
    return data;
  },

  remove: async (id: number): Promise<void> => {
    await api.delete(`/beneficiaries/${id}`);
  },
};