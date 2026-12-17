import { Lock, Unlock } from 'lucide-react';
import type { Card as CardModel } from '../../types';
import { Button, Card, DetailRow } from '../ui';
import { formatMoney } from '../../lib/format';

interface CardDetailsPanelProps {
  card: CardModel;
  locking: boolean;
  onToggleLock: (id: number, locked: boolean) => void;
  onOpenRepay: (card: CardModel) => void;
}

export function CardDetailsPanel({ card: selected, locking, onToggleLock, onOpenRepay }: CardDetailsPanelProps) {
  const usedPct =
    selected.creditLimit > 0
      ? Math.min(100, (selected.outstandingBalance / selected.creditLimit) * 100)
      : 0;

  return (
    <Card className="h-fit">
      <h2 className="mb-2 text-lg font-bold">
        {selected.type === 'CREDIT' ? 'Cartão de crédito' : 'Cartão de débito'} {selected.brand}
      </h2>
      <dl className="divide-y divide-slate-100">
        <DetailRow label="Número">{selected.maskedNumber}</DetailRow>
        <DetailRow label="Titular">{selected.holderName}</DetailRow>
        <DetailRow label="Validade">{selected.expiry}</DetailRow>
        <DetailRow label="Status">{selected.locked ? 'Bloqueado' : 'Ativo'}</DetailRow>
        {selected.type === 'CREDIT' && (
          <>
            <DetailRow label="Limite">{formatMoney(selected.creditLimit, selected.currency)}</DetailRow>
            <DetailRow label="Fatura atual">{formatMoney(selected.outstandingBalance, selected.currency)}</DetailRow>
            <DetailRow label="Disponível">{formatMoney(selected.availableCredit ?? 0, selected.currency)}</DetailRow>
          </>
        )}
      </dl>
      {selected.type === 'CREDIT' && (
        <div className="mt-3" aria-label="Limite utilizado">
          <div className="h-2 overflow-hidden rounded-full bg-slate-100">
            <div className="h-full rounded-full bg-accent-500" style={{ width: `${usedPct}%` }} />
          </div>
          <p className="mt-1 text-xs text-slate-500">{usedPct.toFixed(0)}% do limite utilizado</p>
        </div>
      )}
      <div className="mt-5 flex flex-wrap gap-2">
        <Button
          variant={selected.locked ? 'primary' : 'secondary'}
          loading={locking}
          onClick={() => onToggleLock(selected.id, !selected.locked)}
        >
          {selected.locked ? (
            <>
              <Unlock className="size-4" /> Desbloquear
            </>
          ) : (
            <>
              <Lock className="size-4" /> Bloquear
            </>
          )}
        </Button>
        {selected.type === 'CREDIT' && (
          <Button
            variant="accent"
            disabled={selected.outstandingBalance <= 0}
            onClick={() => onOpenRepay(selected)}
          >
            Pagar fatura
          </Button>
        )}
      </div>
    </Card>
  );
}