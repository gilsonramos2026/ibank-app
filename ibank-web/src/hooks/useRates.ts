import { useQuery } from '@tanstack/react-query';
import { ratesApi } from '../api';
import type { RateResponse } from '../types/exchange';

export function useRates() {
  return useQuery<RateResponse[]>({
    queryKey: ['rates'],
    queryFn: ratesApi.list,
    refetchInterval: 30_000,
    refetchOnWindowFocus: true,
  });
}