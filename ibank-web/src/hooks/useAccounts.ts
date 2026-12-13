import { useQuery } from '@tanstack/react-query';
import { accountsApi } from '../api';

export const useAccounts = () =>
  useQuery({ queryKey: ['accounts'], queryFn: accountsApi.list });