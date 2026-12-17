import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { useActiveAccounts, useRefreshMoney } from '../hooks/useAccounts';
import { billsApi } from '../services/payments';
import type { BillType, Invoice, PayBillResult } from '../types';
import { errorMessage } from '../api';
import { BillReceipt } from '../components/bills/BillReceipt';
import { PageHeader } from '../components/ui';
import { BillTypePicker } from '../components/bills/BillTypePicker';
import { BillLookupForm } from '../components/bills/BillLookupForm';
import { InvoiceCard } from '../components/bills/InvoiceCard';


export default function Bills() {
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();
  useQuery({ queryKey: ['bill-types'], queryFn: billsApi.types, staleTime: Infinity });
  const [type, setType] = useState<BillType>('ELECTRIC');
  const [code, setCode] = useState('');
  const [invoice, setInvoice] = useState<Invoice | null>(null);
  const [accountId, setAccountId] = useState(0);
  const [receipt, setReceipt] = useState<PayBillResult | null>(null);
  const [error, setError] = useState('');

  const eligible = accounts.filter((a) => !invoice || a.currency === invoice.currency);
  const account = eligible.find((a) => a.id === accountId) ?? eligible[0];

  const lookup = useMutation({
    mutationFn: () => billsApi.lookup(type, code.trim()),
    onSuccess: (inv) => { setInvoice(inv); setError(''); },
    onError: (e) => { setInvoice(null); setError(errorMessage(e)); },
  });
  const pay = useMutation({
    mutationFn: () => billsApi.pay(invoice!.id, account.id),
    onSuccess: (r) => { setReceipt(r); setError(''); return refresh(); },
    onError: (e) => setError(errorMessage(e)),
  });

  function reset() { setReceipt(null); setInvoice(null); setCode(''); setError(''); }

  if (receipt) {
    return <BillReceipt receipt={receipt} onReset={reset} />;
  }

  return (
    <div className="mx-auto max-w-xl">
      <PageHeader title="Pagar contas" subtitle="Energia, água, internet, gás e TV." />
      <BillTypePicker
        selectedType={type}
        onSelect={(t) => {
          setType(t);
          setInvoice(null);
          setError('');
        }}
      />

      <BillLookupForm
        type={type}
        code={code}
        error={error}
        loading={lookup.isPending}
        onCodeChange={(nextCode) => {
          setCode(nextCode);
          setInvoice(null);
        }}
        onSubmit={(e) => {
          e.preventDefault();
          setError('');
          lookup.mutate();
        }}
      />

      {invoice && (
        <InvoiceCard
          invoice={invoice}
          eligibleAccounts={eligible}
          selectedAccountId={account?.id ?? ''}
          paying={pay.isPending}
          onAccountChange={setAccountId}
          onPay={() => pay.mutate()}
        />
      )}
    </div>
  );
}