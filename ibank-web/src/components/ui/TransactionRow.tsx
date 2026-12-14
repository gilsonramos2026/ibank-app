import {
  ArrowDownLeft, ArrowLeftRight, ArrowUpRight, Banknote, CreditCard, PiggyBank, Receipt, ShoppingBag, Smartphone,
  type LucideIcon,
} from 'lucide-react';
import { formatDateTime } from '../../lib/format';
import { Amount } from './index';
import type { Transaction, TransactionType } from '../../types';
import { txTypeLabel } from '../../lib';

const icons: Record<TransactionType, LucideIcon> = {
  TRANSFER_OUT: ArrowUpRight,
  TRANSFER_IN: ArrowDownLeft,
  DEPOSIT: ArrowDownLeft,
  WITHDRAWAL: Banknote,
  EXCHANGE_OUT: ArrowLeftRight,
  EXCHANGE_IN: ArrowLeftRight,
  MOBILE_TOPUP: Smartphone,
  BILL_PAYMENT: Receipt,
  CARD_REPAYMENT: CreditCard,
  CARD_PURCHASE: ShoppingBag,
  SAVINGS_DEPOSIT: PiggyBank,
  SAVINGS_WITHDRAWAL: PiggyBank,
};

export function TransactionRow({ tx, onClick }: { tx: Transaction; onClick?: () => void }) {
  const Icon = icons[tx.type] ?? ArrowLeftRight;
  const credit = tx.direction === 'CREDIT';
  const content = (
    <>
      <div className={`flex size-10 shrink-0 items-center justify-center rounded-full ${credit ? 'bg-emerald-50 text-emerald-600' : 'bg-rose-50 text-rose-600'}`}>
        <Icon className="size-5" aria-hidden />
      </div>
      <div className="min-w-0 flex-1 text-left">
        <p className="truncate text-sm font-semibold text-slate-900">{tx.description || txTypeLabel[tx.type]}</p>
        <p className="truncate text-xs text-slate-500">
          {tx.counterpartName ? `${tx.counterpartName} · ` : ''}
          {formatDateTime(tx.createdAt)}
        </p>
      </div>
      <div className="text-right">
        <Amount value={tx.amount} currency={tx.currency} direction={tx.direction} className="text-sm" />
        {tx.fee > 0 && <p className="text-xs text-slate-400">taxa {tx.fee.toFixed(2)}</p>}
      </div>
    </>
  );
  const cls = 'flex w-full items-center gap-3 py-3';
  return onClick ? (
    <button type="button" onClick={onClick} className={`${cls} rounded-lg px-2 transition hover:bg-slate-50`}>
      {content}
    </button>
  ) : (
    <div className={cls}>{content}</div>
  );
}