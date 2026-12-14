import { CheckCircle2 } from 'lucide-react';
import type { PayBillResult } from '../../types';
import { Button, Card, DetailRow } from '../ui';
import { formatMoney } from '../../lib/format';

interface BillReceiptViewProps {
  receipt: PayBillResult;
  onReset: () => void;
}

export function BillReceiptView({ receipt, onReset }: BillReceiptViewProps) {
  return (
    <div className="mx-auto max-w-md text-center">
      <CheckCircle2 className="mx-auto size-20 text-emerald-500" />
      <h1 className="mt-4 text-2xl font-bold">Pagamento realizado!</h1>
      <Card className="mt-6 text-left">
        <dl className="divide-y divide-slate-100">
          <DetailRow label="Empresa">{receipt.invoice.provider}</DetailRow>
          <DetailRow label="Referência">{receipt.invoice.period}</DetailRow>
          <DetailRow label="Valor pago">
            {formatMoney(receipt.invoice.total, receipt.invoice.currency)}
          </DetailRow>
          <DetailRow label="Comprovante">{receipt.reference}</DetailRow>
        </dl>
      </Card>
      <Button className="mt-6" full onClick={onReset}>
        Pagar outra conta
      </Button>
    </div>
  );
}