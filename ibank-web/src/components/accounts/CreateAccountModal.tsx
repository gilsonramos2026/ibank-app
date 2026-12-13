import type { FormEvent } from 'react';
import type { AccountType } from '../../types/account';
import { Button, Modal, Select } from '../ui';

export interface CurrencyRateOption {
  currencyCode: string;
  currencyName: string;
  flag?: string | null;
}

interface CreateAccountModalProps {
  open: boolean;
  type: AccountType;
  currency: string;
  rates?: CurrencyRateOption[];
  loading: boolean;
  onClose: () => void;
  onTypeChange: (type: AccountType) => void;
  onCurrencyChange: (currency: string) => void;
  onSubmit: (e: FormEvent) => void;
}

const FALLBACK_RATES: CurrencyRateOption[] = [
  { currencyCode: 'USD', currencyName: 'US Dollar', flag: '' },
];

export function CreateAccountModal({
  open,
  type,
  currency,
  rates,
  loading,
  onClose,
  onTypeChange,
  onCurrencyChange,
  onSubmit,
}: CreateAccountModalProps) {
  const options = rates?.length ? rates : FALLBACK_RATES;

  return (
    <Modal open={open} onClose={onClose} title="Abrir nova conta">
      <form className="space-y-4" onSubmit={onSubmit}>
        <Select
          label="Tipo"
          value={type}
          onChange={(e) => onTypeChange(e.target.value as AccountType)}
        >
          <option value="CHECKING">Conta corrente</option>
          <option value="SAVINGS">Conta poupança</option>
        </Select>

        <Select
          label="Moeda"
          value={currency}
          onChange={(e) => onCurrencyChange(e.target.value)}
        >
          {options.map((r) => (
            <option key={r.currencyCode} value={r.currencyCode}>
              {r.flag} {r.currencyCode} — {r.currencyName}
            </option>
          ))}
        </Select>

        <Button type="submit" full loading={loading}>
          Abrir conta
        </Button>
      </form>
    </Modal>
  );
}