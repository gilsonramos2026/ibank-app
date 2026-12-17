import { type ComponentProps } from 'react';
import { Link } from 'react-router-dom';
import { formatMoney, groupAccountNumber } from '../../lib/format';
import { BankCard } from '../BankCard';
import { Card } from '../ui';

interface AccountItem {
  id: number;
  type: 'CHECKING' | 'SAVINGS' | string;
  currency: string;
  accountNumber: string;
  balance: number;
}

type BankCardPropsCard = ComponentProps<typeof BankCard>['card'];

interface AccountsOverviewSectionProps {
  accounts: AccountItem[];
  featuredCard?: BankCardPropsCard;
}

export function AccountsOverviewSection({
  accounts,
  featuredCard,
}: AccountsOverviewSectionProps) {
  return (
    <section>
      <div className="mb-3 flex items-center justify-between">
        <h2 className="text-lg font-bold">Minhas contas</h2>
        <Link to="/accounts" className="text-sm font-medium text-brand-700 hover:underline">
          Ver todas
        </Link>
      </div>
      <Card className="divide-y divide-slate-100 !p-2">
        {accounts.map((a) => (
          <div key={a.id} className="flex items-center justify-between px-3 py-3">
            <div>
              <p className="text-sm font-semibold">
                {a.type === 'CHECKING' ? 'Conta corrente' : 'Conta poupança'} · {a.currency}
              </p>
              <p className="font-mono text-xs text-slate-500">
                {groupAccountNumber(a.accountNumber)}
              </p>
            </div>
            <p className="font-bold tabular-nums">{formatMoney(a.balance, a.currency)}</p>
          </div>
        ))}
      </Card>
      {featuredCard && (
        <div className="mt-4">
          <BankCard card={featuredCard} />
        </div>
      )}
    </section>
  );
}