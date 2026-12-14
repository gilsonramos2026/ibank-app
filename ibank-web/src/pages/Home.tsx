import { useQuery } from '@tanstack/react-query';
import { errorMessage } from '../api/client';
import { AccountsOverviewSection } from '../components/home/AccountsOverviewSection';
import { BalanceHero } from '../components/home/BalanceHero';
import { QuickActionsGrid } from '../components/home/QuickActionsGrid';
import { RecentTransactionsSection } from '../components/home/RecentTransactionsSection';
import { Alert, PageLoading } from '../components/ui';
import { reportsApi } from '../api/dasnboard';

export default function Home() {
  const { data, isLoading, error } = useQuery({
    queryKey: ['dashboard'],
    queryFn: reportsApi.dashboard,
  });

  if (isLoading) return <PageLoading />;
  if (error || !data) return <Alert kind="error">{errorMessage(error)}</Alert>;

  const featuredCard = data.cards.find((c) => !c.locked) ?? data.cards[0];

  return (
    <div className="space-y-8">
      <BalanceHero
        userName={data.userName}
        baseCurrency={data.baseCurrency}
        totalBalance={data.totalBalance}
        monthIncome={data.monthIncome}
        monthExpense={data.monthExpense}
      />
      <QuickActionsGrid />
      <div className="grid gap-6 lg:grid-cols-2">
        <AccountsOverviewSection accounts={data.accounts} featuredCard={featuredCard} />
        <RecentTransactionsSection transactions={data.recentTransactions} />
      </div>
    </div>
  );
}