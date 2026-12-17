import { cn, formatMoney } from '../../lib/format';
import type { Direction } from '../../types';

/** Valor monetario colorido: verde para credito, vermelho para debito. */
export function Amount({ value, currency, direction, className }: { value: number; currency: string; direction?: Direction; className?: string }) {
  const sign = direction === 'CREDIT' ? '+' : direction === 'DEBIT' ? '−' : '';
  return (
    <span className={cn('tabular-nums font-semibold', direction === 'CREDIT' && 'text-emerald-600', direction === 'DEBIT' && 'text-rose-600', className)}>
      {sign}
      {formatMoney(value, currency)}
    </span>
  );
}