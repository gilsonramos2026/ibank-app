import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { errorMessage } from '../api/client';
import { PageHeader } from '../components/ui';
import { useActiveAccounts, useRefreshMoney } from '../hooks';
import { billsApi } from '../api/bills';
import type { BillType, Invoice, PayBillResult } from '../types';
import { BillReceiptView } from '../components/bills/BillReceiptView';
import { BillTypeSelector } from '../components/bills/BillTypeSelector';
import { BillLookupForm } from '../components/bills/BillLookupForm';
import { demoBillCodes } from '../lib';
import { InvoiceDetailsCard } from '../components/bills/InvoiceDetailsCard';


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
    onSuccess: (inv) => {
      setInvoice(inv);
      setError('');
    },
    onError: (e) => {
      setInvoice(null);
      setError(errorMessage(e));
    },
  });

  const pay = useMutation({
    mutationFn: () => billsApi.pay(invoice!.id, account!.id),
    onSuccess: (r) => {
      setReceipt(r);
      setError('');
      return refresh();
    },
    onError: (e) => setError(errorMessage(e)),
  });

  function reset() {
    setReceipt(null);
    setInvoice(null);
    setCode('');
    setError('');
  }

  if (receipt) {
    return <BillReceiptView receipt={receipt} onReset={reset} />;
  }

  return (
    <div className="mx-auto max-w-xl">
      <PageHeader title="Pagar contas" subtitle="Energia, água, internet, gás e TV." />

      <BillTypeSelector
        value={type}
        onChange={(nextType) => {
          setType(nextType);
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
        onFillDemo={() => setCode(demoBillCodes[type])}
        onSubmit={(e) => {
          e.preventDefault();
          setError('');
          lookup.mutate();
        }}
      />

      {invoice && (
        <InvoiceDetailsCard
          invoice={invoice}
          eligibleAccounts={eligible}
          selectedAccountId={account?.id}
          paying={pay.isPending}
          onSelectAccount={setAccountId}
          onPay={() => pay.mutate()}
        />
      )}
    </div>
  );
}