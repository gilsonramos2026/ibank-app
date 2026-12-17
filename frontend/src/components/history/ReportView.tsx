import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Card, PageLoading, Select } from '../ui';
import { formatMoney, formatMonth, formatNumber } from '../../lib/format';
import { categoryColor, categoryLabel } from '../../lib/labels';
import { reportsApi } from '../../services/dashboard';
import { errorMessage } from '../../api';

export function ReportView() {
  const [months, setMonths] = useState(6);
  const { data, isLoading, error } = useQuery({
    queryKey: ['report', months],
    queryFn: () => reportsApi.report(months),
  });

  if (isLoading) return <PageLoading />;
  if (error || !data) return <Alert kind="error">{errorMessage(error)}</Alert>;

  const max = Math.max(1, ...data.months.flatMap((m) => [m.income, m.expense]));

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex gap-6">
          <div>
            <p className="text-xs text-slate-500">Entradas</p>
            <p className="text-xl font-bold tabular-nums text-emerald-600">
              {formatMoney(data.totalIncome, data.baseCurrency)}
            </p>
          </div>
          <div>
            <p className="text-xs text-slate-500">Saídas</p>
            <p className="text-xl font-bold tabular-nums text-rose-600">
              {formatMoney(data.totalExpense, data.baseCurrency)}
            </p>
          </div>
        </div>
        <Select
          aria-label="Período"
          value={months}
          onChange={(e) => setMonths(Number(e.target.value))}
        >
          <option value={3}>Últimos 3 meses</option>
          <option value={6}>Últimos 6 meses</option>
          <option value={12}>Últimos 12 meses</option>
        </Select>
      </div>

      <Card>
        <h2 className="mb-4 font-bold">Entradas × saídas por mês</h2>
        <div
          className="flex h-48 items-end gap-3"
          role="img"
          aria-label="Gráfico de barras de entradas e saídas por mês"
        >
          {data.months.map((m) => (
            <div key={m.month} className="flex flex-1 flex-col items-center gap-2">
              <div className="flex h-40 w-full items-end justify-center gap-1">
                <div
                  className="w-1/2 max-w-6 rounded-t bg-emerald-500"
                  style={{ height: `${(m.income / max) * 100}%` }}
                  title={`Entradas ${formatMoney(m.income, data.baseCurrency)}`}
                />
                <div
                  className="w-1/2 max-w-6 rounded-t bg-rose-500"
                  style={{ height: `${(m.expense / max) * 100}%` }}
                  title={`Saídas ${formatMoney(m.expense, data.baseCurrency)}`}
                />
              </div>
              <span className="text-xs text-slate-500">{formatMonth(m.month)}</span>
            </div>
          ))}
        </div>
        <div className="mt-3 flex gap-4 text-xs text-slate-500">
          <span className="flex items-center gap-1.5">
            <i className="size-2.5 rounded-sm bg-emerald-500" /> Entradas
          </span>
          <span className="flex items-center gap-1.5">
            <i className="size-2.5 rounded-sm bg-rose-500" /> Saídas
          </span>
        </div>
      </Card>

      <Card>
        <h2 className="mb-4 font-bold">Gastos por categoria</h2>
        {!data.categories.length ? (
          <p className="text-sm text-slate-500">Sem gastos no período.</p>
        ) : (
          <ul className="space-y-3">
            {data.categories.map((c) => (
              <li key={c.category}>
                <div className="mb-1 flex justify-between text-sm">
                  <span>{categoryLabel[c.category]}</span>
                  <span className="tabular-nums text-slate-600">
                    {formatMoney(c.amount, data.baseCurrency)} · {formatNumber(c.percentage, 1)}%
                  </span>
                </div>
                <div className="h-2 overflow-hidden rounded-full bg-slate-100">
                  <div
                    className={`h-full rounded-full ${categoryColor[c.category]}`}
                    style={{ width: `${c.percentage}%` }}
                  />
                </div>
              </li>
            ))}
          </ul>
        )}
      </Card>
    </div>
  );
}