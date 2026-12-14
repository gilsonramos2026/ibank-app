import { Link } from 'react-router-dom';
import { CheckCircle2 } from 'lucide-react';
import type { Transfer as TransferDto } from '../../types';
import { Button, Card, DetailRow } from '../ui';
import { formatMoney, groupAccountNumber } from '../../lib/format';

interface TransferDoneViewProps {
  transfer: TransferDto;
  onReset: () => void;
}

export function TransferDoneView({ transfer, onReset }: TransferDoneViewProps) {
  return (
    <div className="mx-auto max-w-md text-center">
      <CheckCircle2 className="mx-auto size-20 text-emerald-500" />
      <h1 className="mt-4 text-2xl font-bold">Transferência concluída!</h1>
      <p className="mt-1 text-slate-500">
        {formatMoney(transfer.amount, transfer.currency)} para {transfer.recipientName}
      </p>

      <Card className="mt-6 text-left">
        <dl className="divide-y divide-slate-100">
          <DetailRow label="Comprovante">
            {transfer.transactionReference ?? transfer.reference}
          </DetailRow>
          <DetailRow label="Banco">{transfer.bankName}</DetailRow>
          <DetailRow label="Conta destino">
            {groupAccountNumber(transfer.toAccountNumber)}
          </DetailRow>
          <DetailRow label="Taxa">{formatMoney(transfer.fee, transfer.currency)}</DetailRow>
          <DetailRow label="Total debitado">
            {formatMoney(transfer.total, transfer.currency)}
          </DetailRow>
        </dl>
      </Card>

      <div className="mt-6 flex gap-3">
        <Button variant="secondary" full onClick={onReset}>
          Nova transferência
        </Button>
        <Link
          to="/history"
          className="flex-1 rounded-xl bg-brand-700 px-4 py-3 text-sm font-semibold text-white hover:bg-brand-800"
        >
          Ver extrato
        </Link>
      </div>
    </div>
  );
}