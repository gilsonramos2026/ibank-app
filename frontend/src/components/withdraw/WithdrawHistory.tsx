import { Badge, Button, Card, EmptyState } from '../ui';
import { formatDateTime, formatMoney } from '../../lib/format';
import { STATUS } from './withdraw.constants';
import type { Withdrawal } from '../../types';

interface WithdrawHistoryProps {
  history?: Withdrawal[];
  onCancel: (id: number) => void;
}

export function WithdrawHistory({ history, onCancel }: WithdrawHistoryProps) {
  return (
    <>
      <h2 className="mb-3 mt-10 text-lg font-bold">Histórico de saques</h2>
      {!history?.length ? (
        <EmptyState title="Nenhum saque ainda" />
      ) : (
        <Card className="divide-y divide-slate-100 !px-4 !py-1">
          {history.map((w) => (
            <div key={w.id} className="flex items-center justify-between gap-3 py-3">
              <div>
                <p className="font-semibold tabular-nums">
                  {formatMoney(w.amount, w.currency)}{' '}
                  <span className="font-mono text-xs text-slate-400">#{w.code}</span>
                </p>
                <p className="text-xs text-slate-500">
                  {formatDateTime(w.createdAt)}
                  {w.branchName ? ` · ${w.branchName}` : ''}
                </p>
              </div>
              <div className="flex items-center gap-2">
                <Badge tone={STATUS[w.status].tone}>{STATUS[w.status].label}</Badge>
                {w.status === 'READY' && (
                  <Button
                    variant="ghost"
                    className="!px-2 !py-1 text-rose-600"
                    onClick={() => onCancel(w.id)}
                  >
                    Cancelar
                  </Button>
                )}
              </div>
            </div>
          ))}
        </Card>
      )}
    </>
  );
}