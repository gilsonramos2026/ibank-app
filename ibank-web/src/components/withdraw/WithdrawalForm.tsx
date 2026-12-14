import { formatMoney } from '../../lib/format';
import type { Account } from '../../types';
import type { Branch, WithdrawalMethod } from '../../types/branch';
import { Alert, Button, Card, Input, Select, Tabs } from '../ui';

const AMOUNTS = [50, 100, 200, 500];

const METHOD_TABS: { value: WithdrawalMethod; label: string }[] = [
  { value: 'ATM', label: 'Caixa eletrônico' },
  { value: 'BRANCH', label: 'Agência' },
];

interface WithdrawalFormProps {
  accounts: Account[];
  selectedAccountId: number;
  onAccountChange: (id: number) => void;
  method: WithdrawalMethod;
  onMethodChange: (method: WithdrawalMethod) => void;
  amount: string;
  onAmountChange: (value: string) => void;
  branchId: number;
  onBranchChange: (id: number) => void;
  places?: Branch[];
  error: string;
  isSubmitting: boolean;
  onSubmit: () => void;
}

export function WithdrawalForm({
  accounts,
  selectedAccountId,
  onAccountChange,
  method,
  onMethodChange,
  amount,
  onAmountChange,
  branchId,
  onBranchChange,
  places,
  error,
  isSubmitting,
  onSubmit,
}: WithdrawalFormProps) {
  return (
    <Card>
      <form
        className="space-y-4"
        onSubmit={(e) => {
          e.preventDefault();
          onSubmit();
        }}
      >
        {error && <Alert kind="error">{error}</Alert>}
        <Tabs<WithdrawalMethod> value={method} onChange={onMethodChange} tabs={METHOD_TABS} />
        <Select
          label="Sacar da conta"
          value={selectedAccountId}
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
        <Button
          type="submit"
          full
          loading={isSubmitting}
          disabled={!selectedAccountId || !Number(amount)}
        >
          Gerar código
        </Button>
      </form>
    </Card>
  );
}