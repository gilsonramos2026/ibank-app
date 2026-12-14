import { termLabel } from '../../lib';
import { formatDate, formatMoney, formatNumber } from '../../lib/format';
import type { Savings } from '../../types/savingsStatus';
import { Badge, Button, Card } from '../ui';

interface SavingsCardProps {
  saving: Savings;
  onCloseClick: (saving: Savings) => void;
}

export function SavingsCard({ saving, onCloseClick }: SavingsCardProps) {
  const isActive = saving.status === 'ACTIVE';

  return (
    <Card className={isActive ? '' : 'opacity-60'}>
      <div className="flex items-start justify-between">
        <div>
          <p className="font-bold">{saving.name}</p>
          <p className="text-xs text-slate-500">
            {termLabel(saving.termMonths)} · {formatNumber(saving.annualRate)}% a.a. · vence em{' '}
            {formatDate(saving.maturityDate)}
          </p>
        </div>
        <Badge tone={isActive ? 'green' : 'slate'}>{isActive ? 'Ativa' : 'Encerrada'}</Badge>
      </div>
      <div className="mt-4 grid grid-cols-3 gap-3 text-sm">
        <div>
          <p className="text-xs text-slate-500">Aplicado</p>
          <p className="font-bold tabular-nums">{formatMoney(saving.principal, saving.currency)}</p>
        </div>
        <div>
          <p className="text-xs text-slate-500">Rendimento atual</p>
          <p className="font-bold text-emerald-600 tabular-nums">
            {formatMoney(saving.accruedInterest, saving.currency)}
          </p>
        </div>
        <div>
          <p className="text-xs text-slate-500">Previsto no prazo</p>
          <p className="font-bold tabular-nums">
            {formatMoney(saving.projectedInterest, saving.currency)}
          </p>
        </div>
      </div>
      {isActive && (
        <Button className="mt-4" variant="secondary" onClick={() => onCloseClick(saving)}>
          Resgatar
        </Button>
      )}
    </Card>
  );
}