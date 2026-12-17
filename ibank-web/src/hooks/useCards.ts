import { useQuery } from '@tanstack/react-query';
import { cardsApi } from '../services/account';


export const useCards = () => useQuery({ queryKey: ['cards'], queryFn: cardsApi.list });