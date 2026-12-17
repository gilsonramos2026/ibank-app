import { Banknote } from 'lucide-react';
import { Button, Card } from '../ui';
import { formatDateTime, formatMoney } from '../../lib/format';
import type { Withdrawal } from '../../types';

interface WithdrawCodeCardProps {
  withdrawal: Withdrawal;
  cancelling: boolean;
  onNewWithdraw: () => void;
  onCancel: (id: number) => void;
}

export function WithdrawCodeCard({
  withdrawal: created,
  cancelling,
  onNewWithdraw,
  onCancel,
}: WithdrawCodeCardProps) {
  return (
    <Card className="text-center">
      <Banknote className="mx-auto size-10 text-brand-600" />
      <p className="mt-2 text-sm text-slate-500">Seu código de saque</p>
      <p className="my-3 font-mono text-5xl font-extrabold tracking-[0.3em] text-brand-800">
        {created.code}
      </p>
      <p className="text-sm">
        {formatMoney(created.amount, created.currency)} · válido até{' '}
        {formatDateTime(created.expiresAt)}
      </p>
      <p className="mt-1 text-xs text-slate-500">
        O valor já foi reservado na sua conta. Se não sacar, cancele para receber de volta.
      </p>
      <div className="mt-5 flex gap-2">
        <Button variant="secondary" full onClick={onNewWithdraw}>
          Novo saque
        </Button>
        <Button variant="danger" full loading={cancelling} onClick={() => onCancel(created.id)}>
          Cancelar saque
        </Button>
      </div>
    </Card>
  );
}