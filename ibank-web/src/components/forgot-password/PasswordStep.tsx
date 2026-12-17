import type { FormEvent } from 'react';
import { Button, Input } from '../../components/ui';

interface PasswordStepProps {
  password: string;
  loading: boolean;
  onPasswordChange: (password: string) => void;
  onSubmit: (e: FormEvent) => void;
}

export function PasswordStep({ password, loading, onPasswordChange, onSubmit }: PasswordStepProps) {
  return (
    <form onSubmit={onSubmit} className="space-y-4">
      <Input
        label="Nova senha"
        type="password"
        value={password}
        onChange={(e) => onPasswordChange(e.target.value)}
        hint="Mínimo 8 caracteres, com letras e números."
        autoComplete="new-password"
      />
      <Button type="submit" full loading={loading} disabled={password.length < 8}>
        Alterar senha
      </Button>
    </form>
  );
}