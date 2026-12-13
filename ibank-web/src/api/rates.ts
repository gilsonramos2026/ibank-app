import { api } from './client';
import type { Rate } from '../types/exchange';

export const ratesApi = {
  list: async (): Promise<Rate[]> => {
    const { data } = await api.get<Rate[]>('/exchange/rates');
    return data;
  },
};