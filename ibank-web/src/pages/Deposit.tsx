import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { useActiveAccounts, useRefreshMoney } from '../hooks/useAccounts';
import type { Deposit as DepositResult, DepositMethod } from '../types';
import { depositsApi } from '../services/payments';
import { DepositForm, DepositReceipt, MAX, RecentDeposits } from '../components/deposit';
import { errorMessage } from '../api';
import { PageHeader } from '../components/ui';

export default function Deposit() {
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();
  const recent = useQuery({ queryKey: ['deposits'], queryFn: depositsApi.list });
  const [accountId, setAccountId] = useState(0);
  const [amount, setAmount] = useState('100');
  const [method, setMethod] = useState<DepositMethod>('BANK_TRANSFER');
  const [note, setNote] = useState('');
  const [result, setResult] = useState<DepositResult | null>(null);
  const [error, setError] = useState('');

  const account = accounts.find((a) => a.id === accountId) ?? accounts[0];
  const value = Number(amount);
  const invalid = !account || !(value >= 1) || value > MAX;

  const deposit = useMutation({
    mutationFn: () => depositsApi.create({ accountId: account.id, amount: value, method, note: note.trim() || undefined }),
    onSuccess: (r) => {
      setResult(r);
      setError('');
      return Promise.all([refresh(), recent.refetch()]);
    },
    onError: (e) => setError(errorMessage(e)),
  });

  if (result) {
    return (
      <DepositReceipt
        result={result}
        onNewDeposit={() => {
          setResult(null);
          setNote('');
        }}
      />
    );
  }

  return (
    <div className="mx-auto max-w-xl">
      <PageHeader title="Adicionar dinheiro" subtitle="Deposite na sua conta. Limite de US$ 5.000 por depósito." />
      <DepositForm
        accounts={accounts}
        selectedAccountId={account?.id ?? ''}
        amount={amount}
        value={value}
        method={method}
        note={note}
        error={error}
        invalid={invalid}
        loading={deposit.isPending}
        account={account}
        onAccountChange={setAccountId}
        onAmountChange={setAmount}
        onMethodChange={setMethod}
        onNoteChange={setNote}
        onSubmit={(e) => {
          e.preventDefault();
          setError('');
          deposit.mutate();
        }}
      />

      {recent.data && <RecentDeposits deposits={recent.data} />}
    </div>
  );
}