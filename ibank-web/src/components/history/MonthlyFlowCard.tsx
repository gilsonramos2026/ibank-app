import { formatMoney, formatMonth } from '../../lib/format';
import { Card } from '../ui';

export interface MonthlyPointItem {
  month: string;
  income: number;
  expense: number;
}

interface MonthlyFlowCardProps {
  months: MonthlyPointItem[];
  baseCurrency: string;
}

export function MonthlyFlowCard({ months, baseCurrency }: MonthlyFlowCardProps) {
  const max = Math.max(1, ...months.flatMap((m) => [m.income, m.expense]));

  return (
    <Card className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h2 className="text-base font-bold text-slate-900">Entradas × saídas por mês</h2>
        <div className="flex items-center gap-4 text-xs text-slate-600">
          <span className="flex items-center gap-1.5">
            <span className="size-2.5 rounded-full bg-emerald-500" />
            Entradas
          </span>
          <span className="flex items-center gap-1.5">
            <span className="size-2.5 rounded-full bg-rose-500" />
            Saídas
          </span>
        </div>
      </div>

      <div className="space-y-3">
        {months.map((m) => {
          const incomePct = Math.min(100, (m.income / max) * 100);
          const expensePct = Math.min(100, (m.expense / max) * 100);

          return (
            <div key={m.month} className="space-y-1">
              <div className="flex items-center justify-between text-xs">
                <span className="font-medium text-slate-700">{formatMonth(m.month)}</span>
                <span className="tabular-nums text-slate-500">
                  +{formatMoney(m.income, baseCurrency)} / -{formatMoney(m.expense, baseCurrency)}
                </span>
              </div>
              <div className="space-y-1">
                <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className="h-full rounded-full bg-emerald-500"
                    style={{ width: `${incomePct}%` }}
                  />
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className="h-full rounded-full bg-rose-500"
                    style={{ width: `${expensePct}%` }}
                  />
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </Card>
  );
}