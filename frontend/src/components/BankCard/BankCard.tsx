import { Lock, Wifi } from 'lucide-react';
import { cn, formatMoney } from '../../lib/format';
import type { Card } from '../../types';

/** Representacao visual do cartao (debito = indigo, credito = laranja, como no design). */
export function BankCard({ card, selected, onClick, className }: { card: Card; selected?: boolean; onClick?: () => void; className?: string }) {
  const credit = card.type === 'CREDIT';
  const Wrapper = onClick ? 'button' : 'div';
  return (
    <Wrapper
      {...(onClick ? { type: 'button' as const, onClick } : {})}
      className={cn(
        'relative aspect-[1.7/1] w-full max-w-sm overflow-hidden rounded-2xl p-5 text-left text-white shadow-lg transition',
        credit ? 'bg-gradient-to-br from-accent-500 to-orange-600' : 'bg-gradient-to-br from-brand-600 to-brand-900',
        selected && 'ring-4 ring-brand-300',
        card.locked && 'grayscale',
        onClick && 'hover:-translate-y-0.5',
        className,
      )}
    >
      <div className="pointer-events-none absolute -right-10 -top-10 size-40 rounded-full bg-white/10" />
      <div className="pointer-events-none absolute -bottom-16 right-10 size-44 rounded-full bg-white/10" />
      <div className="relative flex h-full flex-col justify-between">
        <div className="flex items-start justify-between">
          <div>
            <p className="text-xs uppercase tracking-wider text-white/70">{credit ? 'Crédito' : 'Débito'}</p>
            {credit ? (
              <p className="mt-1 text-sm font-semibold">{formatMoney(card.availableCredit ?? 0, card.currency)} disponível</p>
            ) : (
              <p className="mt-1 text-sm font-semibold">iBank</p>
            )}
          </div>
          {card.locked ? <Lock className="size-5" aria-label="Cartão bloqueado" /> : <Wifi className="size-5 rotate-90 opacity-80" aria-hidden />}
        </div>
        <div>
          <p className="font-mono text-lg tracking-widest">{card.maskedNumber}</p>
          <div className="mt-2 flex items-end justify-between text-xs">
            <div>
              <p className="uppercase text-white/60">Titular</p>
              <p className="font-semibold">{card.holderName}</p>
            </div>
            <div>
              <p className="uppercase text-white/60">Validade</p>
              <p className="font-semibold">{card.expiry}</p>
            </div>
            <p className="text-base font-extrabold italic tracking-wide">{card.brand === 'VISA' ? 'VISA' : 'MASTERCARD'}</p>
          </div>
        </div>
      </div>
    </Wrapper>
  );
}
