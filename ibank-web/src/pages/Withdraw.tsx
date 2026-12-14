import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { errorMessage } from '../api/client';
import { WithdrawalCodeCard } from '../components/withdraw/WithdrawalCodeCard';
import { WithdrawalForm } from '../components/withdraw/WithdrawalForm';
import { WithdrawalHistory } from '../components/withdraw/WithdrawalHistory';
import { PageHeader } from '../components/ui';
import { useActiveAccounts, useRefreshMoney } from '../hooks';
import type { Withdrawal, WithdrawalMethod } from '../types/branch';
import { branchesApi, withdrawalsApi } from '../api/branches';

export default function Withdraw() {
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();
  const qc = useQueryClient();

  const [method, setMethod] = useState<WithdrawalMethod>('ATM');
  const [amount, setAmount] = useState('100');
  const [accountId, setAccountId] = useState(0);
  const [branchId, setBranchId] = useState(0);
  const [created, setCreated] = useState<Withdrawal | null>(null);
  const [error, setError] = useState('');

  const account = accounts.find((a) => a.id === accountId) ?? accounts[0];

  const { data: places } = useQuery({
    queryKey: ['branches', '', method],
    queryFn: () => branchesApi.search({ type: method === 'ATM' ? 'ATM' : 'BRANCH' }),
  });

  const { data: history } = useQuery({
    queryKey: ['withdrawals'],
    queryFn: withdrawalsApi.list,
  });

  const create = useMutation({
    mutationFn: () =>
      withdrawalsApi.create({
        accountId: account.id,
        amount: Number(amount),
        method,
        branchId: branchId || undefined,
      }),
    onSuccess: (w) => {
      setCreated(w);
      setError('');
      return refresh();
    },
    onError: (e) => setError(errorMessage(e)),
  });

  const cancel = useMutation({
    mutationFn: (id: number) => withdrawalsApi.cancel(id),
    onSuccess: () => {
      setCreated(null);
      return Promise.all([refresh(), qc.invalidateQueries({ queryKey: ['withdrawals'] })]);
    },
    onError: (e) => setError(errorMessage(e)),
  });

  function handleMethodChange(nextMethod: WithdrawalMethod) {
    setMethod(nextMethod);
    setBranchId(0);
  }

  return (
    <div className="mx-auto max-w-xl">
      <PageHeader
        title="Saque"
        subtitle="Gere um código e retire dinheiro em um caixa ou agência."
      />
      {created ? (
        <WithdrawalCodeCard
          withdrawal={created}
          isCancelling={cancel.isPending}
          onNewWithdrawal={() => setCreated(null)}
          onCancel={(id) => cancel.mutate(id)}
        />
      ) : (
        <WithdrawalForm
          accounts={accounts}
          selectedAccountId={account?.id ?? 0}
          onAccountChange={setAccountId}
          method={method}
          onMethodChange={handleMethodChange}
          amount={amount}
          onAmountChange={setAmount}
          branchId={branchId}
          onBranchChange={setBranchId}
          places={places}
          error={error}
          isSubmitting={create.isPending}
          onSubmit={() => {
            setError('');
            create.mutate();
          }}
        />
      )}
      <WithdrawalHistory items={history} onCancel={(id) => cancel.mutate(id)} />
    </div>
  );
}