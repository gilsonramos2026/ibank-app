import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Users } from 'lucide-react';
import type { Beneficiary, BeneficiaryInput } from '../types';
import { beneficiariesApi } from '../services/transfer';
import { errorMessage } from '../api';
import { Alert, Button, EmptyState, PageHeader, PageLoading } from '../components/ui';
import { BeneficiaryCard, BeneficiaryFormModal } from '../components/beneficiaries';

const EMPTY: BeneficiaryInput = { name: '', accountNumber: '', bankName: '', phone: '', favorite: false };

export default function Beneficiaries() {
  const qc = useQueryClient();
  const { data, isLoading, error } = useQuery({ queryKey: ['beneficiaries'], queryFn: beneficiariesApi.list });
  const [editing, setEditing] = useState<Beneficiary | null>(null);
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState<BeneficiaryInput>(EMPTY);
  const [formError, setFormError] = useState('');

  const done = () => { setOpen(false); return qc.invalidateQueries({ queryKey: ['beneficiaries'] }); };
  const save = useMutation({
    mutationFn: () => {
      const body = { ...form, bankName: form.bankName || undefined, phone: form.phone || undefined };
      return editing ? beneficiariesApi.update(editing.id, body) : beneficiariesApi.create(body);
    },
    onSuccess: done,
    onError: (e) => setFormError(errorMessage(e)),
  });
  const remove = useMutation({ mutationFn: (id: number) => beneficiariesApi.remove(id), onSuccess: done });
  const toggleFav = useMutation({
    mutationFn: (b: Beneficiary) => beneficiariesApi.update(b.id, { name: b.name, accountNumber: b.accountNumber, bankName: b.bankName, phone: b.phone, favorite: !b.favorite }),
    onSuccess: done,
  });

  function openForm(b?: Beneficiary) {
    setEditing(b ?? null);
    setForm(b ? { name: b.name, accountNumber: b.accountNumber, bankName: b.bankName ?? '', phone: b.phone ?? '', favorite: b.favorite } : EMPTY);
    setFormError('');
    setOpen(true);
  }

  if (isLoading) return <PageLoading />;
  if (error) return <Alert kind="error">{errorMessage(error)}</Alert>;

  return (
    <>
      <PageHeader title="Favorecidos" subtitle="Pessoas e empresas para quem você transfere com frequência." action={<Button onClick={() => openForm()}><Plus className="size-4" /> Novo</Button>} />
      {!data?.length ? (
        <EmptyState icon={<Users />} title="Nenhum favorecido" text="Salve contatos para transferir com um toque." action={<Button onClick={() => openForm()}>Adicionar favorecido</Button>} />
      ) : (
        <div className="grid gap-3 sm:grid-cols-2">
          {data.map((b) => (
            <BeneficiaryCard
              key={b.id}
              beneficiary={b}
              onToggleFavorite={(item) => toggleFav.mutate(item)}
              onEdit={(item) => openForm(item)}
              onDelete={(item) => remove.mutate(item.id)}
            />
          ))}
        </div>
      )}

      <BeneficiaryFormModal
        open={open}
        editing={editing}
        form={form}
        formError={formError}
        loading={save.isPending}
        onClose={() => setOpen(false)}
        onChange={setForm}
        onSubmit={(e) => {
          e.preventDefault();
          setFormError('');
          save.mutate();
        }}
      />
    </>
  );
}