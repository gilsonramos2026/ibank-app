import { CheckCircle2 } from 'lucide-react';
import type { TopupResult } from '../../types';
import { Button, Card, DetailRow } from '../ui';
import { formatMoney } from '../../lib/format';

interface TopupReceiptViewProps {
  result: TopupResult;
  onNewTopup: () => void;
}

export function TopupReceiptView({ result, onNewTopup }: TopupReceiptViewProps) {
  return (
    <div className="mx-auto max-w-md text-center">
      <CheckCircle2 className="mx-auto size-20 text-emerald-500" />
      <h1 className="mt-4 text-2xl font-bold">Recarga realizada!</h1>
      <Card className="mt-6 text-left">
        <dl className="divide-y divide-slate-100">
          <DetailRow label="Operadora">{result.carrier}</DetailRow>
          <DetailRow label="Celular">{result.phoneNumber}</DetailRow>
          <DetailRow label="Valor">{formatMoney(result.amount, result.currency)}</DetailRow>
          <DetailRow label="Comprovante">{result.reference}</DetailRow>
        </dl>
      </Card>
      <Button className="mt-6" full onClick={onNewTopup}>
        Nova recarga
      </Button>
    </div>
  );
}