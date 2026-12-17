import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { PiggyBank, Plus } from 'lucide-react';
import type { CloseSavingsResult, Savings as SavingsDto } from '../types';
import { useActiveAccounts, useRefreshMoney } from '../hooks/useAccounts';
import { savingsApi } from '../services/savings';
import { errorMessage } from '../api';
import { formatMoney } from '../lib/format';
import { Alert, Button, EmptyState, PageHeader, PageLoading } from '../components/ui';
import { SavingsCard } from '../components/savings/SavingsCard';
import { NewSavingsModal } from '../components/savings/NewSavingsModal';
import { CloseSavingsModal } from '../components/savings/CloseSavingsModal';


export default function Savings() {
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();
  const rates = useQuery({ queryKey: ['interest-rates'], queryFn: savingsApi.rates });
  const list = useQuery({ queryKey: ['savings'], queryFn: savingsApi.list });

  const [openNew, setOpenNew] = useState(false);
  const [name, setName] = useState('');
  const [amount, setAmount] = useState('');
  const [term, setTerm] = useState(0);
  const [accountId, setAccountId] = useState(0);
  const [closing, setClosing] = useState<SavingsDto | null>(null);
  const [feedback, setFeedback] = useState<{ kind: 'error' | 'success'; text: string } | null>(null);

  const rate = rates.data?.find((r) => r.termMonths === term) ?? rates.data?.find((r) => r.termMonths > 0);
  const account = accounts.find((a) => a.id === accountId) ?? accounts[0];
  const projected = rate && Number(amount) > 0 ? (Number(amount) * rate.annualRate * rate.termMonths) / 1200 : 0;

  const open = useMutation({
    mutationFn: () =>
      savingsApi.open({
        accountId: account.id,
        name: name.trim(),
        amount: Number(amount),
        termMonths: rate!.termMonths,
      }),
    onSuccess: () => {
      setOpenNew(false);
      setName('');
      setAmount('');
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
        text: `Resgate de ${formatMoney(r.payout, r.savings.currency)} (juros ${formatMoney(r.interest, r.savings.currency)})${r.early ? ' — resgate antecipado' : ''}.`,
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

      {!list.data?.length ? (
        <EmptyState
          icon={<PiggyBank />}
          title="Você ainda não tem aplicações"
          text="Escolha um prazo e veja seu dinheiro render."
          action={<Button onClick={() => setOpenNew(true)}>Começar a poupar</Button>}
        />
      ) : (
        <div className="space-y-4">
          {[...active, ...closed].map((s) => (
            <SavingsCard key={s.id} saving={s} onRequestClose={setClosing} />
          ))}
        </div>
      )}

      <NewSavingsModal
        open={openNew}
        onClose={() => setOpenNew(false)}
        name={name}
        amount={amount}
        term={term}
        accountId={accountId}
        accounts={accounts}
        rates={rates.data}
        selectedRate={rate}
        selectedAccount={account}
        projected={projected}
        submitting={open.isPending}
        onNameChange={setName}
        onAmountChange={setAmount}
        onTermChange={setTerm}
        onAccountChange={setAccountId}
        onSubmit={(e) => {
          e.preventDefault();
          setFeedback(null);
          open.mutate();
        }}
      />

      <CloseSavingsModal
        saving={closing}
        submitting={close.isPending}
        onClose={() => setClosing(null)}
        onConfirm={(id) => close.mutate(id)}
      />
    </>
  );
}