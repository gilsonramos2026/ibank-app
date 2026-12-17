import type { FormEvent } from 'react';
import { FingerprintPattern, ShieldCheck } from 'lucide-react';
import type { Transfer as TransferDto } from '../../types';
import { Alert, Button, Card, DetailRow, Input, PageHeader } from '../ui';
import { formatDateTime, formatMoney, groupAccountNumber } from '../../lib/format';

interface TransferOtpStepProps {
  transfer: TransferDto;
  otp: string;
  error: string;
  hasFingerprints: boolean;
  fingerprintPending: boolean;
  confirmPending: boolean;
  resendPending: boolean;
  cancelPending: boolean;
  onOtpChange: (value: string) => void;
  onFingerprintConfirm: () => void;
  onSubmit: (e: FormEvent) => void;
  onResend: () => void;
  onCancel: () => void;
}

export function TransferOtpStep({
  transfer,
  otp,
  error,
  hasFingerprints,
  fingerprintPending,
  confirmPending,
  resendPending,
  cancelPending,
  onOtpChange,
  onFingerprintConfirm,
  onSubmit,
  onResend,
  onCancel,
}: TransferOtpStepProps) {
  return (
    <div className="mx-auto max-w-md">
      <PageHeader
        title="Confirmar transferência"
        subtitle="Revise os dados e informe o código de segurança."
      />
      <Card>
        <dl className="divide-y divide-slate-100">
          <DetailRow label="Para">{transfer.recipientName}</DetailRow>
          <DetailRow label="Banco">{transfer.bankName}</DetailRow>
          <DetailRow label="Conta">{groupAccountNumber(transfer.toAccountNumber)}</DetailRow>
          <DetailRow label="Valor">{formatMoney(transfer.amount, transfer.currency)}</DetailRow>
          <DetailRow label="Taxa">{formatMoney(transfer.fee, transfer.currency)}</DetailRow>
          <DetailRow label="Total">
            <strong>{formatMoney(transfer.total, transfer.currency)}</strong>
          </DetailRow>
          {transfer.note && <DetailRow label="Mensagem">{transfer.note}</DetailRow>}
        </dl>
      </Card>

      {hasFingerprints && (
        <div className="mt-6">
          <Button type="button" full loading={fingerprintPending} onClick={onFingerprintConfirm}>
            <FingerprintPattern className="size-5" /> Confirmar com impressão digital
          </Button>
          <p className="my-3 text-center text-xs uppercase tracking-wide text-slate-400">
            ou use o código
          </p>
        </div>
      )}

      <form className={`${hasFingerprints ? '' : 'mt-6 '}space-y-4`} onSubmit={onSubmit}>
        {error && <Alert kind="error">{error}</Alert>}
        {transfer.devOtp && (
          <Alert kind="info">
            Modo de desenvolvimento: código <strong className="font-mono">{transfer.devOtp}</strong>{' '}
            <button type="button" className="underline" onClick={() => onOtpChange(transfer.devOtp!)}>
              preencher
            </button>
          </Alert>
        )}
        <Input
          label="Código de 6 dígitos"
          inputMode="numeric"
          maxLength={6}
          value={otp}
          onChange={(e) => onOtpChange(e.target.value.replace(/\D/g, ''))}
          hint={`Expira em ${formatDateTime(transfer.expiresAt)}`}
          className="[&_input]:text-center [&_input]:font-mono [&_input]:text-2xl [&_input]:tracking-[0.5em]"
          autoFocus
        />
        <Button type="submit" full loading={confirmPending} disabled={otp.length !== 6}>
          <ShieldCheck className="size-4" /> Confirmar
        </Button>
        <div className="flex gap-2">
          <Button variant="ghost" full onClick={onResend} loading={resendPending}>
            Reenviar código
          </Button>
          <Button
            variant="ghost"
            full
            className="text-rose-600"
            onClick={onCancel}
            loading={cancelPending}
          >
            Cancelar
          </Button>
        </div>
      </form>
    </div>
  );
}