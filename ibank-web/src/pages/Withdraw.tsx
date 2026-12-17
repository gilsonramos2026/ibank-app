import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  WithdrawCodeCard,
  WithdrawFormCard,
  WithdrawHistory,
} from '../components/withdraw';
import { useActiveAccounts, useRefreshMoney } from '../hooks/useAccounts';
import type { Withdrawal, WithdrawalMethod } from '../types';
import { branchesApi } from '../services/dashboard';
import { withdrawalsApi } from '../services/payments';
import { errorMessage } from '../api';
import { PageHeader } from '../components/ui';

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

  return (
    <div className="mx-auto max-w-xl">
      <PageHeader title="Saque" subtitle="Gere um código e retire dinheiro em um caixa ou agência." />

      {created ? (
        <WithdrawCodeCard
          withdrawal={created}
          cancelling={cancel.isPending}
          onNewWithdraw={() => setCreated(null)}
          onCancel={(id) => cancel.mutate(id)}
        />
      ) : (
        <WithdrawFormCard
          method={method}
          amount={amount}
          accountId={accountId}
          branchId={branchId}
          accounts={accounts}
          selectedAccount={account}
          places={places}
          error={error}
          submitting={create.isPending}
          onMethodChange={(m) => {
            setMethod(m);
            setBranchId(0);
          }}
          onAmountChange={setAmount}
          onAccountChange={setAccountId}
          onBranchChange={setBranchId}
          onSubmit={(e) => {
            e.preventDefault();
            setError('');
            create.mutate();
          }}
        />
      )}

      <WithdrawHistory history={history} onCancel={(id) => cancel.mutate(id)} />
    </div>
  );
}