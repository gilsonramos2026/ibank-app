import type { Transaction } from '../../types/transaction';
import { formatDateTime } from '../../lib/format';
import { txTypeLabel } from '../../lib/txTypeLabel';

interface TransactionRowInfoProps {
  tx: Transaction;
}

export function TransactionRowInfo({ tx }: TransactionRowInfoProps) {
  return (
    <div className="min-w-0 flex-1 text-left">
      <p className="truncate text-sm font-semibold text-slate-900">
        {tx.description || txTypeLabel[tx.type]}
      </p>
      <p className="truncate text-xs text-slate-500">
        {tx.counterpartName ? `${tx.counterpartName} · ` : ''}
        {formatDateTime(tx.createdAt)}
      </p>
    </div>
  );
}