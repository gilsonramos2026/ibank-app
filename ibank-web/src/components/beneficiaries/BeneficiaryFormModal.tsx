import type { FormEvent } from 'react';
import { Alert, Button, Checkbox, Input, Modal } from '../../components/ui';
import type { Beneficiary, BeneficiaryInput } from '../../types';

interface BeneficiaryFormModalProps {
  open: boolean;
  editing: Beneficiary | null;
  form: BeneficiaryInput;
  formError: string;
  loading: boolean;
  onClose: () => void;
  onChange: (form: BeneficiaryInput) => void;
  onSubmit: (e: FormEvent) => void;
}

export function BeneficiaryFormModal({
  open,
  editing,
  form,
  formError,
  loading,
  onClose,
  onChange,
  onSubmit,
}: BeneficiaryFormModalProps) {
  return (
    <Modal open={open} onClose={onClose} title={editing ? 'Editar favorecido' : 'Novo favorecido'}>
      <form className="space-y-4" onSubmit={onSubmit}>
        {formError && <Alert kind="error">{formError}</Alert>}
        <Input label="Nome" value={form.name} onChange={(e) => onChange({ ...form, name: e.target.value })} required />
        <Input label="Número da conta" inputMode="numeric" value={form.accountNumber} onChange={(e) => onChange({ ...form, accountNumber: e.target.value.replace(/\D/g, '') })} required />
        <Input label="Banco" placeholder="iBank" value={form.bankName} onChange={(e) => onChange({ ...form, bankName: e.target.value })} />
        <Input label="Telefone" inputMode="tel" value={form.phone} onChange={(e) => onChange({ ...form, phone: e.target.value })} />
        <Checkbox label="Marcar como favorito" checked={form.favorite} onChange={(e) => onChange({ ...form, favorite: e.target.checked })} />
        <Button type="submit" full loading={loading} disabled={!form.name || form.accountNumber.length < 6}>Salvar</Button>
      </form>
    </Modal>
  );
}