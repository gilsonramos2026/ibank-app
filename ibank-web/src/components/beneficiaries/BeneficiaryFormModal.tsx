import { useState, type FormEvent } from 'react';
import type { Beneficiary, BeneficiaryInput } from '../../types';
import { Alert, Button, Checkbox, Input, Modal } from '../ui';

function toInitialForm(editing: Beneficiary | null): BeneficiaryInput {
  if (!editing) {
    return {
      name: '',
      accountNumber: '',
      bankName: '',
      phone: '',
      favorite: false,
    };
  }

  return {
    name: editing.name,
    accountNumber: editing.accountNumber,
    bankName: editing.bankName ?? '',
    phone: editing.phone ?? '',
    favorite: editing.favorite,
  };
}

interface BeneficiaryFormModalProps {
  open: boolean;
  editing: Beneficiary | null;
  submitting: boolean;
  errorMessage: string;
  onClose: () => void;
  onSubmit: (payload: BeneficiaryInput) => void;
}

export function BeneficiaryFormModal({
  open,
  editing,
  submitting,
  errorMessage,
  onClose,
  onSubmit,
}: BeneficiaryFormModalProps) {
  const [form, setForm] = useState<BeneficiaryInput>(() => toInitialForm(editing));

  function handleSubmit(e: FormEvent) {
    e.preventDefault();
    onSubmit({
      name: form.name.trim(),
      accountNumber: form.accountNumber.trim(),
      bankName: form.bankName?.trim() || undefined,
      phone: form.phone?.trim() || undefined,
      favorite: form.favorite,
    });
  }

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={editing ? 'Editar favorecido' : 'Novo favorecido'}
    >
      <form className="space-y-4" onSubmit={handleSubmit}>
        {errorMessage && <Alert kind="error">{errorMessage}</Alert>}

        <Input
          label="Nome"
          value={form.name}
          onChange={(e) => setForm({ ...form, name: e.target.value })}
          required
        />

        <Input
          label="Número da conta"
          inputMode="numeric"
          value={form.accountNumber}
          onChange={(e) =>
            setForm({ ...form, accountNumber: e.target.value.replace(/\D/g, '') })
          }
          required
        />

        <Input
          label="Banco"
          placeholder="iBank"
          value={form.bankName ?? ''}
          onChange={(e) => setForm({ ...form, bankName: e.target.value })}
        />

        <Input
          label="Telefone"
          inputMode="tel"
          value={form.phone ?? ''}
          onChange={(e) => setForm({ ...form, phone: e.target.value })}
        />

        <Checkbox
          label="Marcar como favorito"
          checked={form.favorite}
          onChange={(e) => setForm({ ...form, favorite: e.target.checked })}
        />

        <Button
          type="submit"
          full
          loading={submitting}
          disabled={!form.name.trim() || form.accountNumber.length < 6}
        >
          Salvar
        </Button>
      </form>
    </Modal>
  );
}