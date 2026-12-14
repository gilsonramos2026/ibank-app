import { useState, type FormEvent } from 'react';
import { useMutation } from '@tanstack/react-query';
import { Plus } from 'lucide-react';
import { errorMessage } from '../api/client';
import type { AccountType } from '../types/account';
import { Alert, Button, EmptyState, PageHeader, PageLoading } from '../components/ui';
import { AccountCard, CreateAccountModal } from '../components/accounts';
import { useAccounts, useRates, useRefreshMoney } from '../hooks';
import { accountsApi } from '../api';

export default function Accounts() {
  const { data: accounts, isLoading, error } = useAccounts();
  const { data: rates } = useRates();
  const refresh = useRefreshMoney();

  const [openNew, setOpenNew] = useState(false);
  const [type, setType] = useState<AccountType>('CHECKING');
  const [currency, setCurrency] = useState('USD');
  const [copied, setCopied] = useState<number | null>(null);
  const [feedback, setFeedback] = useState<{ kind: 'error' | 'success'; text: string } | null>(
    null,
  );

  const create = useMutation({
    mutationFn: () => accountsApi.create(type, currency),
    onSuccess: () => {
      setOpenNew(false);
      setFeedback({ kind: 'success', text: 'Conta criada com sucesso.' });
      return refresh();
    },
    onError: (e) => setFeedback({ kind: 'error', text: errorMessage(e) }),
  });

  const close = useMutation({
    mutationFn: (id: number) => accountsApi.close(id),
    onSuccess: () => {
      setFeedback({ kind: 'success', text: 'Conta encerrada.' });
      return refresh();
    },
    onError: (e) => setFeedback({ kind: 'error', text: errorMessage(e) }),
  });

  async function copy(id: number, number: string) {
    try {
      await navigator.clipboard.writeText(number);
      setCopied(id);
      setTimeout(() => setCopied(null), 1500);
    } catch {
      /* clipboard indisponivel */
    }
  }

  function handleCreateSubmit(e: FormEvent) {
    e.preventDefault();
    setFeedback(null);
    create.mutate();
  }

  function handleCloseAccount(id: number) {
    if (confirm('Encerrar esta conta?')) {
      close.mutate(id);
    }
  }

  if (isLoading) return <PageLoading />;
  if (error) return <Alert kind="error">{errorMessage(error)}</Alert>;

  return (
    <>
      <PageHeader
        title="Minhas contas"
        subtitle="Contas em várias moedas, cada uma com seu saldo."
        action={
          <Button onClick={() => setOpenNew(true)}>
            <Plus className="size-4" /> Nova conta
          </Button>
        }
      />

      {feedback && (
        <Alert kind={feedback.kind} className="mb-4">
          {feedback.text}
        </Alert>
      )}

      {accounts?.length ? (
        <div className="grid gap-4 sm:grid-cols-2">
          {accounts.map((a) => (
            <AccountCard
              key={a.id}
              account={a}
              copiedId={copied}
              closingId={close.variables}
              isClosing={close.isPending}
              onCopy={copy}
              onCloseAccount={handleCloseAccount}
            />
          ))}
        </div>
      ) : (
        <EmptyState
          title="Você ainda não tem contas"
          action={<Button onClick={() => setOpenNew(true)}>Abrir conta</Button>}
        />
      )}

      <CreateAccountModal
        open={openNew}
        type={type}
        currency={currency}
        rates={rates}
        loading={create.isPending}
        onClose={() => setOpenNew(false)}
        onTypeChange={setType}
        onCurrencyChange={setCurrency}
        onSubmit={handleCreateSubmit}
      />
    </>
  );
}