import type { Card } from '../../types/card';

interface BankCardFooterProps {
  card: Card;
}

export function BankCardFooter({ card }: BankCardFooterProps) {
  return (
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
        <p className="text-base font-extrabold italic tracking-wide">
          {card.brand === 'VISA' ? 'VISA' : 'MASTERCARD'}
        </p>
      </div>
    </div>
  );
}