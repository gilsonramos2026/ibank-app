import type { Quote } from '../../types/exchange';
import { formatMoney, formatNumber } from '../../lib/format';

interface ExchangeQuotePreviewProps {
  quote: Quote;
}

export function ExchangeQuotePreview({ quote }: ExchangeQuotePreviewProps) {
  return (
    <div className="rounded-xl bg-brand-50 p-4 text-sm">
      <p className="text-brand-900">Você recebe aproximadamente</p>
      <p className="text-2xl font-extrabold text-brand-800">
        {formatMoney(quote.converted, quote.to)}
      </p>
      <p className="mt-1 text-xs text-slate-500">
        Cotação {formatNumber(quote.rate, 4)} · taxa de câmbio {formatMoney(quote.fee, quote.from)}
      </p>
    </div>
  );
}