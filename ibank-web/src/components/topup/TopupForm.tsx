import type { FormEvent } from 'react';
import { Alert, Button, Card, Input, Select } from '../ui';
import { formatMoney } from '../../lib/format';
import { AMOUNTS } from './topup.constants';
import type { Account, Carrier } from '../../types';

interface TopupFormProps {
  carriers?: Carrier[];
  carrierCode: string;
  phone: string;
  amount: string;
  accounts: Account[];
  selectedAccount?: Account;
  error: string;
  loading: boolean;
  onCarrierChange: (code: string) => void;
  onPhoneChange: (phone: string) => void;
  onAmountChange: (amount: string) => void;
  onAccountChange: (accountId: number) => void;
  onSubmit: (e: FormEvent) => void;
}

export function TopupForm({
  carriers,
  carrierCode,
  phone,
  amount,
  accounts,
  selectedAccount: account,
  error,
  loading,
  onCarrierChange,
  onPhoneChange,
  onAmountChange,
  onAccountChange,
  onSubmit,
}: TopupFormProps) {
  return (
    <Card>
      <form className="space-y-4" onSubmit={onSubmit}>
        {error && <Alert kind="error">{error}</Alert>}
        <Select label="Operadora" value={carrierCode} onChange={(e) => onCarrierChange(e.target.value)}>
          {carriers?.map((c) => (
            <option key={c.code} value={c.code}>
              {c.name}
            </option>
          ))}
        </Select>
        <Input
          label="Número do celular"
          inputMode="tel"
          placeholder="5511977776666"
          value={phone}
          onChange={(e) => onPhoneChange(e.target.value.replace(/\D/g, ''))}
        />
        <div>
          <p className="mb-1.5 text-sm font-medium text-slate-700">Valor</p>
          <div className="grid grid-cols-4 gap-2">
            {AMOUNTS.map((v) => (
              <button
                key={v}
                type="button"
                aria-pressed={Number(amount) === v}
                onClick={() => onAmountChange(String(v))}
                className={`rounded-xl py-2.5 text-sm font-semibold ring-1 ${
                  Number(amount) === v
                    ? 'bg-brand-700 text-white ring-brand-700'
                    : 'bg-white ring-slate-200 hover:ring-brand-300'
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
            max="500"
            step="1"
            value={amount}
            onChange={(e) => onAmountChange(e.target.value)}
            hint="Entre 1 e 500"
          />
        </div>
        <Select
          label="Pagar com"
          value={account?.id ?? ''}
          onChange={(e) => onAccountChange(Number(e.target.value))}
        >
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>
              {a.accountNumber} · {formatMoney(a.balance, a.currency)}
            </option>
          ))}
        </Select>
        <Button
          type="submit"
          full
          loading={loading}
          disabled={phone.length < 8 || !Number(amount) || !account}
        >
          Recarregar
        </Button>
      </form>
    </Card>
  );
}