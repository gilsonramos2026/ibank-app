import { Link } from 'react-router-dom';
import { Copy, Wallet } from 'lucide-react';
import { Badge, Button, Card } from '../../components/ui';
import { formatMoney, groupAccountNumber } from '../../lib/format';
import type { Account } from '../../types';

interface AccountCardProps {
  account: Account;
  copiedId: number | null;
  closing: boolean;
  onCopy: (id: number, accountNumber: string) => void;
  onCloseAccount: (id: number) => void;
}

export function AccountCard({ account: a, copiedId, closing, onCopy, onCloseAccount }: AccountCardProps) {
  return (
    <Card className={a.active ? '' : 'opacity-60'}>
      <div className="flex items-start justify-between">
        <div className="flex items-center gap-3">
          <span className="flex size-10 items-center justify-center rounded-xl bg-brand-50 text-brand-700"><Wallet className="size-5" /></span>
          <div>
            <p className="font-semibold">{a.type === 'CHECKING' ? 'Conta corrente' : 'Conta poupança'}</p>
            <p className="text-xs text-slate-500">{a.currency}</p>
          </div>
        </div>
        {!a.active && <Badge tone="red">Encerrada</Badge>}
      </div>
      <p className="mt-5 text-3xl font-extrabold tabular-nums">{formatMoney(a.balance, a.currency)}</p>
      <button type="button" onClick={() => onCopy(a.id, a.accountNumber)} className="mt-2 inline-flex items-center gap-1.5 font-mono text-sm text-slate-500 hover:text-brand-700">
        {groupAccountNumber(a.accountNumber)} <Copy className="size-3.5" aria-hidden />
        <span className="font-sans text-xs text-emerald-600">{copiedId === a.id ? 'copiado!' : ''}</span>
      </button>
      {a.active && (
        <div className="mt-5 flex gap-2">
          <Link to="/transfer" className="flex-1 rounded-xl bg-brand-700 px-3 py-2 text-center text-sm font-semibold text-white hover:bg-brand-800">Transferir</Link>
          <Link to="/history" className="flex-1 rounded-xl bg-brand-50 px-3 py-2 text-center text-sm font-semibold text-brand-700 hover:bg-brand-100">Extrato</Link>
          <Button variant="ghost" className="!px-3 !py-2 text-rose-600" disabled={a.balance !== 0 || closing} onClick={() => confirm('Encerrar esta conta?') && onCloseAccount(a.id)} title={a.balance !== 0 ? 'Só é possível encerrar contas com saldo zero' : 'Encerrar conta'}>
            Encerrar
          </Button>
        </div>
      )}
    </Card>
  );
}