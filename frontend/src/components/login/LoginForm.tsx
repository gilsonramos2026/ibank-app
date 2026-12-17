import type { FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { FingerprintPattern } from 'lucide-react';
import { biometricsSupported } from '../../lib/webauthn';
import { Alert, Button, Input } from '../ui';

interface LoginFormProps {
  email: string;
  password: string;
  error: string;
  loading: boolean;
  onEmailChange: (value: string) => void;
  onPasswordChange: (value: string) => void;
  onSubmit: (e: FormEvent) => void;
  onFingerprint: () => void;
  onFillDemo: () => void;
}

export function LoginForm({
  email,
  password,
  error,
  loading,
  onEmailChange,
  onPasswordChange,
  onSubmit,
  onFingerprint,
  onFillDemo,
}: LoginFormProps) {
  return (
    <form onSubmit={onSubmit} className="space-y-4" noValidate>
      {error && <Alert kind="error">{error}</Alert>}
      <Input
        label="E-mail"
        type="email"
        autoComplete="email"
        value={email}
        onChange={(e) => onEmailChange(e.target.value)}
        required
      />
      <Input
        label="Senha"
        type="password"
        autoComplete="current-password"
        value={password}
        onChange={(e) => onPasswordChange(e.target.value)}
        required
      />
      <div className="text-right">
        <Link to="/forgot-password" className="text-sm font-medium text-brand-700 hover:underline">
          Esqueci minha senha
        </Link>
      </div>
      <Button type="submit" full loading={loading} disabled={!email || !password}>
        Entrar
      </Button>
      {biometricsSupported() && (
        <Button
          type="button"
          variant="secondary"
          full
          onClick={onFingerprint}
          disabled={!email.includes('@') || loading}
        >
          <FingerprintPattern className="size-4" /> Entrar com impressão digital
        </Button>
      )}
      <button
        type="button"
        className="w-full rounded-xl border border-dashed border-brand-300 px-4 py-2.5 text-sm text-brand-700 hover:bg-brand-50"
        onClick={onFillDemo}
      >
        Usar conta de demonstração (john@ibank.com)
      </button>
    </form>
  );
}