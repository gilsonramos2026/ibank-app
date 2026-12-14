import { formatNumber } from '../../lib/format';
import { Card } from '../ui';

export interface FxRate {
  currencyCode: string;
  currencyName: string;
  flag: string;
  buy: number;
  sell: number;
  usdRate: number;
}

interface FxRatesTableProps {
  rates?: FxRate[];
}

export function FxRatesTable({ rates }: FxRatesTableProps) {
  return (
    <Card className="overflow-x-auto !p-0">
      <table className="w-full text-sm">
        <caption className="sr-only">Cotações em relação ao dólar</caption>
        <thead className="bg-slate-50 text-left text-xs uppercase text-slate-500">
          <tr>
            <th className="px-4 py-3">Moeda</th>
            <th className="px-4 py-3 text-right">Compra</th>
            <th className="px-4 py-3 text-right">Venda</th>
            <th className="px-4 py-3 text-right">1 USD =</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {rates?.map((r) => (
            <tr key={r.currencyCode}>
              <td className="px-4 py-3">
                <span className="mr-2 text-lg">{r.flag}</span>
                <strong>{r.currencyCode}</strong>{' '}
                <span className="text-slate-500">{r.currencyName}</span>
              </td>
              <td className="px-4 py-3 text-right tabular-nums">{formatNumber(r.buy, 4)}</td>
              <td className="px-4 py-3 text-right tabular-nums">{formatNumber(r.sell, 4)}</td>
              <td className="px-4 py-3 text-right tabular-nums text-slate-500">
                {formatNumber(r.usdRate, 4)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </Card>
  );
}