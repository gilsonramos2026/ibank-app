import { useQuery } from '@tanstack/react-query';
import { ratesApi } from '../api';

export function useRates() {
  return useQuery({
    queryKey: ['rates'],
    queryFn: ratesApi.list,
  });
}