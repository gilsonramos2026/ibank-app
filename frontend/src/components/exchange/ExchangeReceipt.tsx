import { CheckCircle2 } from 'lucide-react';
import { Button, Card, DetailRow } from '../../components/ui';
import { formatMoney, formatNumber } from '../../lib/format';
import type { ExchangeResult } from '../../types';

interface ExchangeReceiptProps {
  result: ExchangeResult;
  onNewExchange: () => void;
}

export function ExchangeReceipt({ result, onNewExchange }: ExchangeReceiptProps) {
  return (
    <div className="mx-auto max-w-md text-center">
      <CheckCircle2 className="mx-auto size-20 text-emerald-500" />
      <h1 className="mt-4 text-2xl font-bold">Câmbio realizado!</h1>
      <Card className="mt-6 text-left">
        <dl className="divide-y divide-slate-100">
          <DetailRow label="Vendido">{formatMoney(result.sold, result.fromCurrency)}</DetailRow>
          <DetailRow label="Recebido">{formatMoney(result.bought, result.toCurrency)}</DetailRow>
          <DetailRow label="Cotação">{formatNumber(result.rate, 4)}</DetailRow>
          <DetailRow label="Comprovante">{result.reference}</DetailRow>
        </dl>
      </Card>
      <Button className="mt-6" full onClick={onNewExchange}>
        Novo câmbio
      </Button>
    </div>
  );
}