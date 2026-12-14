import { Lock, Unlock } from 'lucide-react';
import type { Card as BankCardType } from '../../types';
import { Button, Card, DetailRow } from '../ui';
import { formatMoney } from '../../lib/format';

interface CardDetailsProps {
  card: BankCardType;
  locking: boolean;
  onToggleLock: () => void;
  onOpenRepay: () => void;
}

export function CardDetails({
  card,
  locking,
  onToggleLock,
  onOpenRepay,
}: CardDetailsProps) {
  const usedPct =
    card.creditLimit > 0
      ? Math.min(100, (card.outstandingBalance / card.creditLimit) * 100)
      : 0;

  return (
    <Card className="h-fit">
      <h2 className="mb-2 text-lg font-bold">
        {card.type === 'CREDIT' ? 'Cartão de crédito' : 'Cartão de débito'} {card.brand}
      </h2>

      <dl className="divide-y divide-slate-100">
        <DetailRow label="Número">{card.maskedNumber}</DetailRow>
        <DetailRow label="Titular">{card.holderName}</DetailRow>
        <DetailRow label="Validade">{card.expiry}</DetailRow>
        <DetailRow label="Status">{card.locked ? 'Bloqueado' : 'Ativo'}</DetailRow>

        {card.type === 'CREDIT' && (
          <>
            <DetailRow label="Limite">
              {formatMoney(card.creditLimit, card.currency)}
            </DetailRow>
            <DetailRow label="Fatura atual">
              {formatMoney(card.outstandingBalance, card.currency)}
            </DetailRow>
            <DetailRow label="Disponível">
              {formatMoney(card.availableCredit ?? 0, card.currency)}
            </DetailRow>
          </>
        )}
      </dl>

      {card.type === 'CREDIT' && (
        <div className="mt-3" aria-label="Limite utilizado">
          <div className="h-2 overflow-hidden rounded-full bg-slate-100">
            <div
              className="h-full rounded-full bg-accent-500"
              style={{ width: `${usedPct}%` }}
            />
          </div>
          <p className="mt-1 text-xs text-slate-500">
            {usedPct.toFixed(0)}% do limite utilizado
          </p>
        </div>
      )}

      <div className="mt-5 flex flex-wrap gap-2">
        <Button
          variant={card.locked ? 'primary' : 'secondary'}
          loading={locking}
          onClick={onToggleLock}
        >
          {card.locked ? (
            <>
              <Unlock className="size-4" /> Desbloquear
            </>
          ) : (
            <>
              <Lock className="size-4" /> Bloquear
            </>
          )}
        </Button>

        {card.type === 'CREDIT' && (
          <Button
            variant="accent"
            disabled={card.outstandingBalance <= 0}
            onClick={onOpenRepay}
          >
            Pagar fatura
          </Button>
        )}
      </div>
    </Card>
  );
}