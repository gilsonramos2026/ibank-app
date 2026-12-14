import { Lock, Wifi } from 'lucide-react';
import type { Card } from '../../types/card';
import { formatMoney } from '../../lib/format';

interface BankCardHeaderProps {
  card: Card;
  credit: boolean;
}

export function BankCardHeader({ card, credit }: BankCardHeaderProps) {
  return (
    <div className="flex items-start justify-between">
      <div>
        <p className="text-xs uppercase tracking-wider text-white/70">
          {credit ? 'Crédito' : 'Débito'}
        </p>
        {credit ? (
          <p className="mt-1 text-sm font-semibold">
            {formatMoney(card.availableCredit ?? 0, card.currency)} disponível
          </p>
        ) : (
          <p className="mt-1 text-sm font-semibold">iBank</p>
        )}
      </div>
      {card.locked ? (
        <Lock className="size-5" aria-label="Cartão bloqueado" />
      ) : (
        <Wifi className="size-5 rotate-90 opacity-80" aria-hidden />
      )}
    </div>
  );
}