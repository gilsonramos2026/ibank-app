import { useEffect, useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { useActiveAccounts, useRefreshMoney } from '../hooks/useAccounts';
import type { ExchangeResult } from '../types';
import { exchangeApi } from '../services/exchange';
import { errorMessage } from '../api';
import { ExchangeReceipt } from '../components/exchange/ExchangeReceipt';
import { Alert, PageHeader } from '../components/ui';
import { ExchangeForm } from '../components/exchange/ExchangeForm';

export default function Exchange() {
  const { accounts } = useActiveAccounts();
  const refresh = useRefreshMoney();
  const [fromId, setFromId] = useState(0);
  const [toId, setToId] = useState(0);
  const [amount, setAmount] = useState('');
  const [debounced, setDebounced] = useState(0);
  const [result, setResult] = useState<ExchangeResult | null>(null);
  const [error, setError] = useState('');

  const from = accounts.find((a) => a.id === fromId) ?? accounts[0];
  const to = accounts.find((a) => a.id === toId) ?? accounts.find((a) => a.currency !== from?.currency);

  // cotacao ao vivo (com debounce para nao chamar a API a cada tecla)
  useEffect(() => {
    const t = setTimeout(() => setDebounced(Number(amount) || 0), 400);
    return () => clearTimeout(t);
  }, [amount]);

  const sameCurrency = !!from && !!to && from.currency === to.currency;
  const quote = useQuery({
    queryKey: ['quote', from?.currency, to?.currency, debounced],
    queryFn: () => exchangeApi.quote(from.currency, to!.currency, debounced),
    enabled: !!from && !!to && !sameCurrency && debounced > 0,
    retry: false,
  });

  const exchange = useMutation({
    mutationFn: () => exchangeApi.exchange(from.id, to!.id, Number(amount)),
    onSuccess: (r) => {
      setResult(r);
      setError('');
      return refresh();
    },
    onError: (e) => setError(errorMessage(e)),
  });

  function swap() {
    if (!from || !to) return;
    setFromId(to.id);
    setToId(from.id);
  }

  if (result) {
    return (
      <ExchangeReceipt
        result={result}
        onNewExchange={() => {
          setResult(null);
          setAmount('');
        }}
      />
    );
  }

  const needAccounts = new Set(accounts.map((a) => a.currency)).size < 2;

  return (
    <div className="mx-auto max-w-xl">
      <PageHeader title="Câmbio" subtitle="Converta saldo entre suas contas de moedas diferentes." />
      {needAccounts && (
        <Alert kind="info" className="mb-4">
          Você precisa de contas em pelo menos duas moedas. Abra uma nova em <strong>Contas</strong>.
        </Alert>
      )}
      <ExchangeForm
        accounts={accounts}
        from={from}
        to={to}
        amount={amount}
        sameCurrency={sameCurrency}
        error={error}
        quote={quote.data}
        loading={exchange.isPending}
        disabled={!from || !to || sameCurrency || !Number(amount)}
        onFromChange={setFromId}
        onToChange={setToId}
        onSwap={swap}
        onAmountChange={setAmount}
        onSubmit={(e) => {
          e.preventDefault();
          setError('');
          exchange.mutate();
        }}
      />
    </div>
  );
}