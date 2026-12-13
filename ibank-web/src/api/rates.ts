import { api } from './client';
import type { RateResponse } from '../types/exchange';

export const ratesApi = {
  list: async (): Promise<RateResponse[]> => {
    const { data } = await api.get<RateResponse[]>('/exchange/rates');
    return data;
  },
};