import { useAccounts } from './useAccounts';

/** Contas ativas (as encerradas nao aparecem em seletores de operacao). */
export function useActiveAccounts() {
  const q = useAccounts();
  return { ...q, accounts: (q.data ?? []).filter((a) => a.active) };
}