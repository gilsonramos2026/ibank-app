import type { FormEvent } from 'react';
import { Button, Modal, Select } from '../../components/ui';
import type { Account, CardBrand, CardType } from '../../types';

export interface IssueCardForm {
  accountId: number;
  type: CardType;
  brand: CardBrand;
}

interface IssueCardModalProps {
  open: boolean;
  accounts: Account[];
  form: IssueCardForm;
  loading: boolean;
  onClose: () => void;
  onChange: (form: IssueCardForm) => void;
  onSubmit: (e: FormEvent) => void;
}

export function IssueCardModal({
  open,
  accounts,
  form,
  loading,
  onClose,
  onChange,
  onSubmit,
}: IssueCardModalProps) {
  return (
    <Modal open={open} onClose={onClose} title="Solicitar novo cartão">
      <form className="space-y-4" onSubmit={onSubmit}>
        <Select
          label="Conta vinculada"
          value={form.accountId || accounts[0]?.id}
          onChange={(e) => onChange({ ...form, accountId: Number(e.target.value) })}
        >
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>
              {a.accountNumber} · {a.currency}
            </option>
          ))}
        </Select>
        <Select
          label="Tipo"
          value={form.type}
          onChange={(e) => onChange({ ...form, type: e.target.value as CardType })}
        >
          <option value="DEBIT">Débito</option>
          <option value="CREDIT">Crédito</option>
        </Select>
        <Select
          label="Bandeira"
          value={form.brand}
          onChange={(e) => onChange({ ...form, brand: e.target.value as CardBrand })}
        >
          <option value="VISA">Visa</option>
          <option value="MASTERCARD">Mastercard</option>
        </Select>
        <Button type="submit" full loading={loading} disabled={!accounts.length}>
          Solicitar
        </Button>
      </form>
    </Modal>
  );
}