import type { FormEvent } from 'react';
import { Alert, Button, Card, Input, Select, Tabs } from '../ui';
import { formatMoney } from '../../lib/format';
import { AMOUNTS } from './withdraw.constants';
import type { Account, WithdrawalMethod } from '../../types';

interface WithdrawPlace {
  id: number;
  name: string;
  city: string;
}

interface WithdrawFormCardProps {
  method: WithdrawalMethod;
  amount: string;
  accountId: number;
  branchId: number;
  accounts: Account[];
  selectedAccount?: Account;
  places?: WithdrawPlace[];
  error: string;
  submitting: boolean;
  onMethodChange: (method: WithdrawalMethod) => void;
  onAmountChange: (amount: string) => void;
  onAccountChange: (accountId: number) => void;
  onBranchChange: (branchId: number) => void;
  onSubmit: (e: FormEvent) => void;
}

export function WithdrawFormCard({
  method,
  amount,
  accountId,
  branchId,
  accounts,
  selectedAccount: account,
  places,
  error,
  submitting,
  onMethodChange,
  onAmountChange,
  onAccountChange,
  onBranchChange,
  onSubmit,
}: WithdrawFormCardProps) {
  return (
    <Card>
      <form className="space-y-4" onSubmit={onSubmit}>
        {error && <Alert kind="error">{error}</Alert>}
        <Tabs<WithdrawalMethod>
          value={method}
          onChange={onMethodChange}
          tabs={[
            { value: 'ATM', label: 'Caixa eletrônico' },
            { value: 'BRANCH', label: 'Agência' },
          ]}
        />
        <Select
          label="Sacar da conta"
          value={account?.id ?? accountId ?? ''}
          onChange={(e) => onAccountChange(Number(e.target.value))}
        >
          {accounts.map((a) => (
            <option key={a.id} value={a.id}>
              {a.accountNumber} · {formatMoney(a.balance, a.currency)}
            </option>
          ))}
        </Select>
        <div className="grid grid-cols-4 gap-2">
          {AMOUNTS.map((v) => (
            <button
              key={v}
              type="button"
              aria-pressed={Number(amount) === v}
              onClick={() => onAmountChange(String(v))}
              className={`rounded-xl py-2.5 text-sm font-semibold ring-1 ${
                Number(amount) === v
                  ? 'bg-brand-700 text-white ring-brand-700'
                  : 'bg-white ring-slate-200 hover:ring-brand-300'
              }`}
            >
              {v}
            </button>
          ))}
        </div>
        <Input
          label="Valor"
          type="number"
          min="1"
          step="1"
          value={amount}
          onChange={(e) => onAmountChange(e.target.value)}
        />
        <Select
          label="Local de retirada (opcional)"
          value={branchId}
          onChange={(e) => onBranchChange(Number(e.target.value))}
        >
          <option value={0}>Qualquer local</option>
          {places?.map((p) => (
            <option key={p.id} value={p.id}>
              {p.name} — {p.city}
            </option>
          ))}
        </Select>
        <Button type="submit" full loading={submitting} disabled={!account || !Number(amount)}>
          Gerar código
        </Button>
      </form>
    </Card>
  );
}