import type { FormEvent } from 'react';
import { Alert, Button, Card, Checkbox, Input, PageHeader, Select, Tabs } from '../ui';
import { formatMoney, initials } from '../../lib/format';
import type { Mode } from './transfer.types';
import type { Account, Beneficiary } from '../../types';

interface AccountLookupResult {
  ownerName: string;
  currency: string;
}

interface TransferFormStepProps {
  beneficiaries?: Beneficiary[];
  accounts: Account[];
  fromAccount?: Account;
  mode: Mode;
  toNumber: string;
  bankName: string;
  recipientName: string;
  amount: string;
  note: string;
  save: boolean;
  error: string;
  submitting: boolean;
  formValid: boolean;
  lookupEnabled: boolean;
  lookupError: boolean;
  lookupData?: AccountLookupResult;
  onSelectBeneficiary: (beneficiary: Beneficiary) => void;
  onFromAccountChange: (accountId: number) => void;
  onModeChange: (mode: Mode) => void;
  onToNumberChange: (value: string) => void;
  onBankNameChange: (value: string) => void;
  onRecipientNameChange: (value: string) => void;
  onAmountChange: (value: string) => void;
  onNoteChange: (value: string) => void;
  onSaveChange: (checked: boolean) => void;
  onSubmit: (e: FormEvent) => void;
}

export function TransferFormStep({
  beneficiaries,
  accounts,
  fromAccount: from,
  mode,
  toNumber,
  bankName,
  recipientName,
  amount,
  note,
  save,
  error,
  submitting,
  formValid,
  lookupEnabled,
  lookupError,
  lookupData,
  onSelectBeneficiary,
  onFromAccountChange,
  onModeChange,
  onToNumberChange,
  onBankNameChange,
  onRecipientNameChange,
  onAmountChange,
  onNoteChange,
  onSaveChange,
  onSubmit,
}: TransferFormStepProps) {
  return (
    <div className="mx-auto max-w-xl">
      <PageHeader title="Transferir" subtitle="Para contas iBank (sem taxa) ou outros bancos." />

      {!!beneficiaries?.length && (
        <section className="mb-6">
          <p className="mb-2 text-sm font-medium text-slate-700">Favorecidos</p>
          <div className="-mx-1 flex gap-3 overflow-x-auto px-1 pb-2">
            {beneficiaries.map((b) => (
              <button
                key={b.id}
                type="button"
                onClick={() => onSelectBeneficiary(b)}
                className="flex w-20 shrink-0 flex-col items-center gap-1.5"
              >
                <span className="flex size-14 items-center justify-center rounded-full bg-brand-100 font-bold text-brand-700 ring-2 ring-transparent hover:ring-brand-400">
                  {initials(b.name)}
                </span>
                <span className="w-full truncate text-xs">{b.name.split(' ')[0]}</span>
              </button>
            ))}
          </div>
        </section>
      )}

      <Card>
        <form className="space-y-4" onSubmit={onSubmit}>
          {error && <Alert kind="error">{error}</Alert>}
          <Select
            label="Debitar da conta"
            value={from?.id ?? ''}
            onChange={(e) => onFromAccountChange(Number(e.target.value))}
          >
            {accounts.map((a) => (
              <option key={a.id} value={a.id}>
                {a.accountNumber} · {formatMoney(a.balance, a.currency)}
              </option>
            ))}
          </Select>

          <Tabs<Mode>
            value={mode}
            onChange={onModeChange}
            tabs={[
              { value: 'ibank', label: 'Conta iBank' },
              { value: 'external', label: 'Outro banco' },
            ]}
          />

          <Input
            label="Número da conta"
            inputMode="numeric"
            value={toNumber}
            onChange={(e) => onToNumberChange(e.target.value.replace(/\D/g, ''))}
            error={mode === 'ibank' && lookupEnabled && lookupError ? 'Conta não encontrada' : undefined}
            hint={
              mode === 'ibank' && lookupData ? (
                <span className="text-emerald-600">
                  ✓ {lookupData.ownerName} ({lookupData.currency})
                </span>
              ) : undefined
            }
          />
          {mode === 'external' && (
            <>
              <Input
                label="Banco"
                value={bankName}
                onChange={(e) => onBankNameChange(e.target.value)}
              />
              <Input
                label="Nome do favorecido"
                value={recipientName}
                onChange={(e) => onRecipientNameChange(e.target.value)}
              />
            </>
          )}
          <Input
            label={`Valor${from ? ` (${from.currency})` : ''}`}
            type="number"
            step="0.01"
            min="0.01"
            value={amount}
            onChange={(e) => onAmountChange(e.target.value)}
          />
          <Input
            label="Mensagem (opcional)"
            maxLength={140}
            value={note}
            onChange={(e) => onNoteChange(e.target.value)}
          />
          <Checkbox
            label="Salvar nos favorecidos"
            checked={save}
            onChange={(e) => onSaveChange(e.target.checked)}
          />
          <Button type="submit" full loading={submitting} disabled={!formValid}>
            Continuar
          </Button>
        </form>
      </Card>
    </div>
  );
}