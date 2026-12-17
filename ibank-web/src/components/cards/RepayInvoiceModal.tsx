import type { FormEvent } from 'react';
import { Button, Input, Modal, Select } from '../../components/ui';
import { formatMoney } from '../../lib/format';
import type { Account } from '../../types';

export interface RepayInvoiceForm {
  accountId: number;
  amount: string;
}

interface RepayInvoiceModalProps {
  open: boolean;
  accounts: Account[];
  form: RepayInvoiceForm;
  loading: boolean;
  onClose: () => void;
  onChange: (form: RepayInvoiceForm) => void;
  onSubmit: (e: FormEvent) => void;
}

export function RepayInvoiceModal({
  open,
  accounts,
  form,
  loading,
  onClose,
  onChange,
  onSubmit,
}: RepayInvoiceModalProps) {
  return (
    <Modal open={open} onClose={onClose} title="Pagar fatura">
      <form className="space-y-4" onSubmit={onSubmit}>
        <Select
          label="Pagar com a conta"
          value={form.accountId || accounts[0]?.id}
          onChange={(e) => onChange({ ...form, accountId: Number(e.target.value) })}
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
          value={form.amount}
          onChange={(e) => onChange({ ...form, amount: e.target.value })}
        />
        <Button type="submit" full loading={loading} disabled={!Number(form.amount) || !accounts.length}>
          Pagar
        </Button>
      </form>
    </Modal>
  );
}