import { Card } from '../ui';
import { formatMoney, formatNumber } from '../../lib/format';
import { termLabel } from '../../lib/labels';

export interface SavingsRate {
  id: number | string;
  termMonths: number;
  annualRate: number;
  minAmount: number;
}

interface InterestRatesTableProps {
  rates?: SavingsRate[];
}

export function InterestRatesTable({ rates }: InterestRatesTableProps) {
  return (
    <Card className="overflow-x-auto !p-0">
      <table className="w-full text-sm">
        <caption className="sr-only">Taxas de juros por prazo</caption>
        <thead className="bg-slate-50 text-left text-xs uppercase text-slate-500">
          <tr>
            <th className="px-4 py-3">Prazo</th>
            <th className="px-4 py-3 text-right">Taxa ao ano</th>
            <th className="px-4 py-3 text-right">Mínimo</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {rates?.map((r) => (
            <tr key={r.id}>
              <td className="px-4 py-3 font-medium">{termLabel(r.termMonths)}</td>
              <td className="px-4 py-3 text-right font-bold text-emerald-600 tabular-nums">
                {formatNumber(r.annualRate)}%
              </td>
              <td className="px-4 py-3 text-right tabular-nums">{formatMoney(r.minAmount, 'USD')}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </Card>
  );
}