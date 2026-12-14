import { formatDateTime, formatMoney } from '../../lib/format';
import type { Withdrawal, WithdrawalStatus } from '../../types/branch';
import { Badge, Button, Card, EmptyState } from '../ui';

const STATUS: Record<WithdrawalStatus, { label: string; tone: 'green' | 'red' | 'slate' }> = {
  READY: { label: 'Pronto para sacar', tone: 'green' },
  CANCELLED: { label: 'Cancelado', tone: 'red' },
  EXPIRED: { label: 'Expirado', tone: 'slate' },
};

interface WithdrawalHistoryProps {
  items?: Withdrawal[];
  onCancel: (id: number) => void;
}

export function WithdrawalHistory({ items, onCancel }: WithdrawalHistoryProps) {
  return (
    <>
      <h2 className="mb-3 mt-10 text-lg font-bold">Histórico de saques</h2>
      {!items?.length ? (
        <EmptyState title="Nenhum saque ainda" />
      ) : (
        <Card className="divide-y divide-slate-100 !px-4 !py-1">
          {items.map((w) => (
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