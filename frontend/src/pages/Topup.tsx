import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { TopupForm, TopupReceipt } from '../components/topup';
import { useActiveAccounts, useRefreshMoney } from '../hooks/useAccounts';
import { topupApi } from '../services/payments';
import type { TopupResult } from '../types';
import { errorMessage } from '../api';
import { PageHeader } from '../components/ui';

export default function Topup() {
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();
  const { data: carriers } = useQuery({
    queryKey: ['carriers'],
    queryFn: topupApi.carriers,
    staleTime: Infinity,
  });

  const [carrier, setCarrier] = useState('');
  const [phone, setPhone] = useState('');
  const [amount, setAmount] = useState('20');
  const [accountId, setAccountId] = useState(0);
  const [result, setResult] = useState<TopupResult | null>(null);
  const [error, setError] = useState('');

  const account = accounts.find((a) => a.id === accountId) ?? accounts[0];
  const carrierCode = carrier || carriers?.[0]?.code || '';

  const topup = useMutation({
    mutationFn: () =>
      topupApi.topup({
        accountId: account.id,
        phoneNumber: phone,
        carrier: carrierCode,
        amount: Number(amount),
      }),
    onSuccess: (r) => {
      setResult(r);
      setError('');
      return refresh();
    },
    onError: (e) => setError(errorMessage(e)),
  });

  if (result) {
    return (
      <TopupReceipt
        result={result}
        onNewTopup={() => {
          setResult(null);
          setPhone('');
        }}
      />
    );
  }

  return (
    <div className="mx-auto max-w-xl">
      <PageHeader title="Recarga de celular" subtitle="Crédito instantâneo para qualquer operadora." />
      <TopupForm
        carriers={carriers}
        carrierCode={carrierCode}
        phone={phone}
        amount={amount}
        accounts={accounts}
        selectedAccount={account}
        error={error}
        loading={topup.isPending}
        onCarrierChange={setCarrier}
        onPhoneChange={setPhone}
        onAmountChange={setAmount}
        onAccountChange={setAccountId}
        onSubmit={(e) => {
          e.preventDefault();
          setError('');
          topup.mutate();
        }}
      />
    </div>
  );
}