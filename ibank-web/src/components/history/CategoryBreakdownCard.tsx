import { categoryColor, categoryLabel } from '../../lib';
import { formatMoney, formatNumber } from '../../lib/format';
import { Card } from '../ui';

type CategoryColorKey = keyof typeof categoryColor;
type CategoryLabelKey = keyof typeof categoryLabel;

export interface CategoryShareItem {
  category: CategoryColorKey | CategoryLabelKey | string;
  amount: number;
  percentage: number;
}

interface CategoryBreakdownCardProps {
  categories: CategoryShareItem[];
  baseCurrency: string;
}

export function CategoryBreakdownCard({
  categories,
  baseCurrency,
}: CategoryBreakdownCardProps) {
  return (
    <Card className="space-y-4">
      <h2 className="text-base font-bold text-slate-900">Gastos por categoria</h2>

      {categories.length === 0 ? (
        <p className="text-sm text-slate-500">Sem gastos no período.</p>
      ) : (
        <ul className="space-y-3">
          {categories.map((c) => {
            const barColor =
              categoryColor[c.category as CategoryColorKey] ?? 'bg-brand-600';
            const labelText =
              categoryLabel[c.category as CategoryLabelKey] ?? String(c.category);

            return (
              <li key={String(c.category)} className="space-y-1">
                <div className="flex items-center justify-between text-sm">
                  <span className="font-medium text-slate-800">{labelText}</span>
                  <span className="tabular-nums text-slate-600">
                    {formatMoney(c.amount, baseCurrency)} · {formatNumber(c.percentage, 1)}%
                  </span>
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    className={`h-full rounded-full ${barColor}`}
                    style={{ width: `${Math.min(100, Math.max(0, c.percentage))}%` }}
                  />
                </div>
              </li>
            );
          })}
        </ul>
      )}
    </Card>
  );
}