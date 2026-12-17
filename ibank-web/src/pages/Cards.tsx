import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { CreditCard, Plus } from 'lucide-react';
import { useCards } from '../hooks/useCards';
import { useActiveAccounts, useRefreshMoney } from '../hooks/useAccounts';
import { cardsApi } from '../services/account';
import { Alert, Button, EmptyState, PageHeader, PageLoading } from '../components/ui';
import { errorMessage } from '../api';
import { BankCard } from '../components/BankCard';
import { CardDetailsPanel } from '../components/cards/CardDetailsPanel';
import { IssueCardModal } from '../components/cards/IssueCardModal';
import { RepayInvoiceModal } from '../components/cards/RepayInvoiceModal';
import type { CardBrand, CardType } from '../types';

export default function Cards() {
  const { data: cards, isLoading, error } = useCards();
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [feedback, setFeedback] = useState<{ kind: 'error' | 'success'; text: string } | null>(null);
  const [issueOpen, setIssueOpen] = useState(false);
  const [issue, setIssue] = useState({ accountId: 0, type: 'DEBIT' as CardType, brand: 'VISA' as CardBrand });
  const [repayOpen, setRepayOpen] = useState(false);
  const [repay, setRepay] = useState({ accountId: 0, amount: '' });

  const selected = cards?.find((c) => c.id === selectedId) ?? cards?.[0];
  const ok = (text: string) => { setFeedback({ kind: 'success', text }); return refresh(); };
  const fail = (e: unknown) => setFeedback({ kind: 'error', text: errorMessage(e) });

  const lock = useMutation({
    mutationFn: ({ id, locked }: { id: number; locked: boolean }) => cardsApi.lock(id, locked),
    onSuccess: (c) => ok(c.locked ? 'Cartão bloqueado.' : 'Cartão desbloqueado.'),
    onError: fail,
  });
  const create = useMutation({
    mutationFn: () => cardsApi.issue(issue.accountId || accounts[0].id, issue.type, issue.brand),
    onSuccess: (c) => { setIssueOpen(false); setSelectedId(c.id); return ok('Cartão emitido!'); },
    onError: fail,
  });
  const pay = useMutation({
    mutationFn: () => cardsApi.repay(selected!.id, Number(repay.accountId || sameCurrency[0]?.id), Number(repay.amount)),
    onSuccess: () => { setRepayOpen(false); return ok('Fatura paga com sucesso.'); },
    onError: fail,
  });

  const sameCurrency = accounts.filter((a) => a.currency === selected?.currency);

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
              <BankCard key={c.id} card={c} selected={c.id === selected?.id} onClick={() => setSelectedId(c.id)} />
            ))}
          </div>

          {selected && (
            <CardDetailsPanel
              card={selected}
              locking={lock.isPending}
              onToggleLock={(id, locked) => lock.mutate({ id, locked })}
              onOpenRepay={(card) => {
                setRepay({ accountId: 0, amount: String(card.outstandingBalance) });
                setRepayOpen(true);
              }}
            />
          )}
        </div>
      )}

      <IssueCardModal
        open={issueOpen}
        accounts={accounts}
        form={issue}
        loading={create.isPending}
        onClose={() => setIssueOpen(false)}
        onChange={setIssue}
        onSubmit={(e) => {
          e.preventDefault();
          setFeedback(null);
          create.mutate();
        }}
      />

      <RepayInvoiceModal
        open={repayOpen}
        accounts={sameCurrency}
        form={repay}
        loading={pay.isPending}
        onClose={() => setRepayOpen(false)}
        onChange={setRepay}
        onSubmit={(e) => {
          e.preventDefault();
          setFeedback(null);
          pay.mutate();
        }}
      />
    </>
  );
}