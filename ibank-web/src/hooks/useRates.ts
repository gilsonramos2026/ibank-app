import { useQuery } from '@tanstack/react-query';
import { ratesApi } from '../api';
import type { Rate } from '../types/exchange';

export function useRates() {
  return useQuery<Rate[]>({
    queryKey: ['rates'],
    queryFn: ratesApi.list,
    refetchInterval: 30_000,
    refetchOnWindowFocus: true,
  });
}