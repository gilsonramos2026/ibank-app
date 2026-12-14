import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Users } from 'lucide-react';
import { beneficiariesApi } from '../api';
import { errorMessage } from '../api/client';
import { BeneficiaryCard } from '../components/beneficiaries/BeneficiaryCard';
import { BeneficiaryFormModal } from '../components/beneficiaries/BeneficiaryFormModal';
import { Alert, Button, EmptyState, PageHeader, PageLoading } from '../components/ui';
import type { Beneficiary, BeneficiaryInput } from '../types';

export default function Beneficiaries() {
  const queryClient = useQueryClient();
  const { data, isLoading, error } = useQuery({
    queryKey: ['beneficiaries'],
    queryFn: beneficiariesApi.list,
  });

  const [editing, setEditing] = useState<Beneficiary | null>(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [formError, setFormError] = useState('');

  const refreshBeneficiaries = () =>
    queryClient.invalidateQueries({ queryKey: ['beneficiaries'] });

  const saveMutation = useMutation({
    mutationFn: (payload: BeneficiaryInput) =>
      editing
        ? beneficiariesApi.update(editing.id, payload)
        : beneficiariesApi.create(payload),
    onSuccess: async () => {
      setModalOpen(false);
      setEditing(null);
      await refreshBeneficiaries();
    },
    onError: (err) => setFormError(errorMessage(err)),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => beneficiariesApi.remove(id),
    onSuccess: refreshBeneficiaries,
  });

  const toggleFavoriteMutation = useMutation({
    mutationFn: (b: Beneficiary) =>
      beneficiariesApi.update(b.id, {
        name: b.name,
        accountNumber: b.accountNumber,
        bankName: b.bankName ?? undefined,
        phone: b.phone ?? undefined,
        favorite: !b.favorite,
      }),
    onSuccess: refreshBeneficiaries,
  });

  function openCreateModal() {
    setEditing(null);
    setFormError('');
    setModalOpen(true);
  }

  function openEditModal(beneficiary: Beneficiary) {
    setEditing(beneficiary);
    setFormError('');
    setModalOpen(true);
  }

  function handleDelete(beneficiary: Beneficiary) {
    if (window.confirm(`Excluir ${beneficiary.name}?`)) {
      deleteMutation.mutate(beneficiary.id);
    }
  }

  if (isLoading) return <PageLoading />;
  if (error) return <Alert kind="error">{errorMessage(error)}</Alert>;

  return (
    <>
      <PageHeader
        title="Favorecidos"
        subtitle="Pessoas e empresas para quem você transfere com frequência."
        action={
          <Button onClick={openCreateModal}>
            <Plus className="size-4" /> Novo
          </Button>
        }
      />

      {!data?.length ? (
        <EmptyState
          icon={<Users />}
          title="Nenhum favorecido"
          text="Salve contatos para transferir com um toque."
          action={
            <Button onClick={openCreateModal}>Adicionar favorecido</Button>
          }
        />
      ) : (
        <div className="grid gap-3 sm:grid-cols-2">
          {data.map((beneficiary) => (
            <BeneficiaryCard
              key={beneficiary.id}
              beneficiary={beneficiary}
              onToggleFavorite={(b) => toggleFavoriteMutation.mutate(b)}
              onEdit={openEditModal}
              onDelete={handleDelete}
            />
          ))}
        </div>
      )}

      <BeneficiaryFormModal
        key={`${editing ? `edit-${editing.id}` : 'new'}-${modalOpen ? 'open' : 'closed'}`}
        open={modalOpen}
        editing={editing}
        submitting={saveMutation.isPending}
        errorMessage={formError}
        onClose={() => setModalOpen(false)}
        onSubmit={(payload) => {
          setFormError('');
          saveMutation.mutate(payload);
        }}
      />
    </>
  );
}