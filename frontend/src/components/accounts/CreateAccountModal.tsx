import type { FormEvent } from 'react';
import { Button, Modal, Select } from '../../components/ui';
import type { AccountType, Rate } from '../../types';

interface CreateAccountModalProps {
  open: boolean;
  type: AccountType;
  currency: string;
  rates?: Rate[];
  loading: boolean;
  onClose: () => void;
  onTypeChange: (type: AccountType) => void;
  onCurrencyChange: (currency: string) => void;
  onSubmit: (e: FormEvent) => void;
}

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
  return (
    <Modal open={open} onClose={onClose} title="Abrir nova conta">
      <form className="space-y-4" onSubmit={onSubmit}>
        <Select label="Tipo" value={type} onChange={(e) => onTypeChange(e.target.value as AccountType)}>
          <option value="CHECKING">Conta corrente</option>
          <option value="SAVINGS">Conta poupança</option>
        </Select>
        <Select label="Moeda" value={currency} onChange={(e) => onCurrencyChange(e.target.value)}>
          {(rates ?? [{ currencyCode: 'USD', currencyName: 'US Dollar', flag: '' }]).map((r) => (
            <option key={r.currencyCode} value={r.currencyCode}>{r.flag} {r.currencyCode} — {r.currencyName}</option>
          ))}
        </Select>
        <Button type="submit" full loading={loading}>Abrir conta</Button>
      </form>
    </Modal>
  );
}