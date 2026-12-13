import { api } from './client';
import type { CurrencyRateOption } from '../components/accounts/CreateAccountModal';

export const ratesApi = {
  list: async (): Promise<CurrencyRateOption[]> => {
    const response = await api.get<CurrencyRateOption[]>('/rates');
    return response.data;
  },
};