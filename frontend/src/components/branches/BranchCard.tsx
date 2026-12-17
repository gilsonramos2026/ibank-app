import { Clock, Landmark, Phone } from 'lucide-react';
import { Badge, Card } from '../../components/ui';
import { formatNumber } from '../../lib/format';
import type { Branch } from '../../types';

export type BranchWithDistance = Branch & { km: number | null };

interface BranchCardProps {
  branch: BranchWithDistance;
}

export function BranchCard({ branch: b }: BranchCardProps) {
  return (
    <Card className="!p-4">
      <div className="flex items-start justify-between gap-2">
        <div className="flex items-center gap-2 font-semibold">
          <Landmark className="size-4 text-brand-600" aria-hidden />
          {b.name}
        </div>
        <Badge tone={b.type === 'ATM' ? 'amber' : 'brand'}>{b.type === 'ATM' ? 'Caixa' : 'Agência'}</Badge>
      </div>
      <p className="mt-2 text-sm text-slate-600">
        {b.address} — {b.city}
      </p>
      {b.openingHours && (
        <p className="mt-1 flex items-center gap-1.5 text-xs text-slate-500">
          <Clock className="size-3.5" aria-hidden />
          {b.openingHours}
        </p>
      )}
      {b.phone && (
        <p className="mt-1 flex items-center gap-1.5 text-xs text-slate-500">
          <Phone className="size-3.5" aria-hidden />
          {b.phone}
        </p>
      )}
      <div className="mt-3 flex items-center justify-between">
        {b.km != null ? <span className="text-sm font-semibold text-emerald-600">{formatNumber(b.km, 1)} km</span> : <span />}
        <a
          className="text-sm font-semibold text-brand-700 hover:underline"
          target="_blank"
          rel="noreferrer"
          href={`https://www.google.com/maps/search/?api=1&query=${b.latitude},${b.longitude}`}
        >
          Abrir no mapa
        </a>
      </div>
    </Card>
  );
}