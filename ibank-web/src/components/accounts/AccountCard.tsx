import { Link } from 'react-router-dom';
import { Copy, Wallet } from 'lucide-react';
import type { Account } from '../../types/account';
import { formatMoney, groupAccountNumber } from '../../lib/format';
import { Badge, Button, Card } from '../ui';

interface AccountCardProps {
  account: Account;
  copiedId: number | null;
  closingId?: number;
  isClosing: boolean;
  onCopy: (id: number, number: string) => void;
  onCloseAccount: (id: number) => void;
}

export function AccountCard({
  account,
  copiedId,
  closingId,
  isClosing,
  onCopy,
  onCloseAccount,
}: AccountCardProps) {
  const isClosingThis = isClosing && closingId === account.id;

  return (
    <Card className={account.active ? '' : 'opacity-60'}>
      <div className="flex items-start justify-between">
        <div className="flex items-center gap-3">
          <span className="flex size-10 items-center justify-center rounded-xl bg-brand-50 text-brand-700">
            <Wallet className="size-5" />
          </span>
          <div>
            <p className="font-semibold">
              {account.type === 'CHECKING' ? 'Conta corrente' : 'Conta poupança'}
            </p>
            <p className="text-xs text-slate-500">{account.currency}</p>
          </div>
        </div>
        {!account.active && <Badge tone="red">Encerrada</Badge>}
      </div>

      <p className="mt-5 text-3xl font-extrabold tabular-nums">
        {formatMoney(account.balance, account.currency)}
      </p>

      <button
        type="button"
        onClick={() => onCopy(account.id, account.accountNumber)}
        className="mt-2 inline-flex items-center gap-1.5 font-mono text-sm text-slate-500 hover:text-brand-700"
      >
        {groupAccountNumber(account.accountNumber)}{' '}
        <Copy className="size-3.5" aria-hidden />
        <span className="font-sans text-xs text-emerald-600">
          {copiedId === account.id ? 'copiado!' : ''}
        </span>
      </button>

      {account.active && (
        <div className="mt-5 flex gap-2">
          <Link
            to="/transfer"
            className="flex-1 rounded-xl bg-brand-700 px-3 py-2 text-center text-sm font-semibold text-white hover:bg-brand-800"
          >
            Transferir
          </Link>
          <Link
            to="/history"
            className="flex-1 rounded-xl bg-brand-50 px-3 py-2 text-center text-sm font-semibold text-brand-700 hover:bg-brand-100"
          >
            Extrato
          </Link>
          <Button
            variant="ghost"
            className="!px-3 !py-2 text-rose-600"
            disabled={account.balance !== 0 || isClosingThis}
            onClick={() => onCloseAccount(account.id)}
            title={
              account.balance !== 0
                ? 'Só é possível encerrar contas com saldo zero'
                : 'Encerrar conta'
            }
          >
            Encerrar
          </Button>
        </div>
      )}
    </Card>
  );
}