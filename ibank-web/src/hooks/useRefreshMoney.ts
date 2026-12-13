import { useQueryClient } from '@tanstack/react-query';

/** Depois de qualquer operacao que mexe em saldo, invalida tudo que depende dele. */
export function useRefreshMoney() {
  const qc = useQueryClient();
  return () =>
    Promise.all(
      [
        'accounts',
        'cards',
        'dashboard',
        'transactions',
        'report',
        'savings',
        'withdrawals',
        'unread',
        'messages',
      ].map((key) => qc.invalidateQueries({ queryKey: [key] })),
    );
}