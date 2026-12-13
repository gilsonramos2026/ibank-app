import { useState } from 'react';
import type { Account } from '../../types';
import { Button, Input, Modal, Select } from '../ui';
import { formatMoney } from '../../lib/format';

interface RepayCardModalProps {
  open: boolean;
  onClose: () => void;
  accounts: Account[];
  defaultAmount: string;
  loading: boolean;
  onSubmit: (payload: { accountId: number; amount: number }) => void;
}

export function RepayCardModal({
  open,
  onClose,
  accounts,
  defaultAmount,
  loading,
  onSubmit,
}: RepayCardModalProps) {
  const [accountId, setAccountId] = useState(0);
  const [amount, setAmount] = useState(defaultAmount);

  const selectedAccountId = accountId || accounts[0]?.id || 0;

  return (
    <Modal open={open} onClose={onClose} title="Pagar fatura">
      <form
        className="space-y-4"
        onSubmit={(e) => {
          e.preventDefault();
          onSubmit({ accountId: selectedAccountId, amount: Number(amount) });
        }}
      >
        <Select
          label="Pagar com a conta"
          value={selectedAccountId}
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
        />

        <Button
          type="submit"
          full
          loading={loading}
          disabled={!Number(amount) || !accounts.length}
        >
          Pagar
        </Button>
      </form>
    </Modal>
  );
}