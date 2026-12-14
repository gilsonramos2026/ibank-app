import type { ChangeEvent, FormEvent } from 'react';
import { formatMoney, initials } from '../../lib/format';
import type { Beneficiary } from '../../types';
import { Alert, Button, Card, Checkbox, Input, PageHeader, Select, Tabs } from '../ui';

type Mode = 'ibank' | 'external';

interface AccountOption {
  id: number;
  accountNumber: string;
  balance: number;
  currency: string;
}

interface LookupState {
  isError: boolean;
  data?: {
    ownerName: string;
    currency: string;
  };
}

interface TransferFormStepProps {
  beneficiaries?: Beneficiary[];
  accounts: AccountOption[];
  fromId: number;
  from?: AccountOption;
  mode: Mode;
  toNumber: string;
  bankName: string;
  recipientName: string;
  amount: string;
  note: string;
  save: boolean;
  error: string;
  lookupEnabled: boolean;
  lookup: LookupState;
  formValid: boolean;
  submitting: boolean;
  onSelectBeneficiary: (b: Beneficiary) => void;
  onFromIdChange: (id: number) => void;
  onModeChange: (mode: Mode) => void;
  onToNumberChange: (value: string) => void;
  onBankNameChange: (value: string) => void;
  onRecipientNameChange: (value: string) => void;
  onAmountChange: (value: string) => void;
  onNoteChange: (value: string) => void;
  onSaveChange: (checked: boolean) => void;
  onSubmit: () => void;
}

export function TransferFormStep({
  beneficiaries,
  accounts,
  fromId,
  from,
  mode,
  toNumber,
  bankName,
  recipientName,
  amount,
  note,
  save,
  error,
  lookupEnabled,
  lookup,
  formValid,
  submitting,
  onSelectBeneficiary,
  onFromIdChange,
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
      <PageHeader
        title="Transferir"
        subtitle="Para contas iBank (sem taxa) ou outros bancos."
      />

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
        <form
          className="space-y-4"
          onSubmit={(e: FormEvent<HTMLFormElement>) => {
            e.preventDefault();
            onSubmit();
          }}
        >
          {error && <Alert kind="error">{error}</Alert>}

          <Select
            label="Debitar da conta"
            value={from?.id ?? fromId}
            onChange={(e: ChangeEvent<HTMLSelectElement>) =>
              onFromIdChange(Number(e.target.value))
            }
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
            onChange={(e: ChangeEvent<HTMLInputElement>) =>
              onToNumberChange(e.target.value.replace(/\D/g, ''))
            }
            error={
              mode === 'ibank' && lookupEnabled && lookup.isError
                ? 'Conta não encontrada'
                : undefined
            }
            hint={
              mode === 'ibank' && lookup.data ? (
                <span className="text-emerald-600">
                  ✓ {lookup.data.ownerName} ({lookup.data.currency})
                </span>
              ) : undefined
            }
          />

          {mode === 'external' && (
            <>
              <Input
                label="Banco"
                value={bankName}
                onChange={(e: ChangeEvent<HTMLInputElement>) =>
                  onBankNameChange(e.target.value)
                }
              />
              <Input
                label="Nome do favorecido"
                value={recipientName}
                onChange={(e: ChangeEvent<HTMLInputElement>) =>
                  onRecipientNameChange(e.target.value)
                }
              />
            </>
          )}

          <Input
            label={`Valor${from ? ` (${from.currency})` : ''}`}
            type="number"
            step="0.01"
            min="0.01"
            value={amount}
            onChange={(e: ChangeEvent<HTMLInputElement>) =>
              onAmountChange(e.target.value)
            }
          />

          <Input
            label="Mensagem (opcional)"
            maxLength={140}
            value={note}
            onChange={(e: ChangeEvent<HTMLInputElement>) =>
              onNoteChange(e.target.value)
            }
          />

          <Checkbox
            label="Salvar nos favorecidos"
            checked={save}
            onChange={(e: ChangeEvent<HTMLInputElement>) =>
              onSaveChange(e.target.checked)
            }
          />

          <Button type="submit" full loading={submitting} disabled={!formValid}>
            Continuar
          </Button>
        </form>
      </Card>
    </div>
  );
}