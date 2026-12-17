import { CheckCircle2 } from 'lucide-react';
import type { Deposit as DepositResult } from '../../types';
import { Button, Card, DetailRow } from '../../components/ui';
import { formatMoney } from '../../lib/format';
import { methodLabel } from './deposit.config';

interface DepositReceiptProps {
  result: DepositResult;
  onNewDeposit: () => void;
}

export function DepositReceipt({ result, onNewDeposit }: DepositReceiptProps) {
  return (
    <div className="mx-auto max-w-md text-center">
      <CheckCircle2 className="mx-auto size-20 text-emerald-500" />
      <h1 className="mt-4 text-2xl font-bold">Depósito realizado!</h1>
      <p className="mt-1 text-3xl font-extrabold text-emerald-600">+{formatMoney(result.amount, result.currency)}</p>
      <Card className="mt-6 text-left">
        <dl className="divide-y divide-slate-100">
          <DetailRow label="Conta">{result.accountNumber}</DetailRow>
          <DetailRow label="Origem">{methodLabel[result.method]}</DetailRow>
          <DetailRow label="Novo saldo">{formatMoney(result.balanceAfter, result.currency)}</DetailRow>
          <DetailRow label="Comprovante">{result.reference}</DetailRow>
        </dl>
      </Card>
      <Button className="mt-6" full onClick={onNewDeposit}>
        Novo depósito
      </Button>
    </div>
  );
}