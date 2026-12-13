import { ArrowLeftRight } from 'lucide-react';
import type { TransactionType } from '../../types/transaction';
import { transactionIcons } from './transactionIcons';

interface TransactionRowIconProps {
  type: TransactionType;
  credit: boolean;
}

export function TransactionRowIcon({ type, credit }: TransactionRowIconProps) {
  const Icon = transactionIcons[type] ?? ArrowLeftRight;

  return (
    <div
      className={`flex size-10 shrink-0 items-center justify-center rounded-full ${
        credit ? 'bg-emerald-50 text-emerald-600' : 'bg-rose-50 text-rose-600'
      }`}
    >
      <Icon className="size-5" aria-hidden />
    </div>
  );
}