import type { Transaction } from '../../types/transaction';
import { Amount } from '../ui';

interface TransactionRowAmountProps {
  tx: Transaction;
}

export function TransactionRowAmount({ tx }: TransactionRowAmountProps) {
  return (
    <div className="text-right">
      <Amount
        value={tx.amount}
        currency={tx.currency}
        direction={tx.direction}
        className="text-sm"
      />
      {tx.fee > 0 && <p className="text-xs text-slate-400">taxa {tx.fee.toFixed(2)}</p>}
    </div>
  );
}