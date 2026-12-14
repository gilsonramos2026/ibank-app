import { useEffect, useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { ArrowDownUp } from 'lucide-react';
import { errorMessage } from '../api/client';
import type { ExchangeResult } from '../types/exchange';
import { Alert, Button, Card, Input, PageHeader, Select } from '../components/ui';
import { formatMoney } from '../lib/format';
import { ExchangeReceipt } from '../components/exchange/ExchangeReceipt';
import { ExchangeQuotePreview } from '../components/exchange/ExchangeQuotePreview';
import { useActiveAccounts, useRefreshMoney } from '../hooks';
import { exchangeApi } from '../api';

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

  // Cotação ao vivo com debounce para evitar requisições a cada tecla
  useEffect(() => {
    const t = setTimeout(() => setDebounced(Number(amount) || 0), 400);
    return () => clearTimeout(t);
  }, [amount]);

  const sameCurrency = !!from && !!to && from.currency === to.currency;

  const quote = useQuery({
    queryKey: ['quote', from?.currency, to?.currency, debounced],
    queryFn: () => exchangeApi.quote(from!.currency, to!.currency, debounced),
    enabled: !!from && !!to && !sameCurrency && debounced > 0,
    retry: false,
  });

  const exchange = useMutation({
    mutationFn: () => exchangeApi.exchange(from!.id, to!.id, Number(amount)),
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

  function handleNewExchange() {
    setResult(null);
    setAmount('');
  }

  if (result) {
    return <ExchangeReceipt result={result} onNewExchange={handleNewExchange} />;
  }

  const needAccounts = new Set(accounts.map((a) => a.currency)).size < 2;

  return (
    <div className="mx-auto max-w-xl">
      <PageHeader
        title="Câmbio"
        subtitle="Converta saldo entre suas contas de moedas diferentes."
      />

      {needAccounts && (
        <Alert kind="info" className="mb-4">
          Você precisa de contas em pelo menos duas moedas. Abra uma nova em <strong>Contas</strong>.
        </Alert>
      )}

      <Card>
        <form
          className="space-y-4"
          onSubmit={(e) => {
            e.preventDefault();
            setError('');
            exchange.mutate();
          }}
        >
          {error && <Alert kind="error">{error}</Alert>}

          <Select
            label="De"
            value={from?.id ?? ''}
            onChange={(e) => setFromId(Number(e.target.value))}
          >
            {accounts.map((a) => (
              <option key={a.id} value={a.id}>
                {a.currency} · {formatMoney(a.balance, a.currency)}
              </option>
            ))}
          </Select>

          <div className="flex justify-center">
            <button
              type="button"
              onClick={swap}
              aria-label="Inverter"
              className="rounded-full bg-brand-50 p-2.5 text-brand-700 hover:bg-brand-100"
            >
              <ArrowDownUp className="size-5" />
            </button>
          </div>

          <Select
            label="Para"
            value={to?.id ?? ''}
            onChange={(e) => setToId(Number(e.target.value))}
          >
            {accounts.map((a) => (
              <option key={a.id} value={a.id}>
                {a.currency} · {formatMoney(a.balance, a.currency)}
              </option>
            ))}
          </Select>

          <Input
            label={`Valor em ${from?.currency ?? ''}`}
            type="number"
            step="0.01"
            min="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            error={sameCurrency ? 'Escolha moedas diferentes' : undefined}
          />

          {quote.data && <ExchangeQuotePreview quote={quote.data} />}

          <Button
            type="submit"
            full
            loading={exchange.isPending}
            disabled={!from || !to || sameCurrency || !Number(amount)}
          >
            Converter
          </Button>
        </form>
      </Card>
    </div>
  );
}