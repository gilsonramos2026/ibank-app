import { useState, type ComponentProps } from 'react';
import { useQuery } from '@tanstack/react-query';
import { errorMessage } from '../../api/client';
import { formatMoney } from '../../lib/format';
import { Alert, Card, PageLoading, Select } from '../ui';
import {
  CategoryBreakdownCard,
  type CategoryShareItem,
} from './CategoryBreakdownCard';
import { MonthlyFlowCard, type MonthlyPointItem } from './MonthlyFlowCard';
import { reportsApi } from '../../api/dasnboard';

type SelectChangeEvent = Parameters<NonNullable<ComponentProps<'select'>['onChange']>>[0];

interface ReportData {
  baseCurrency: string;
  totalIncome: number;
  totalExpense: number;
  months: MonthlyPointItem[];
  categories: CategoryShareItem[];
}

export function ReportTab() {
  const [months, setMonths] = useState(6);

  const { data, isLoading, error } = useQuery<ReportData>({
    queryKey: ['report', months],
    queryFn: () => reportsApi.report(months) as Promise<ReportData>,
  });

  if (isLoading) return <PageLoading />;
  if (error || !data) return <Alert kind="error">{errorMessage(error)}</Alert>;

  return (
    <div className="space-y-4">
      <div className="grid gap-4 sm:grid-cols-3">
        <Card>
          <p className="text-xs font-medium uppercase text-slate-500">Entradas</p>
          <p className="mt-1 text-xl font-bold tabular-nums text-emerald-600">
            {formatMoney(data.totalIncome, data.baseCurrency)}
          </p>
        </Card>

        <Card>
          <p className="text-xs font-medium uppercase text-slate-500">Saídas</p>
          <p className="mt-1 text-xl font-bold tabular-nums text-rose-600">
            {formatMoney(data.totalExpense, data.baseCurrency)}
          </p>
        </Card>

        <Card className="flex flex-col justify-center">
          <label htmlFor="report-period" className="mb-1 text-xs font-medium text-slate-500">
            Período
          </label>
          <Select
            id="report-period"
            value={String(months)}
            onChange={(e: SelectChangeEvent) => setMonths(Number(e.target.value))}
          >
            <option value="3">Últimos 3 meses</option>
            <option value="6">Últimos 6 meses</option>
            <option value="12">Últimos 12 meses</option>
          </Select>
        </Card>
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        <MonthlyFlowCard months={data.months} baseCurrency={data.baseCurrency} />
        <CategoryBreakdownCard
          categories={data.categories}
          baseCurrency={data.baseCurrency}
        />
      </div>
    </div>
  );
}