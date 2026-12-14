import type { FormEvent } from 'react';
import type { Carrier } from '../../types';
import { Alert, Button, Card, Input, Select } from '../ui';
import { TopupAmountPicker } from './TopupAmountPicker';
import { formatMoney } from '../../lib/format';

interface AccountOption {
  id: number;
  accountNumber: string;
  balance: number;
  currency: string;
}

interface TopupFormCardProps {
  carriers?: Carrier[];
  carrierCode: string;
  phone: string;
  amount: string;
  accounts: AccountOption[];
  selectedAccountId?: number;
  error: string;
  loading: boolean;
  onCarrierChange: (code: string) => void;
  onPhoneChange: (digits: string) => void;
  onAmountChange: (value: string) => void;
  onAccountChange: (accountId: number) => void;
  onSubmit: (e: FormEvent) => void;
}

export function TopupFormCard({
  carriers,
  carrierCode,
  phone,
  amount,
  accounts,
  selectedAccountId,
  error,
  loading,
  onCarrierChange,
  onPhoneChange,
  onAmountChange,
  onAccountChange,
  onSubmit,
}: TopupFormCardProps) {
  const isDisabled = phone.length < 8 || !Number(amount) || !selectedAccountId;

  return (
    <Card>
      <form className="space-y-4" onSubmit={onSubmit}>
        {error && <Alert kind="error">{error}</Alert>}

        <Select
          label="Operadora"
          value={carrierCode}
          onChange={(e) => onCarrierChange(e.target.value)}
        >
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

        <TopupAmountPicker amount={amount} onChange={onAmountChange} />

        <Select
          label="Pagar com"
          value={selectedAccountId ?? ''}
          onChange={(e) => onAccountChange(Number(e.target.value))}
        >
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>
              {a.accountNumber} · {formatMoney(a.balance, a.currency)}
            </option>
          ))}
        </Select>

        <Button type="submit" full loading={loading} disabled={isDisabled}>
          Recarregar
        </Button>
      </form>
    </Card>
  );
}