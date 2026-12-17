import { Link } from 'react-router-dom';
import { Card, EmptyState } from '../../components/ui';
import type { Transaction } from '../../types';
import { TransactionRow } from '../TransactionRow';

interface RecentTransactionsProps {
  transactions: Transaction[];
}

export function RecentTransactions({ transactions }: RecentTransactionsProps) {
  return (
    <section>
      <div className="mb-3 flex items-center justify-between">
        <h2 className="text-lg font-bold">Últimas transações</h2>
        <Link to="/history" className="text-sm font-medium text-brand-700 hover:underline">
          Extrato
        </Link>
      </div>
      <Card className="divide-y divide-slate-100 !px-3 !py-1">
        {transactions.length === 0 ? (
          <EmptyState title="Nenhuma transação ainda" text="Suas movimentações aparecerão aqui." />
        ) : (
          transactions.map((t) => <TransactionRow key={t.id} tx={t} />)
        )}
      </Card>
    </section>
  );
}