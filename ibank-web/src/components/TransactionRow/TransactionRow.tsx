import type { Transaction } from '../../types/transaction';
import { TransactionRowAmount } from './TransactionRowAmount';
import { TransactionRowIcon } from './TransactionRowIcon';
import { TransactionRowInfo } from './TransactionRowInfo';

interface TransactionRowProps {
  tx: Transaction;
  onClick?: () => void;
}

export function TransactionRow({ tx, onClick }: TransactionRowProps) {
  const credit = tx.direction === 'CREDIT';

  const content = (
    <>
      <TransactionRowIcon type={tx.type} credit={credit} />
      <TransactionRowInfo tx={tx} />
      <TransactionRowAmount tx={tx} />
    </>
  );

  const cls = 'flex w-full items-center gap-3 py-3';

  return onClick ? (
    <button
      type="button"
      onClick={onClick}
      className={`${cls} rounded-lg px-2 transition hover:bg-slate-50`}
    >
      {content}
    </button>
  ) : (
    <div className={cls}>{content}</div>
  );
}