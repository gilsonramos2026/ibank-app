import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { CreditCard, Plus } from 'lucide-react';
import { cardsApi } from '../api';
import { errorMessage } from '../api/client';
import { BankCard } from '../components/BankCard';
import { CardDetails } from '../components/cards/CardDetails';
import { RepayCardModal } from '../components/cards/RepayCardModal';
import { Alert, Button, EmptyState, PageHeader, PageLoading } from '../components/ui';
import { useActiveAccounts, useCards, useRefreshMoney } from '../hooks';
import { IssueCardModal } from '../components/cards/IssueCardModal';

interface FeedbackState {
  kind: 'error' | 'success';
  text: string;
}

export default function Cards() {
  const { data: cards, isLoading, error } = useCards();
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();

  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [feedback, setFeedback] = useState<FeedbackState | null>(null);
  const [issueOpen, setIssueOpen] = useState(false);
  const [repayOpen, setRepayOpen] = useState(false);

  const selected = cards?.find((c) => c.id === selectedId) ?? cards?.[0];
  const sameCurrency = accounts.filter((a) => a.currency === selected?.currency);

  const ok = (text: string) => {
    setFeedback({ kind: 'success', text });
    return refresh();
  };

  const fail = (e: unknown) => {
    setFeedback({ kind: 'error', text: errorMessage(e) });
  };

  const lock = useMutation({
    mutationFn: ({ id, locked }: { id: number; locked: boolean }) =>
      cardsApi.lock(id, locked),
    onSuccess: (c) => ok(c.locked ? 'Cartão bloqueado.' : 'Cartão desbloqueado.'),
    onError: fail,
  });

  const create = useMutation({
    mutationFn: (payload: {
      accountId: number;
      type: 'DEBIT' | 'CREDIT';
      brand: 'VISA' | 'MASTERCARD';
    }) => cardsApi.issue(payload.accountId, payload.type, payload.brand),
    onSuccess: (c) => {
      setIssueOpen(false);
      setSelectedId(c.id);
      return ok('Cartão emitido!');
    },
    onError: fail,
  });

  const pay = useMutation({
    mutationFn: (payload: { accountId: number; amount: number }) =>
      cardsApi.repay(selected!.id, payload.accountId, payload.amount),
    onSuccess: () => {
      setRepayOpen(false);
      return ok('Fatura paga com sucesso.');
    },
    onError: fail,
  });

  if (isLoading) return <PageLoading />;
  if (error) return <Alert kind="error">{errorMessage(error)}</Alert>;

  return (
    <>
      <PageHeader
        title="Cartões"
        subtitle="Bloqueie, emita e pague a fatura quando quiser."
        action={
          <Button onClick={() => setIssueOpen(true)}>
            <Plus className="size-4" /> Novo cartão
          </Button>
        }
      />

      {feedback && (
        <Alert kind={feedback.kind} className="mb-4">
          {feedback.text}
        </Alert>
      )}

      {!cards?.length ? (
        <EmptyState
          icon={<CreditCard />}
          title="Nenhum cartão"
          action={<Button onClick={() => setIssueOpen(true)}>Solicitar cartão</Button>}
        />
      ) : (
        <div className="grid gap-8 lg:grid-cols-[minmax(0,24rem)_1fr]">
          <div className="space-y-4">
            {cards.map((c) => (
              <BankCard
                key={c.id}
                card={c}
                selected={c.id === selected?.id}
                onClick={() => setSelectedId(c.id)}
              />
            ))}
          </div>

          {selected && (
            <CardDetails
              card={selected}
              locking={lock.isPending}
              onToggleLock={() =>
                lock.mutate({ id: selected.id, locked: !selected.locked })
              }
              onOpenRepay={() => setRepayOpen(true)}
            />
          )}
        </div>
      )}

      <IssueCardModal
        open={issueOpen}
        onClose={() => setIssueOpen(false)}
        accounts={accounts}
        loading={create.isPending}
        onSubmit={(payload) => {
          setFeedback(null);
          create.mutate(payload);
        }}
      />

      <RepayCardModal
        key={`${selected?.id ?? 'none'}-${selected?.outstandingBalance ?? 0}-${repayOpen}`}
        open={repayOpen}
        onClose={() => setRepayOpen(false)}
        accounts={sameCurrency}
        defaultAmount={String(selected?.outstandingBalance ?? '')}
        loading={pay.isPending}
        onSubmit={(payload) => {
          setFeedback(null);
          pay.mutate(payload);
        }}
      />
    </>
  );
}