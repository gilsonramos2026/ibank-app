import type { FormEvent } from 'react';
import { Alert, Button, Card, Input, Select } from '../../components/ui';
import { formatMoney } from '../../lib/format';
import { AMOUNTS, MAX, METHODS } from './deposit.config';
import type { Account, DepositMethod } from '../../types';

interface DepositFormProps {
  accounts: Account[];
  selectedAccountId: number | '';
  amount: string;
  value: number;
  method: DepositMethod;
  note: string;
  error: string;
  invalid: boolean;
  loading: boolean;
  account?: Account;
  onAccountChange: (id: number) => void;
  onAmountChange: (amount: string) => void;
  onMethodChange: (method: DepositMethod) => void;
  onNoteChange: (note: string) => void;
  onSubmit: (e: FormEvent) => void;
}

export function DepositForm({
  accounts,
  selectedAccountId,
  amount,
  value,
  method,
  note,
  error,
  invalid,
  loading,
  account,
  onAccountChange,
  onAmountChange,
  onMethodChange,
  onNoteChange,
  onSubmit,
}: DepositFormProps) {
  return (
    <Card>
      <form className="space-y-5" onSubmit={onSubmit}>
        {error && <Alert kind="error">{error}</Alert>}
        <Select label="Depositar em" value={selectedAccountId} onChange={(e) => onAccountChange(Number(e.target.value))}>
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>
              {a.accountNumber} · {formatMoney(a.balance, a.currency)}
            </option>
          ))}
        </Select>

        <div>
          <p className="mb-1.5 text-sm font-medium text-slate-700">Valor</p>
          <div className="grid grid-cols-4 gap-2">
            {AMOUNTS.map((v) => (
              <button
                key={v}
                type="button"
                aria-pressed={value === v}
                onClick={() => onAmountChange(String(v))}
                className={`rounded-xl py-2.5 text-sm font-semibold ring-1 ${
                  value === v ? 'bg-brand-700 text-white ring-brand-700' : 'bg-white ring-slate-200 hover:ring-brand-300'
                }`}
              >
                {v}
              </button>
            ))}
          </div>
          <Input
            aria-label="Outro valor"
            className="mt-2"
            type="number"
            min="1"
            max={MAX}
            step="0.01"
            value={amount}
            onChange={(e) => onAmountChange(e.target.value)}
            hint={`Entre 1 e ${MAX}`}
          />
        </div>

        <fieldset>
          <legend className="mb-1.5 text-sm font-medium text-slate-700">Como você vai depositar?</legend>
          <div className="space-y-2">
            {METHODS.map(({ value: v, label, hint, icon: Icon }) => (
              <label
                key={v}
                className={`flex cursor-pointer items-center gap-3 rounded-xl p-3 ring-1 ${
                  method === v ? 'bg-brand-50 ring-brand-500' : 'bg-white ring-slate-200 hover:ring-brand-300'
                }`}
              >
                <input type="radio" name="method" className="sr-only" checked={method === v} onChange={() => onMethodChange(v)} />
                <Icon className="size-5 text-brand-700" aria-hidden />
                <span className="flex-1">
                  <span className="block text-sm font-semibold">{label}</span>
                  <span className="block text-xs text-slate-500">{hint}</span>
                </span>
              </label>
            ))}
          </div>
        </fieldset>

        <Input label="Observação (opcional)" maxLength={100} value={note} onChange={(e) => onNoteChange(e.target.value)} />
        <Button type="submit" full loading={loading} disabled={invalid}>
          Depositar {value >= 1 && account ? formatMoney(value, account.currency) : ''}
        </Button>
      </form>
    </Card>
  );
}