import type { Deposit as DepositItem } from '../../types'; // ajuste para '../../api/types' se o arquivo estiver lá
import { Card } from '../ui';
import { formatDate, formatMoney } from '../../lib/format';
import { methodLabel } from './deposit.config';

interface RecentDepositsProps {
  deposits: DepositItem[];
}

export function RecentDeposits({ deposits }: RecentDepositsProps) {
  if (!deposits.length) return null;

  return (
    <section className="mt-8" aria-label="Depósitos recentes">
      <h2 className="mb-2 text-sm font-semibold text-slate-500">Depósitos recentes</h2>
      <Card className="!p-0">
        <ul className="divide-y divide-slate-100">
          {deposits.slice(0, 5).map((d) => (
            <li key={d.id} className="flex items-center justify-between gap-3 px-4 py-3 text-sm">
              <span>
                <span className="font-medium">{methodLabel[d.method]}</span>
                <span className="block text-xs text-slate-500">
                  {formatDate(d.createdAt)} · {d.reference}
                </span>
              </span>
              <span className="font-semibold text-emerald-600">+{formatMoney(d.amount, d.currency)}</span>
            </li>
          ))}
        </ul>
      </Card>
    </section>
  );
}