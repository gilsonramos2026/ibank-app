import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { Plus } from 'lucide-react';
import { errorMessage } from '../api/client';
import { CloseSavingsModal } from '../components/savings/CloseSavingsModal';
import { OpenSavingsModal } from '../components/savings/OpenSavingsModal';
import { SavingsList } from '../components/savings/SavingsList';
import { Alert, Button, PageHeader, PageLoading } from '../components/ui';
import { formatMoney } from '../lib/format';
import { useActiveAccounts, useRefreshMoney } from '../hooks';
import type { CloseSavingsResult, Savings } from '../types/savingsStatus';
import { savingsApi } from '../api/savingsApi';

export default function Savings() {
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();
  const rates = useQuery({ queryKey: ['interest-rates'], queryFn: savingsApi.rates });
  const list = useQuery({ queryKey: ['savings'], queryFn: savingsApi.list });

  const [openNew, setOpenNew] = useState(false);
  const [closing, setClosing] = useState<Savings | null>(null);
  const [feedback, setFeedback] = useState<{ kind: 'error' | 'success'; text: string } | null>(null);

  const open = useMutation({
    mutationFn: (payload: { accountId: number; name: string; amount: number; termMonths: number }) =>
      savingsApi.open(payload),
    onSuccess: () => {
      setOpenNew(false);
      setFeedback({ kind: 'success', text: 'Aplicação criada!' });
      return refresh();
    },
    onError: (e) => setFeedback({ kind: 'error', text: errorMessage(e) }),
  });

  const close = useMutation({
    mutationFn: (id: number) => savingsApi.close(id),
    onSuccess: (r: CloseSavingsResult) => {
      setClosing(null);
      setFeedback({
        kind: 'success',
        text: `Resgate de ${formatMoney(r.payout, r.savings.currency)} (juros ${formatMoney(
          r.interest,
          r.savings.currency,
        )})${r.early ? ' — resgate antecipado' : ''}.`,
      });
      return refresh();
    },
    onError: (e) => {
      setClosing(null);
      setFeedback({ kind: 'error', text: errorMessage(e) });
    },
  });

  if (list.isLoading) return <PageLoading />;

  const active = list.data?.filter((s) => s.status === 'ACTIVE') ?? [];
  const closed = list.data?.filter((s) => s.status === 'CLOSED') ?? [];
  const orderedSavings = [...active, ...closed];

  return (
    <>
      <PageHeader
        title="Poupança"
        subtitle="Aplique seu dinheiro por um prazo e ganhe juros."
        action={
          <Button onClick={() => setOpenNew(true)}>
            <Plus className="size-4" /> Nova aplicação
          </Button>
        }
      />
      {feedback && (
        <Alert kind={feedback.kind} className="mb-4">
          {feedback.text}
        </Alert>
      )}
      {list.error && <Alert kind="error">{errorMessage(list.error)}</Alert>}
      <SavingsList
        items={orderedSavings}
        onOpenNew={() => setOpenNew(true)}
        onCloseClick={(s) => setClosing(s)}
      />
      <OpenSavingsModal
        open={openNew}
        onClose={() => setOpenNew(false)}
        accounts={accounts}
        rates={rates.data}
        isSubmitting={open.isPending}
        onSubmit={(payload) => {
          setFeedback(null);
          open.mutate(payload);
        }}
      />
      <CloseSavingsModal
        saving={closing}
        isSubmitting={close.isPending}
        onClose={() => setClosing(null)}
        onConfirm={(id) => close.mutate(id)}
      />
    </>
  );
}