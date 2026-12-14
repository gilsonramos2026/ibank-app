import { Banknote } from 'lucide-react';
import { formatDateTime, formatMoney } from '../../lib/format';
import { Button, Card } from '../ui';
import type { Withdrawal } from '../../types/branch';

interface WithdrawalCodeCardProps {
  withdrawal: Withdrawal;
  isCancelling: boolean;
  onNewWithdrawal: () => void;
  onCancel: (id: number) => void;
}

export function WithdrawalCodeCard({
  withdrawal,
  isCancelling,
  onNewWithdrawal,
  onCancel,
}: WithdrawalCodeCardProps) {
  return (
    <Card className="text-center">
      <Banknote className="mx-auto size-10 text-brand-600" />
      <p className="mt-2 text-sm text-slate-500">Seu código de saque</p>
      <p className="my-3 font-mono text-5xl font-extrabold tracking-[0.3em] text-brand-800">
        {withdrawal.code}
      </p>
      <p className="text-sm">
        {formatMoney(withdrawal.amount, withdrawal.currency)} · válido até{' '}
        {formatDateTime(withdrawal.expiresAt)}
      </p>
      <p className="mt-1 text-xs text-slate-500">
        O valor já foi reservado na sua conta. Se não sacar, cancele para receber de volta.
      </p>
      <div className="mt-5 flex gap-2">
        <Button variant="secondary" full onClick={onNewWithdrawal}>
          Novo saque
        </Button>
        <Button
          variant="danger"
          full
          loading={isCancelling}
          onClick={() => onCancel(withdrawal.id)}
        >
          Cancelar saque
        </Button>
      </div>
    </Card>
  );
}