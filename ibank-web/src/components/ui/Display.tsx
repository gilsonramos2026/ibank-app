import type { HTMLAttributes, ReactNode } from 'react';
import { cn, formatMoney } from '../../lib/format';
import type { Direction } from './Amount';


export function Card({
  className,
  children,
  ...rest
}: { className?: string; children: ReactNode } & HTMLAttributes<HTMLDivElement>) {
  return (
    <div className={cn('rounded-2xl bg-white p-5 shadow-sm ring-1 ring-slate-100', className)} {...rest}>
      {children}
    </div>
  );
}

export function PageHeader({
  title,
  subtitle,
  action,
}: {
  title: string;
  subtitle?: string;
  action?: ReactNode;
}) {
  return (
    <div className="mb-6 flex flex-wrap items-start justify-between gap-3">
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-slate-900">{title}</h1>
        {subtitle && <p className="mt-1 text-sm text-slate-500">{subtitle}</p>}
      </div>
      {action}
    </div>
  );
}

export function Tabs<T extends string>({
  tabs,
  value,
  onChange,
}: {
  tabs: { value: T; label: string }[];
  value: T;
  onChange: (v: T) => void;
}) {
  return (
    <div role="tablist" className="inline-flex rounded-xl bg-slate-100 p-1">
      {tabs.map((t) => (
        <button
          key={t.value}
          role="tab"
          type="button"
          aria-selected={value === t.value}
          onClick={() => onChange(t.value)}
          className={cn(
            'rounded-lg px-4 py-2 text-sm font-medium transition',
            value === t.value ? 'bg-white text-brand-700 shadow-sm' : 'text-slate-500 hover:text-slate-800',
          )}
        >
          {t.label}
        </button>
      ))}
    </div>
  );
}

/** Valor monetario colorido: verde para credito, vermelho para debito. */
export function Amount({
  value,
  currency,
  direction,
  className,
}: {
  value: number;
  currency: string;
  direction?: Direction;
  className?: string;
}) {
  const sign = direction === 'CREDIT' ? '+' : direction === 'DEBIT' ? '−' : '';

  return (
    <span
      className={cn(
        'tabular-nums font-semibold',
        direction === 'CREDIT' && 'text-emerald-600',
        direction === 'DEBIT' && 'text-rose-600',
        className,
      )}
    >
      {sign}
      {formatMoney(value, currency)}
    </span>
  );
}

/** Linha "rotulo ........ valor" usada em resumos e comprovantes. */
export function DetailRow({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div className="flex items-start justify-between gap-4 py-2.5 text-sm">
      <dt className="text-slate-500">{label}</dt>
      <dd className="text-right font-medium text-slate-900">{children}</dd>
    </div>
  );
}