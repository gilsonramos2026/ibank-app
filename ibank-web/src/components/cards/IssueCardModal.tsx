import { useState } from 'react';
import type { Account, CardBrand, CardType } from '../../types';
import { Button, Modal, Select } from '../ui';

interface IssueCardModalProps {
  open: boolean;
  onClose: () => void;
  accounts: Account[];
  loading: boolean;
  onSubmit: (payload: { accountId: number; type: CardType; brand: CardBrand }) => void;
}

export function IssueCardModal({
  open,
  onClose,
  accounts,
  loading,
  onSubmit,
}: IssueCardModalProps) {
  const [accountId, setAccountId] = useState(0);
  const [type, setType] = useState<CardType>('DEBIT');
  const [brand, setBrand] = useState<CardBrand>('VISA');

  return (
    <Modal open={open} onClose={onClose} title="Solicitar novo cartão">
      <form
        className="space-y-4"
        onSubmit={(e) => {
          e.preventDefault();
          onSubmit({
            accountId: accountId || accounts[0]?.id,
            type,
            brand,
          });
        }}
      >
        <Select
          label="Conta vinculada"
          value={accountId || accounts[0]?.id}
          onChange={(e) => setAccountId(Number(e.target.value))}
        >
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>
              {a.accountNumber} · {a.currency}
            </option>
          ))}
        </Select>

        <Select
          label="Tipo"
          value={type}
          onChange={(e) => setType(e.target.value as CardType)}
        >
          <option value="DEBIT">Débito</option>
          <option value="CREDIT">Crédito</option>
        </Select>

        <Select
          label="Bandeira"
          value={brand}
          onChange={(e) => setBrand(e.target.value as CardBrand)}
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