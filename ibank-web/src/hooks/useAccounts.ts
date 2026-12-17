import { useQuery, useQueryClient } from '@tanstack/react-query';
import { accountsApi } from '../services/account';


export const useAccounts = () => useQuery({ queryKey: ['accounts'], queryFn: accountsApi.list });

/** Contas ativas (as encerradas nao aparecem em seletores de operacao). */
export function useActiveAccounts() {
  const q = useAccounts();
  return { ...q, accounts: (q.data ?? []).filter((a) => a.active) };
}

/** Depois de qualquer operacao que mexe em saldo, invalida tudo que depende dele. */
export function useRefreshMoney() {
  const qc = useQueryClient();
  return () =>
    Promise.all(
      ['accounts', 'cards', 'dashboard', 'transactions', 'report', 'savings', 'withdrawals', 'unread', 'messages'].map((key) =>
        qc.invalidateQueries({ queryKey: [key] }),
      ),
    );
}