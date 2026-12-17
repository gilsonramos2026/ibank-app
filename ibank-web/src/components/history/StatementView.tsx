import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { ChevronLeft, ChevronRight, Receipt } from 'lucide-react';
import type { Transaction, TransactionFilter } from '../../types';
import { Alert, Button, Card, EmptyState, PageLoading } from '../ui';
import { PAGE_SIZE } from './history.constants';
import { StatementFiltersCard } from './StatementFiltersCard';
import { TransactionDetailModal } from './TransactionDetailModal';
import { useAccounts } from '../../hooks/useAccounts';
import { transactionsApi } from '../../services/account';
import { errorMessage } from '../../api';
import { TransactionRow } from '../TransactionRow';

export function StatementView() {
  const { data: accounts } = useAccounts();
  const [filter, setFilter] = useState<TransactionFilter>({ page: 0, size: PAGE_SIZE });
  const [q, setQ] = useState('');
  const [detail, setDetail] = useState<Transaction | null>(null);

  const { data, isLoading, error } = useQuery({
    queryKey: ['transactions', filter],
    queryFn: () => transactionsApi.search(filter),
    placeholderData: (prev) => prev,
  });

  const patchFilter = (patch: Partial<TransactionFilter>) =>
    setFilter((f) => ({ ...f, ...patch, page: 0 }));

  const clearFilters = () => {
    setQ('');
    setFilter({ page: 0, size: PAGE_SIZE });
  };

  return (
    <>
      <StatementFiltersCard
        accounts={accounts}
        filter={filter}
        q={q}
        onQChange={setQ}
        onPatchFilter={patchFilter}
        onClearFilters={clearFilters}
        onSubmit={(e) => {
          e.preventDefault();
          patchFilter({ q });
        }}
      />

      {isLoading ? (
        <PageLoading />
      ) : error ? (
        <Alert kind="error">{errorMessage(error)}</Alert>
      ) : !data?.content.length ? (
        <EmptyState
          icon={<Receipt />}
          title="Nenhuma transação encontrada"
          text="Ajuste os filtros para ver outros resultados."
        />
      ) : (
        <>
          <Card className="divide-y divide-slate-100 !px-2 !py-1">
            {data.content.map((t) => (
              <TransactionRow key={t.id} tx={t} onClick={() => setDetail(t)} />
            ))}
          </Card>
          <div className="mt-4 flex items-center justify-between text-sm text-slate-500">
            <span>
              {data.totalElements} transações · página {data.page + 1} de{' '}
              {Math.max(1, data.totalPages)}
            </span>
            <div className="flex gap-2">
              <Button
                variant="secondary"
                className="!px-3 !py-2"
                aria-label="Página anterior"
                disabled={data.page === 0}
                onClick={() => setFilter((f) => ({ ...f, page: (f.page ?? 0) - 1 }))}
              >
                <ChevronLeft className="size-4" />
              </Button>
              <Button
                variant="secondary"
                className="!px-3 !py-2"
                aria-label="Próxima página"
                disabled={data.last}
                onClick={() => setFilter((f) => ({ ...f, page: (f.page ?? 0) + 1 }))}
              >
                <ChevronRight className="size-4" />
              </Button>
            </div>
          </div>
        </>
      )}

      <TransactionDetailModal detail={detail} onClose={() => setDetail(null)} />
    </>
  );
}