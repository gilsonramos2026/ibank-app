import type { FormEvent } from 'react';
import { Button, Input } from '../../components/ui';

interface EmailStepProps {
  email: string;
  loading: boolean;
  onEmailChange: (email: string) => void;
  onSubmit: (e: FormEvent) => void;
}

export function EmailStep({ email, loading, onEmailChange, onSubmit }: EmailStepProps) {
  return (
    <form onSubmit={onSubmit} className="space-y-4">
      <Input
        label="E-mail"
        type="email"
        value={email}
        onChange={(e) => onEmailChange(e.target.value)}
        required
      />
      <Button type="submit" full loading={loading} disabled={!email}>
        Enviar código
      </Button>
    </form>
  );
}