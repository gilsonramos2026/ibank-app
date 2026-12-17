import type { ChangeEvent, FormEvent } from 'react';
import { Alert, Button, Input } from '../ui';
import {
  getConfirmError,
  getPasswordError,
  isRegisterValid,
  type RegisterFormState,
} from './register.validation';

interface RegisterFormProps {
  form: RegisterFormState;
  error: string;
  loading: boolean;
  onFieldChange: (field: keyof RegisterFormState) => (e: ChangeEvent<HTMLInputElement>) => void;
  onSubmit: (e: FormEvent) => void;
}

export function RegisterForm({
  form,
  error,
  loading,
  onFieldChange,
  onSubmit,
}: RegisterFormProps) {
  const passwordError = getPasswordError(form.password);
  const confirmError = getConfirmError(form.password, form.confirm);
  const valid = isRegisterValid(form);

  return (
    <form onSubmit={onSubmit} className="space-y-4" noValidate>
      {error && <Alert kind="error">{error}</Alert>}
      <Input
        label="Nome completo"
        value={form.fullName}
        onChange={onFieldChange('fullName')}
        autoComplete="name"
        required
      />
      <Input
        label="E-mail"
        type="email"
        value={form.email}
        onChange={onFieldChange('email')}
        autoComplete="email"
        required
      />
      <Input
        label="Celular (opcional)"
        inputMode="tel"
        value={form.phone}
        onChange={onFieldChange('phone')}
        placeholder="5511988887777"
        autoComplete="tel"
      />
      <Input
        label="Senha"
        type="password"
        value={form.password}
        onChange={onFieldChange('password')}
        error={passwordError}
        autoComplete="new-password"
        required
      />
      <Input
        label="Confirmar senha"
        type="password"
        value={form.confirm}
        onChange={onFieldChange('confirm')}
        error={confirmError}
        autoComplete="new-password"
        required
      />
      <Button type="submit" full loading={loading} disabled={!valid}>
        Criar conta
      </Button>
    </form>
  );
}