import { useQuery } from '@tanstack/react-query';
import { exchangeApi } from '../services/exchange';

export const useRates = () => useQuery({ queryKey: ['rates'], queryFn: exchangeApi.rates, staleTime: 5 * 60_000 });