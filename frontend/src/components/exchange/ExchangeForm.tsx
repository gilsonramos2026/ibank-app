import type { FormEvent } from 'react';
import { ArrowDownUp } from 'lucide-react';
import { Alert, Button, Card, Input, Select } from '../ui';
import { formatMoney, formatNumber } from '../../lib/format';
import type { Account } from '../../types';

export interface ExchangeQuote {
  converted: number;
  to: string;
  rate: number;
  fee: number;
  from: string;
}

interface ExchangeFormProps {
  accounts: Account[];
  from?: Account;
  to?: Account;
  amount: string;
  sameCurrency: boolean;
  error: string;
  quote?: ExchangeQuote;
  loading: boolean;
  disabled: boolean;
  onFromChange: (id: number) => void;
  onToChange: (id: number) => void;
  onSwap: () => void;
  onAmountChange: (amount: string) => void;
  onSubmit: (e: FormEvent) => void;
}

export function ExchangeForm({
  accounts,
  from,
  to,
  amount,
  sameCurrency,
  error,
  quote,
  loading,
  disabled,
  onFromChange,
  onToChange,
  onSwap,
  onAmountChange,
  onSubmit,
}: ExchangeFormProps) {
  return (
    <Card>
      <form className="space-y-4" onSubmit={onSubmit}>
        {error && <Alert kind="error">{error}</Alert>}
        <Select label="De" value={from?.id ?? ''} onChange={(e) => onFromChange(Number(e.target.value))}>
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>
              {a.currency} · {formatMoney(a.balance, a.currency)}
            </option>
          ))}
        </Select>
        <div className="flex justify-center">
          <button
            type="button"
            onClick={onSwap}
            aria-label="Inverter"
            className="rounded-full bg-brand-50 p-2.5 text-brand-700 hover:bg-brand-100"
          >
            <ArrowDownUp className="size-5" />
          </button>
        </div>
        <Select label="Para" value={to?.id ?? ''} onChange={(e) => onToChange(Number(e.target.value))}>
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
          onChange={(e) => onAmountChange(e.target.value)}
          error={sameCurrency ? 'Escolha moedas diferentes' : undefined}
        />

        {quote && (
          <div className="rounded-xl bg-brand-50 p-4 text-sm">
            <p className="text-brand-900">Você recebe aproximadamente</p>
            <p className="text-2xl font-extrabold text-brand-800">{formatMoney(quote.converted, quote.to)}</p>
            <p className="mt-1 text-xs text-slate-500">
              Cotação {formatNumber(quote.rate, 4)} · taxa de câmbio {formatMoney(quote.fee, quote.from)}
            </p>
          </div>
        )}
        <Button type="submit" full loading={loading} disabled={disabled}>
          Converter
        </Button>
      </form>
    </Card>
  );
}