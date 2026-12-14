import { useQuery } from '@tanstack/react-query';
import { cardsApi } from '../api';

export const useCards = () =>
  useQuery({ queryKey: ['cards'], queryFn: cardsApi.list });