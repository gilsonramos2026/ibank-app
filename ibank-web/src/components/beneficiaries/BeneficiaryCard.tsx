import { Link } from 'react-router-dom';
import { Pencil, Star, Trash2 } from 'lucide-react';
import type { Beneficiary } from '../../types';
import { Card } from '../ui';
import { groupAccountNumber, initials } from '../../lib/format';

interface BeneficiaryCardProps {
  beneficiary: Beneficiary;
  onToggleFavorite: (beneficiary: Beneficiary) => void;
  onEdit: (beneficiary: Beneficiary) => void;
  onDelete: (beneficiary: Beneficiary) => void;
}

export function BeneficiaryCard({
  beneficiary: b,
  onToggleFavorite,
  onEdit,
  onDelete,
}: BeneficiaryCardProps) {
  return (
    <Card className="flex items-center gap-4 !p-4">
      <span className="flex size-12 shrink-0 items-center justify-center rounded-full bg-brand-100 font-bold text-brand-700">
        {initials(b.name)}
      </span>

      <div className="min-w-0 flex-1">
        <p className="truncate font-semibold">{b.name}</p>
        <p className="truncate text-xs text-slate-500">
          {b.bankName || 'iBank'} · <span className="font-mono">{groupAccountNumber(b.accountNumber)}</span>
        </p>
        <Link
          to="/transfer"
          state={{ beneficiary: b }}
          className="mt-1 inline-block text-sm font-semibold text-brand-700 hover:underline"
        >
          Transferir
        </Link>
      </div>

      <div className="flex flex-col gap-1">
        <button
          type="button"
          aria-label={b.favorite ? 'Remover dos favoritos' : 'Favoritar'}
          onClick={() => onToggleFavorite(b)}
          className={b.favorite ? 'text-accent-500' : 'text-slate-300 hover:text-accent-500'}
        >
          <Star className="size-5" fill={b.favorite ? 'currentColor' : 'none'} />
        </button>

        <button
          type="button"
          aria-label="Editar"
          onClick={() => onEdit(b)}
          className="text-slate-400 hover:text-brand-700"
        >
          <Pencil className="size-5" />
        </button>

        <button
          type="button"
          aria-label="Excluir"
          onClick={() => onDelete(b)}
          className="text-slate-400 hover:text-rose-600"
        >
          <Trash2 className="size-5" />
        </button>
      </div>
    </Card>
  );
}