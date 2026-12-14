import { Clock, Landmark, Phone } from 'lucide-react';
import { formatNumber } from '../../lib/format';
import { Badge, Card } from '../ui';
import type { Branch } from '../../types/branch';

export type BranchWithDistance = Branch & { km: number | null };

interface BranchCardProps {
  branch: BranchWithDistance;
}

export function BranchCard({ branch }: BranchCardProps) {
  return (
    <Card className="!p-4">
      <div className="flex items-start justify-between gap-2">
        <div className="flex items-center gap-2 font-semibold">
          <Landmark className="size-4 text-brand-600" aria-hidden />
          {branch.name}
        </div>
        <Badge tone={branch.type === 'ATM' ? 'amber' : 'brand'}>
          {branch.type === 'ATM' ? 'Caixa' : 'Agência'}
        </Badge>
      </div>
      <p className="mt-2 text-sm text-slate-600">
        {branch.address} — {branch.city}
      </p>
      {branch.openingHours && (
        <p className="mt-1 flex items-center gap-1.5 text-xs text-slate-500">
          <Clock className="size-3.5" aria-hidden />
          {branch.openingHours}
        </p>
      )}
      {branch.phone && (
        <p className="mt-1 flex items-center gap-1.5 text-xs text-slate-500">
          <Phone className="size-3.5" aria-hidden />
          {branch.phone}
        </p>
      )}
      <div className="mt-3 flex items-center justify-between">
        {branch.km != null ? (
          <span className="text-sm font-semibold text-emerald-600">
            {formatNumber(branch.km, 1)} km
          </span>
        ) : (
          <span />
        )}
        <a
          className="text-sm font-semibold text-brand-700 hover:underline"
          target="_blank"
          rel="noreferrer"
          href={`https://www.google.com/maps/search/?api=1&query=${branch.latitude},${branch.longitude}`}
        >
          Abrir no mapa
        </a>
      </div>
    </Card>
  );
}