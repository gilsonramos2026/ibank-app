import { useState, type ComponentProps } from 'react';
import { useQuery } from '@tanstack/react-query';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import { transactionsApi } from '../../api';
import { errorMessage } from '../../api/client';
import { useAccounts } from '../../hooks';
import { Alert, Button, Card, EmptyState, PageLoading } from '../ui';
import { TransactionRow } from '../ui/TransactionRow';
import { StatementFilters, type StatementFilterState } from './StatementFilters';
import {
  TransactionDetailModal,
  type TransactionDetailData,
} from './TransactionDetailModal';

const PAGE_SIZE = 10;
type RowTx = ComponentProps<typeof TransactionRow>['tx'];

interface PagedTransactionsResponse {
  content: RowTx[];
  totalElements: number;
  page: number;
  totalPages: number;
}

export function StatementTab() {
  const { data: accounts } = useAccounts();
  const [filter, setFilter] = useState<StatementFilterState>({ page: 0, size: PAGE_SIZE });
  const [detail, setDetail] = useState<TransactionDetailData | null>(null);

  const { data, isLoading, error } = useQuery<PagedTransactionsResponse>({
    queryKey: ['transactions', filter],
    queryFn: () => transactionsApi.search(filter as never) as Promise<PagedTransactionsResponse>,
    placeholderData: (prev) => prev,
  });

  const patchFilter = (patch: Partial<StatementFilterState>) =>
    setFilter((f) => ({ ...f, ...patch, page: 0 }));

  const resetFilter = () => setFilter({ page: 0, size: PAGE_SIZE });

  const currentPage = data?.page ?? filter.page ?? 0;
  const totalPages = Math.max(1, data?.totalPages ?? 1);

  return (
    <div className="space-y-4">
      <StatementFilters
        filter={filter}
        accounts={accounts}
        onPatch={patchFilter}
        onReset={resetFilter}
      />

      {isLoading && !data ? (
        <PageLoading />
      ) : error ? (
        <Alert kind="error">{errorMessage(error)}</Alert>
      ) : !data?.content.length ? (
        <Card>
          <EmptyState
            title="Nenhuma transação encontrada"
            text="Ajuste os filtros para ver outros resultados."
          />
        </Card>
      ) : (
        <div className="space-y-3">
          <Card className="divide-y divide-slate-100 !px-3 !py-1">
            {data.content.map((t) => (
              <div
                key={t.id}
                role="button"
                tabIndex={0}
                onClick={() => setDetail(t as unknown as TransactionDetailData)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    setDetail(t as unknown as TransactionDetailData);
                  }
                }}
                className="cursor-pointer"
              >
                <TransactionRow tx={t} />
              </div>
            ))}
          </Card>

          <div className="flex flex-wrap items-center justify-between gap-2 text-sm text-slate-600">
            <span>
              {data.totalElements} transações · página {currentPage + 1} de {totalPages}
            </span>
            <div className="flex items-center gap-2">
              <Button
                type="button"
                variant="secondary"
                disabled={currentPage <= 0}
                onClick={() => setFilter((f) => ({ ...f, page: Math.max(0, (f.page ?? 0) - 1) }))}
              >
                <ChevronLeft className="size-4" />
                Anterior
              </Button>
              <Button
                type="button"
                variant="secondary"
                disabled={currentPage + 1 >= totalPages}
                onClick={() =>
                  setFilter((f) => ({
                    ...f,
                    page: Math.min(totalPages - 1, (f.page ?? 0) + 1),
                  }))
                }
              >
                Próxima
                <ChevronRight className="size-4" />
              </Button>
            </div>
          </div>
        </div>
      )}

      <TransactionDetailModal transaction={detail} onClose={() => setDetail(null)} />
    </div>
  );
}