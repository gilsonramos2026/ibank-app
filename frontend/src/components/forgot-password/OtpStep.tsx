import type { FormEvent } from 'react';
import { Alert, Button, Input } from '../../components/ui';

interface OtpStepProps {
  otp: string;
  devOtp?: string;
  loading: boolean;
  onOtpChange: (otp: string) => void;
  onSubmit: (e: FormEvent) => void;
  onResend: () => void;
}

export function OtpStep({ otp, devOtp, loading, onOtpChange, onSubmit, onResend }: OtpStepProps) {
  return (
    <form onSubmit={onSubmit} className="space-y-4">
      {devOtp && (
        <Alert kind="info">
          Modo de desenvolvimento: o código é <strong className="font-mono">{devOtp}</strong>{' '}
          <button type="button" className="underline" onClick={() => onOtpChange(devOtp)}>
            preencher
          </button>
        </Alert>
      )}
      <Input
        label="Código de verificação"
        inputMode="numeric"
        maxLength={6}
        value={otp}
        onChange={(e) => onOtpChange(e.target.value.replace(/\D/g, ''))}
        className="[&_input]:text-center [&_input]:font-mono [&_input]:text-2xl [&_input]:tracking-[0.5em]"
        autoFocus
      />
      <Button type="submit" full loading={loading} disabled={otp.length !== 6}>
        Verificar
      </Button>
      <Button variant="ghost" full onClick={onResend} disabled={loading}>
        Reenviar código
      </Button>
    </form>
  );
}