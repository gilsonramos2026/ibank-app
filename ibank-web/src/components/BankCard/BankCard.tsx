import type { Card } from '../../types/card';
import { cn } from '../../lib/format';
import { BankCardBackground } from './BankCardBackground';
import { BankCardFooter } from './BankCardFooter';
import { BankCardHeader } from './BankCardHeader';

interface BankCardProps {
  card: Card;
  selected?: boolean;
  onClick?: () => void;
  className?: string;
}

/** Representacao visual do cartao (debito = indigo, credito = laranja, como no design). */
export function BankCard({ card, selected, onClick, className }: BankCardProps) {
  const credit = card.type === 'CREDIT';
  const Wrapper = onClick ? 'button' : 'div';

  return (
    <Wrapper
      {...(onClick ? { type: 'button' as const, onClick } : {})}
      className={cn(
        'relative aspect-[1.7/1] w-full max-w-sm overflow-hidden rounded-2xl p-5 text-left text-white shadow-lg transition',
        credit
          ? 'bg-gradient-to-br from-accent-500 to-orange-600'
          : 'bg-gradient-to-br from-brand-600 to-brand-900',
        selected && 'ring-4 ring-brand-300',
        card.locked && 'grayscale',
        onClick && 'hover:-translate-y-0.5',
        className,
      )}
    >
      <BankCardBackground />
      <div className="relative flex h-full flex-col justify-between">
        <BankCardHeader card={card} credit={credit} />
        <BankCardFooter card={card} />
      </div>
    </Wrapper>
  );
}