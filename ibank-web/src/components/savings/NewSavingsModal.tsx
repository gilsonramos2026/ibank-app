import type { FormEvent } from 'react';
import { Alert, Button, Input, Modal, Select } from '../../components/ui';
import { formatMoney, formatNumber } from '../../lib/format';
import { termLabel } from '../../lib/labels';
import type { Account } from '../../types';
import type { SavingsRate } from '../rates/InterestRatesTable';

interface NewSavingsModalProps {
  open: boolean;
  onClose: () => void;
  name: string;
  amount: string;
  term: number;
  accountId: number;
  accounts: Account[];
  rates?: SavingsRate[];
  selectedRate?: SavingsRate;
  selectedAccount?: Account;
  projected: number;
  submitting: boolean;
  onNameChange: (value: string) => void;
  onAmountChange: (value: string) => void;
  onTermChange: (value: number) => void;
  onAccountChange: (value: number) => void;
  onSubmit: (e: FormEvent) => void;
}

export function NewSavingsModal({
  open,
  onClose,
  name,
  amount,
  accountId,
  accounts,
  rates,
  selectedRate: rate,
  selectedAccount: account,
  projected,
  submitting,
  onNameChange,
  onAmountChange,
  onTermChange,
  onAccountChange,
  onSubmit,
}: NewSavingsModalProps) {
  return (
    <Modal open={open} onClose={onClose} title="Nova aplicação">
      <form className="space-y-4" onSubmit={onSubmit}>
        <Input
          label="Nome (ex.: Viagem)"
          value={name}
          onChange={(e) => onNameChange(e.target.value)}
          maxLength={60}
        />
        <Select
          label="Prazo"
          value={rate?.termMonths ?? ''}
          onChange={(e) => onTermChange(Number(e.target.value))}
        >
          {rates
            ?.filter((r) => r.termMonths > 0)
            .map((r) => (
              <option key={r.id} value={r.termMonths}>
                {termLabel(r.termMonths)} — {formatNumber(r.annualRate)}% a.a.
              </option>
            ))}
        </Select>
        <Select
          label="Debitar da conta"
          value={account?.id ?? accountId ?? ''}
          onChange={(e) => onAccountChange(Number(e.target.value))}
        >
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>
              {a.accountNumber} · {formatMoney(a.balance, a.currency)}
            </option>
          ))}
        </Select>
        <Input
          label="Valor"
          type="number"
          step="0.01"
          min="0.01"
          value={amount}
          onChange={(e) => onAmountChange(e.target.value)}
          hint={rate ? `Mínimo ${formatMoney(rate.minAmount, 'USD')}` : undefined}
        />
        {projected > 0 && (
          <Alert kind="info">
            Rendimento estimado no prazo: <strong>{formatMoney(projected, account?.currency)}</strong>
          </Alert>
        )}
        <Button
          type="submit"
          full
          loading={submitting}
          disabled={!name.trim() || !Number(amount) || !account || !rate}
        >
          Aplicar
        </Button>
      </form>
    </Modal>
  );
}