import { useQuery } from '@tanstack/react-query';
import { reportsApi } from '../services/dashboard';
import { Alert, PageLoading } from '../components/ui';
import { errorMessage } from '../api';
import { AccountsOverview, BalanceHero, QuickActionsGrid, RecentTransactions } from '../components/home';


export default function Home() {
  const { data, isLoading, error } = useQuery({
    queryKey: ['dashboard'],
    queryFn: reportsApi.dashboard,
  });

  if (isLoading) return <PageLoading />;
  if (error || !data) return <Alert kind="error">{errorMessage(error)}</Alert>;

  const card = data.cards.find((c) => !c.locked) ?? data.cards[0];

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
        <AccountsOverview accounts={data.accounts} featuredCard={card} />
        <RecentTransactions transactions={data.recentTransactions} />
      </div>
    </div>
  );
}