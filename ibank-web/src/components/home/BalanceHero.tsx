import { ArrowDownLeft, ArrowUpRight } from 'lucide-react';
import { formatMoney } from '../../lib/format';

interface BalanceHeroProps {
  userName: string;
  baseCurrency: string;
  totalBalance: number;
  monthIncome: number;
  monthExpense: number;
}

export function BalanceHero({
  userName,
  baseCurrency,
  totalBalance,
  monthIncome,
  monthExpense,
}: BalanceHeroProps) {
  const firstName = userName.split(' ')[0];

  return (
    <section className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-brand-700 to-brand-950 p-6 text-white shadow-lg sm:p-8">
      <div className="absolute -right-12 -top-12 size-56 rounded-full bg-white/10" />
      <p className="relative text-sm text-brand-200">Olá, {firstName} 👋</p>
      <p className="relative mt-4 text-sm text-brand-200">Saldo total ({baseCurrency})</p>
      <p className="relative text-4xl font-extrabold tabular-nums tracking-tight">
        {formatMoney(totalBalance, baseCurrency)}
      </p>
      <div className="relative mt-6 grid grid-cols-2 gap-3">
        <div className="rounded-2xl bg-white/10 p-3">
          <p className="flex items-center gap-1 text-xs text-brand-200">
            <ArrowDownLeft className="size-3.5" /> Entradas no mês
          </p>
          <p className="mt-1 font-bold tabular-nums">{formatMoney(monthIncome, baseCurrency)}</p>
        </div>
        <div className="rounded-2xl bg-white/10 p-3">
          <p className="flex items-center gap-1 text-xs text-brand-200">
            <ArrowUpRight className="size-3.5" /> Saídas no mês
          </p>
          <p className="mt-1 font-bold tabular-nums">{formatMoney(monthExpense, baseCurrency)}</p>
        </div>
      </div>
    </section>
  );
}