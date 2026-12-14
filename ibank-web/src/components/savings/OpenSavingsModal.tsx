import { useState } from 'react';
import { formatMoney, formatNumber } from '../../lib/format';
import { Alert, Button, Input, Modal, Select } from '../ui';
import type { Account } from '../../types';
import type { InterestRate } from '../../types/savingsStatus';
import { termLabel } from '../../lib';

interface OpenSavingsModalProps {
  open: boolean;
  onClose: () => void;
  accounts: Account[];
  rates?: InterestRate[];
  isSubmitting: boolean;
  onSubmit: (payload: { accountId: number; name: string; amount: number; termMonths: number }) => void;
}

export function OpenSavingsModal({
  open,
  onClose,
  accounts,
  rates,
  isSubmitting,
  onSubmit,
}: OpenSavingsModalProps) {
  const [name, setName] = useState('');
  const [amount, setAmount] = useState('');
  const [term, setTerm] = useState(0);
  const [accountId, setAccountId] = useState(0);

  const availableRates = rates?.filter((r) => r.termMonths > 0) ?? [];
  const rate = availableRates.find((r) => r.termMonths === term) ?? availableRates[0];
  const account = accounts.find((a) => a.id === accountId) ?? accounts[0];
  const numericAmount = Number(amount);
  const projected =
    rate && numericAmount > 0 ? (numericAmount * rate.annualRate * rate.termMonths) / 1200 : 0;

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!name.trim() || !numericAmount || !account || !rate) return;
    onSubmit({
      accountId: account.id,
      name: name.trim(),
      amount: numericAmount,
      termMonths: rate.termMonths,
    });
    setName('');
    setAmount('');
  }

  return (
    <Modal open={open} onClose={onClose} title="Nova aplicação">
      <form className="space-y-4" onSubmit={handleSubmit}>
        <Input
          label="Nome (ex.: Viagem)"
          value={name}
          onChange={(e) => setName(e.target.value)}
          maxLength={60}
        />
        <Select
          label="Prazo"
          value={rate?.termMonths ?? ''}
          onChange={(e) => setTerm(Number(e.target.value))}
        >
          {availableRates.map((r) => (
            <option key={r.id} value={r.termMonths}>
              {termLabel(r.termMonths)} — {formatNumber(r.annualRate)}% a.a.
            </option>
          ))}
        </Select>
        <Select
          label="Debitar da conta"
          value={account?.id ?? ''}
          onChange={(e) => setAccountId(Number(e.target.value))}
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
          onChange={(e) => setAmount(e.target.value)}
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
          loading={isSubmitting}
          disabled={!name.trim() || !numericAmount || !account || !rate}
        >
          Aplicar
        </Button>
      </form>
    </Modal>
  );
}