import type { Savings as SavingsDto } from '../../types';
import { Badge, Button, Card } from '../../components/ui';
import { formatDate, formatMoney, formatNumber } from '../../lib/format';
import { termLabel } from '../../lib/labels';

interface SavingsCardProps {
  saving: SavingsDto;
  onRequestClose: (saving: SavingsDto) => void;
}

export function SavingsCard({ saving: s, onRequestClose }: SavingsCardProps) {
  return (
    <Card className={s.status === 'CLOSED' ? 'opacity-60' : ''}>
      <div className="flex items-start justify-between">
        <div>
          <p className="font-bold">{s.name}</p>
          <p className="text-xs text-slate-500">
            {termLabel(s.termMonths)} · {formatNumber(s.annualRate)}% a.a. · vence em {formatDate(s.maturityDate)}
          </p>
        </div>
        <Badge tone={s.status === 'ACTIVE' ? 'green' : 'slate'}>
          {s.status === 'ACTIVE' ? 'Ativa' : 'Encerrada'}
        </Badge>
      </div>
      <div className="mt-4 grid grid-cols-3 gap-3 text-sm">
        <div>
          <p className="text-xs text-slate-500">Aplicado</p>
          <p className="font-bold tabular-nums">{formatMoney(s.principal, s.currency)}</p>
        </div>
        <div>
          <p className="text-xs text-slate-500">Rendimento atual</p>
          <p className="font-bold text-emerald-600 tabular-nums">
            {formatMoney(s.accruedInterest, s.currency)}
          </p>
        </div>
        <div>
          <p className="text-xs text-slate-500">Previsto no prazo</p>
          <p className="font-bold tabular-nums">{formatMoney(s.projectedInterest, s.currency)}</p>
        </div>
      </div>
      {s.status === 'ACTIVE' && (
        <Button className="mt-4" variant="secondary" onClick={() => onRequestClose(s)}>
          Resgatar
        </Button>
      )}
    </Card>
  );
}